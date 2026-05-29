# Arquitetura

## 1. Visão geral

O `partners-api` adota **arquitetura hexagonal (ports & adapters)** com layout horizontal. O núcleo — domínio e casos de uso — não conhece HTTP, Spring nem MongoDB; ele expõe **ports** (interfaces) que os **adapters** implementam. A regra de dependência aponta sempre para dentro: adapters dependem da aplicação, a aplicação depende do domínio, e o domínio não depende de ninguém.

Ver [ADR-0001](adr/0001-arquitetura-hexagonal.md) para o racional.

### Diagrama de contexto

```mermaid
flowchart LR
    Client([Cliente HTTP]) -->|REST/JSON| Web[adapter/web<br/>PartnerController]
    Web --> UC[application<br/>use cases]
    UC --> Port{{port/out<br/>PartnerRepository}}
    Port --> Persist[adapter/persistence<br/>PartnerRepositoryImpl]
    Persist -->|Spring Data + MongoTemplate| DB[(MongoDB 7.0<br/>coleção partners)]
    Mongock[adapter/config<br/>Mongock] -.->|cria índices no startup| DB
    Seed[adapter/seed<br/>profile seed] -.->|carrega sample-partners.json| UC
```

## 2. Estrutura de pacotes

Raiz: `com.wastecoder.partners`.

```
com.wastecoder.partners
├── domain/                         # núcleo — Java puro (só jakarta.validation no agregado)
│   ├── Partner                     # agregado (record com Bean Validation)
│   ├── PartnerId                   # value object (valida no construtor compacto)
│   ├── Document                    # value object (valida no construtor compacto)
│   ├── geo/                        # geometria GeoJSON
│   │   ├── Point                   # [longitude, latitude] com faixas válidas
│   │   ├── LinearRing              # anel fechado (primeiro ponto == último)
│   │   ├── Polygon
│   │   └── MultiPolygon            # 3 níveis de aninhamento
│   └── exception/                  # exceções de domínio (HTTP-agnósticas)
│       ├── DomainException         # base (RuntimeException)
│       ├── InvalidDomainValueException
│       ├── InvalidGeometryException
│       ├── DocumentAlreadyRegisteredException
│       ├── PartnerNotFoundException
│       └── NoPartnerCoversPointException
├── application/
│   ├── usecase/                    # implementações dos casos de uso
│   ├── port/
│   │   ├── in/                     # ports de entrada (driving) — *UseCase
│   │   └── out/                    # ports de saída (driven) — PartnerRepository
│   └── viewmodel/                  # Commands/Results (entrada/saída desacoplada do agregado)
└── adapter/
    ├── web/                        # REST
    │   ├── PartnerController
    │   ├── GlobalExceptionHandler  # @RestControllerAdvice → Problem Details
    │   ├── ProblemType             # taxonomia de tipos de problema (slug, título, status)
    │   ├── dto/request/            # *Request (Bean Validation via @Valid)
    │   ├── dto/response/           # *Response
    │   └── logging/                # CorrelationIdFilter (X-Correlation-Id no MDC)
    ├── persistence/                # MongoDB
    │   ├── PartnerDocument         # @Document("partners")
    │   ├── PartnerDocumentDatabase # Spring Data MongoRepository
    │   ├── PartnerRepositoryImpl   # implementa o port out + query geoespacial
    │   └── PartnerDocumentMapper   # domínio ↔ documento
    ├── seed/                       # carga de dados de exemplo (profile seed)
    └── config/
        └── mongock/migrations/     # changelogs (índices)
```

### Sufixo → papel → localização

A convenção de nomes carrega o papel arquitetural:

| Sufixo / nome | Papel | Localização |
|---|---|---|
| `*UseCase` | Port de entrada (interface do caso de uso) | `application/port/in/` |
| `*UseCaseImpl` | Implementação do caso de uso | `application/usecase/` |
| `PartnerRepository` | Port de saída (interface) | `application/port/out/` |
| `PartnerRepositoryImpl` | Adapter de persistência | `adapter/persistence/` |
| `*Command` / `*Result` | Objetos de entrada/saída dos casos de uso | `application/viewmodel/` |
| `*Document` | Modelo de persistência Mongo | `adapter/persistence/` |
| `*Mapper` | Conversão entre camadas (estático) | adapter correspondente |
| `*Request` / `*Response` | DTOs da camada web | `adapter/web/dto/` |
| `*Exception` | Exceção de domínio | `domain/exception/` |

## 3. Decisões arquiteturais

