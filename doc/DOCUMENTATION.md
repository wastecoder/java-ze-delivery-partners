# Documentação — Solução técnica

Referência da API: stack e justificativas, schema do banco, taxonomia de erros e especificação dos endpoints.

- [1. Stack](#1-stack)
- [2. Arquitetura](#2-arquitetura)
- [3. Schema do banco](#3-schema-do-banco)
- [4. Erros HTTP](#4-erros-http)
- [5. Endpoints](#5-endpoints)
- [6. OpenAPI / Swagger UI](#6-openapi--swagger-ui)

## 1. Stack

| Componente | Decisão | Justificativa |
|---|---|---|
| Linguagem | **Java 21** (LTS) | Virtual threads e pattern matching maduros; suporte de longo prazo. |
| Build | **Gradle (Kotlin DSL)** | Build incremental rápido; sintaxe tipada com autocomplete. |
| Framework | **Spring Boot 3.5.14** | Padrão de mercado; Bean Validation, Actuator e Problem Details prontos. |
| Estilo de API | **REST** | Simples e suficiente para o desafio; documentado via OpenAPI. |
| Arquitetura | **Hexagonal (ports & adapters)** | Separa regra de negócio de framework. Ver [ADR-0001](adr/0001-arquitetura-hexagonal.md). |
| Banco | **MongoDB 7.0** | Suporte **nativo a GeoJSON** (`$geoIntersects`, `$nearSphere`, índice `2dsphere`). Ver [ADR-0002](adr/0002-mongodb-geojson-para-busca-geoespacial.md). |
| Driver / acesso | **Spring Data MongoDB** + `MongoTemplate` | Repositório declarativo + query geoespacial imperativa. |
| Migrations | **Mongock 5.5.1** | Versionamento de schema/índices em MongoDB (Flyway é SQL-only). Ver [ADR-0003](adr/0003-mongock-para-versionamento-de-schema.md). |
| Documentação | **springdoc-openapi 2.8.6** | Gera Swagger UI a partir das anotações. |
| Observabilidade | **Logback structured (logstash)** + correlation id | Logs JSON prontos para ELK/Datadog; rastreio por requisição. |
| Lombok | **Sim, com moderação** | Apenas em DTOs/documents; **nunca** no domínio. |
| Testes unitários | **JUnit 5 + AssertJ + Mockito** | Padrão Spring Boot. |
| Testes de integração | **Testcontainers (MongoDB)** | Mongo real em container — queries geoespaciais divergem de mocks. |
| Cobertura | **JaCoCo** | Gate no build: 85% linhas / 75% branches. |
| Mutation testing | **Pitest** | Detecta asserts fracos. |

> A tabela acima resume a seção 2 do [PROGRESS.md](../PROGRESS.md), que é a fonte de verdade das decisões.

## 2. Arquitetura

Hexagonal com layout horizontal (`domain` / `application` / `adapter`). Visão completa, diagramas e fluxos em [ARCHITECTURE.md](ARCHITECTURE.md).

## 3. Schema do banco

Coleção única: **`partners`**.

| Campo | Tipo Mongo | Notas |
|---|---|---|
| `_id` | `String` | `id` do parceiro (não precisa ser inteiro). |
| `tradingName` | `String` | Nome fantasia (≤ 120 chars). |
| `ownerName` | `String` | Nome do dono (≤ 120 chars). |
| `document` | `String` | **Único** (índice `document_unique`). |
| `coverageArea` | GeoJSON `MultiPolygon` | Índice `2dsphere` (`coverageArea_2dsphere`). |
| `address` | GeoJSON `Point` | Índice `2dsphere` (`address_2dsphere`). |

Índices criados pelo changelog Mongock `V001__CreatePartnerIndexes` (não por `auto-index-creation`, que está desligado):

```js
db.partners.createIndex({ coverageArea: "2dsphere" }, { name: "coverageArea_2dsphere" })
db.partners.createIndex({ address: "2dsphere" },      { name: "address_2dsphere" })
db.partners.createIndex({ document: 1 }, { unique: true, name: "document_unique" })
```

### Cuidados com GeoJSON

- Coordenadas são `[longitude, latitude]` — **nessa ordem**.
- `Point.longitude` ∈ `[-180, 180]`, `Point.latitude` ∈ `[-90, 90]` (fora disso → `InvalidGeometryException` → 400).
- `MultiPolygon` tem **três** níveis de aninhamento de arrays.
- Cada anel (`LinearRing`) deve ser **fechado**: o primeiro ponto é igual ao último.

## 4. Erros HTTP

Todas as respostas de erro seguem **Problem Details (RFC 7807)**. O `type` é montado a partir de `problem-details.base-uri` (default `https://wastecoder.com/problems`) + o slug do [`ProblemType`](../src/main/java/com/wastecoder/partners/adapter/web/ProblemType.java). A tradução exceção → status acontece **só** no [`GlobalExceptionHandler`](../src/main/java/com/wastecoder/partners/adapter/web/GlobalExceptionHandler.java). Ver [ADR-0005](adr/0005-problem-details-rfc7807.md).

| Status | slug (`type`) | Origem | Quando ocorre |
|---|---|---|---|
| `400` | `invalid-geometry` | `InvalidGeometryException` | Coordenada fora de faixa, anel não fechado, geometria inválida. |
| `400` | `invalid-domain-value` | `InvalidDomainValueException` | Value object inválido (`PartnerId`, `Document`). |
| `400` | `validation-failed` | `ConstraintViolationException` / `MethodArgumentNotValidException` | Bean Validation no caso de uso ou no `@Valid` do request. Inclui `errors[]`. |
| `400` | `invalid-request-parameter` | `MethodArgumentTypeMismatchException` | `lng`/`lat` não-numéricos. Inclui `parameter`. |
| `400` | `missing-request-parameter` | `MissingServletRequestParameterException` | `lng`/`lat` ausentes. Inclui `parameter`. |
| `400` | `domain-error` | `DomainException` (catch-all) | Qualquer exceção de domínio não mapeada especificamente. |
| `404` | `partner-not-found` | `PartnerNotFoundException` | `GET /partners/{id}` sem parceiro. Inclui `partnerId`. |
| `404` | `no-partner-covers-point` | `NoPartnerCoversPointException` | Busca sem nenhuma área cobrindo o ponto. Inclui `longitude`/`latitude`. |
| `409` | `document-already-registered` | `DocumentAlreadyRegisteredException` | `document` duplicado no `POST`. Inclui `document`. Nunca 500. |
| `500` | `internal-server-error` | qualquer `Exception` | Falha inesperada. Detalhe genérico — **nunca** ecoa `ex.getMessage()`; loga o stack em ERROR. |

### Exemplo: documento duplicado (409)

```json
{
  "type": "https://wastecoder.com/problems/document-already-registered",
  "title": "Document already registered",
  "status": 409,
  "detail": "Document already registered: 1432132123891/0001",
  "document": "1432132123891/0001"
}
```

### Exemplo: validação (400 com `errors[]`)

```json
{
  "type": "https://wastecoder.com/problems/validation-failed",
  "title": "Validation failed",
  "status": 400,
  "detail": "Validation failed: 2 error(s)",
  "errors": [
    { "field": "tradingName", "message": "tradingName must not be blank" },
    { "field": "address", "message": "address must not be null" }
  ]
}
```

## 5. Endpoints

Base: `http://localhost:8080`. Prefixo: `/partners`.

### 5.1 `POST /partners` — cadastrar parceiro

**Request body:**

| Campo | Tipo | Validação | Descrição |
|---|---|---|---|
| `tradingName` | `String` | `@NotBlank`, `≤ 120` | Nome fantasia. |
| `ownerName` | `String` | `@NotBlank`, `≤ 120` | Nome do dono. |
| `document` | `String` | `@NotBlank`, único | Documento (CNPJ-like). |
| `coverageArea` | objeto | `@NotNull`, `@Valid` | GeoJSON MultiPolygon (`type` + `coordinates`). |
| `address` | objeto | `@NotNull`, `@Valid` | GeoJSON Point (`type` + `coordinates`). |

```json
{
  "tradingName": "Adega da Cerveja - Pinheiros",
  "ownerName": "Zé da Silva",
  "document": "1432132123891/0001",
  "coverageArea": {
    "type": "MultiPolygon",
    "coordinates": [
      [[[30, 20], [45, 40], [10, 40], [30, 20]]],
      [[[15, 5], [40, 10], [10, 20], [5, 10], [15, 5]]]
    ]
  },
  "address": {
    "type": "Point",
    "coordinates": [-46.57421, -21.785741]
  }
}
```

| Status | Quando | Body |
|---|---|---|
| `201 Created` | Sucesso (header `Location: /partners/{id}`) | `PartnerResponse` |
| `400` | Payload inválido | Problem Details (`validation-failed` / `invalid-geometry`) |
| `409` | `document` já cadastrado | Problem Details (`document-already-registered`) |

### 5.2 `GET /partners/{id}` — buscar por id

| Param | Tipo | Descrição |
|---|---|---|
| `id` | path `String` | Id do parceiro. |

| Status | Quando | Body |
|---|---|---|
| `200 OK` | Encontrado | `PartnerResponse` |
| `404` | Não existe | Problem Details (`partner-not-found`) |

### 5.3 `GET /partners/search` — parceiro mais próximo que cobre o ponto

| Param | Tipo | Descrição |
|---|---|---|
| `lng` | query `double` | Longitude do cliente. |
| `lat` | query `double` | Latitude do cliente. |

Exemplo: `GET /partners/search?lng=-46.57421&lat=-21.785741`

| Status | Quando | Body |
|---|---|---|
| `200 OK` | Existe parceiro cobrindo o ponto | `PartnerResponse` (o mais próximo) |
| `400` | Coordenada fora de faixa ou param inválido/ausente | Problem Details |
| `404` | Nenhuma área cobre o ponto | Problem Details (`no-partner-covers-point`) |

### `PartnerResponse` (corpo de sucesso)

```json
{
  "id": "1",
  "tradingName": "Adega da Cerveja - Pinheiros",
  "ownerName": "Zé da Silva",
  "document": "1432132123891/0001",
  "coverageArea": { "type": "MultiPolygon", "coordinates": [ /* ... */ ] },
  "address": { "type": "Point", "coordinates": [-46.57421, -21.785741] }
}
```

## 6. OpenAPI / Swagger UI

Com a app no ar, a documentação interativa fica em:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Gerada pelo `springdoc-openapi` a partir das anotações `@Operation`/`@ApiResponses` do [`PartnerController`](../src/main/java/com/wastecoder/partners/adapter/web/PartnerController.java).