- **Regra de dependência para dentro.** `domain/` não importa `org.springframework.*` nem Mongo. A única dependência externa permitida no agregado `Partner` é `jakarta.validation.constraints.*`. Ver [ADR-0001](adr/0001-arquitetura-hexagonal.md).
- **Sem MVC flat.** Não existe um layout `controller/service/repository`; isso misturaria regra de negócio com framework.
- **Validação em três camadas** (DTO web → agregado de domínio → value objects/geometria). Ver [ADR-0004](adr/0004-validacao-em-tres-camadas.md) e a [seção de validação](#43-validação).
- **Exceções de domínio são HTTP-agnósticas.** Quem traduz exceção → status HTTP é exclusivamente o `GlobalExceptionHandler`. Ver [ADR-0005](adr/0005-problem-details-rfc7807.md).
- **MongoDB pelo GeoJSON nativo.** Ver [ADR-0002](adr/0002-mongodb-geojson-para-busca-geoespacial.md).

## 4. Fluxos críticos

### 4.1 Criar parceiro (com documento duplicado)

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant Ctl as PartnerController
    participant UC as CreatePartnerUseCaseImpl
    participant V as Validator
    participant Repo as PartnerRepositoryImpl
    participant DB as MongoDB
    participant Adv as GlobalExceptionHandler

    C->>Ctl: POST /partners (JSON)
    Ctl->>Ctl: @Valid no CreatePartnerRequest
    Ctl->>UC: execute(command)
    UC->>V: validate(Partner)
    Note over UC,V: ConstraintViolationException → 400 (via advice)
    UC->>Repo: save(partner)
    Repo->>DB: insert (índice unique em document)
    alt documento já existe
        DB-->>Repo: DuplicateKeyException
        Repo->>Repo: throw DocumentAlreadyRegisteredException
        Repo-->>Adv: propaga
        Adv-->>C: 409 Conflict (Problem Details)
    else sucesso
        DB-->>Repo: documento salvo
        Repo-->>UC: Partner
        UC-->>Ctl: Partner
        Ctl-->>C: 201 Created + Location: /partners/{id}
    end
```

### 4.2 Buscar parceiro mais próximo que cobre o ponto

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant Ctl as PartnerController
    participant UC as SearchNearestPartnerUseCaseImpl
    participant Repo as PartnerRepositoryImpl
    participant DB as MongoDB

    C->>Ctl: GET /partners/search?lng=&lat=
    Ctl->>Ctl: new Point(lng, lat)
    Note over Ctl: coordenada fora de faixa → InvalidGeometryException → 400
    Ctl->>UC: execute(point)
    UC->>Repo: findNearestCoveringPoint(point)
    Repo->>DB: coverageArea $geoIntersects point<br/>AND address $nearSphere point (limit 1)
    alt nenhum parceiro cobre
        DB-->>Repo: vazio
        UC->>UC: throw NoPartnerCoversPointException
        UC-->>C: 404 Not Found (Problem Details)
    else encontrado
        DB-->>Repo: parceiro mais próximo
        Repo-->>UC: Partner
        UC-->>Ctl: Partner
        Ctl-->>C: 200 OK (PartnerResponse)
    end
```

> O `$nearSphere` já ordena por distância e o `limit(1)` devolve o mais próximo; o `$geoIntersects` garante que a área de cobertura realmente contém o ponto.

### 4.3 Validação

Três camadas, com donos claros:

1. **DTO web** (`adapter/web/dto/request/*Request`) — Bean Validation disparado pelo `@Valid` do Spring no controller. Barra requests malformados antes do caso de uso.
2. **Agregado de domínio** (`domain/Partner`) — anotações Bean Validation no record, **invocadas explicitamente** pelo caso de uso via `jakarta.validation.Validator` (o construtor canônico do record não dispara validação sozinho).
3. **Value objects e geometria** (`PartnerId`, `Document`, `geo/*`) — validação manual no construtor compacto; sempre dispara na construção.

Ver [ADR-0004](adr/0004-validacao-em-tres-camadas.md).

## 5. Diagrama de classes (domínio)

```mermaid
classDiagram
    class Partner {
        +PartnerId id
        +String tradingName
        +String ownerName
        +Document document
        +MultiPolygon coverageArea
        +Point address
    }
    class PartnerId {
        +String value
    }
    class Document {
        +String value
    }
    class Point {
        +double longitude
        +double latitude
    }
    class LinearRing {
        +List~Point~ points
    }
    class Polygon {
        +List~LinearRing~ rings
    }
    class MultiPolygon {
        +List~Polygon~ polygons
    }

    Partner "1" --> "1" PartnerId
    Partner "1" --> "1" Document
    Partner "1" --> "1" Point : address
    Partner "1" --> "1" MultiPolygon : coverageArea
    MultiPolygon "1" --> "*" Polygon
    Polygon "1" --> "*" LinearRing
    LinearRing "1" --> "*" Point
```

## 6. Referências

- [DOCUMENTATION.md](DOCUMENTATION.md) — referência da API e schema do banco.
- [DEVELOPMENT.md](DEVELOPMENT.md) — setup, migrations e configuração.
- [TESTS.md](TESTS.md) — estratégia de testes.
- ADRs: [0001](adr/0001-arquitetura-hexagonal.md), [0002](adr/0002-mongodb-geojson-para-busca-geoespacial.md), [0003](adr/0003-mongock-para-versionamento-de-schema.md), [0004](adr/0004-validacao-em-tres-camadas.md), [0005](adr/0005-problem-details-rfc7807.md), [0006](adr/0006-object-mother-para-fixtures.md).
