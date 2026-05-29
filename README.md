# partners-api

API REST para cadastrar parceiros de entrega (PDVs) e encontrar o parceiro **mais próximo cuja área de cobertura contém** uma coordenada do cliente. Solução de backend para o code challenge da **Zé Delivery / AB InBev**.

> O enunciado original está em [`doc/CHALLENGE.md`](doc/CHALLENGE.md) (cópia do [brief oficial](https://github.com/ab-inbev-ze-company/ze-code-challenges/blob/master/backend_pt.md)).

> **Idioma:** o código-fonte (classes, comentários, logs, commits) é todo em inglês; a documentação (este README e a pasta `doc/`) é em português. Veja a convenção em [`CLAUDE.md`](CLAUDE.md).

---

## Sobre o desafio

O domínio é geoespacial: cada parceiro tem um endereço (`address`, um **GeoJSON Point**) e uma área de cobertura (`coverageArea`, um **GeoJSON MultiPolygon**). A busca recebe uma coordenada e devolve o parceiro mais próximo entre os que cobrem aquele ponto.

### Regras de negócio

1. `address` segue o formato GeoJSON **Point**; `coverageArea` segue o formato GeoJSON **MultiPolygon**.
2. `document` é **único** entre os parceiros (viola → `409 Conflict`).
3. `id` é único e **não precisa ser inteiro** (tratado como `String`).
4. Coordenadas GeoJSON são `[longitude, latitude]` — nesta ordem, **não** `[lat, lng]`.
5. A busca combina dois critérios: filtrar por área que **intersecta** o ponto (`$geoIntersects`) e ordenar pela **distância** do endereço ao ponto (`$nearSphere`).

## Status dos requisitos

| # | Requisito | Status | Onde |
|---|---|---|---|
| 1 | Criar um parceiro | ✅ | `POST /partners` |
| 2 | Carregar parceiro pelo `id` | ✅ | `GET /partners/{id}` |
| 3 | Buscar parceiro mais próximo que cobre um ponto | ✅ | `GET /partners/search?lng=&lat=` |
| 4 | Multiplataforma / containerizado | ✅ | `compose.yaml` (MongoDB), Testcontainers |
| 5 | Documentação de execução local e produção | ✅ | este README + [`doc/`](doc/README.md) |

## Endpoints

| Método | Path | Função |
|---|---|---|
| `POST` | `/partners` | Cadastra um parceiro. `201 Created` + header `Location`. |
| `GET` | `/partners/{id}` | Retorna um parceiro pelo `id`. `404` se não existir. |
| `GET` | `/partners/search?lng={lng}&lat={lat}` | Parceiro mais próximo que cobre o ponto. `404` se nenhum cobre. |

Especificação completa (request/response, erros, exemplos) em [`doc/DOCUMENTATION.md`](doc/DOCUMENTATION.md). Com a app no ar, o Swagger UI fica em `http://localhost:8080/swagger-ui.html`.

## Quickstart

**Pré-requisitos:** JDK 21 e Docker Desktop em execução.

```bash
# Modo dev: a app sobe o MongoDB via docker-compose automaticamente
./gradlew bootRun
```

O `spring-boot-docker-compose` lê o `compose.yaml` e sobe o MongoDB sozinho; o profile `seed` (ativo por padrão) carrega os parceiros de exemplo no startup. A API responde em `http://localhost:8080`.

```bash
# Subir só a infraestrutura (Mongo + mongo-express), sem a app
docker compose up -d
```

```bash
# Modo full container: app + Mongo juntos (faz o build da imagem)
docker compose --profile full up --build
```

O serviço `app` fica atrás do profile `full`, então `docker compose up` (e o `bootRun`) sobem só a infraestrutura — o full container é opt-in via `--profile full`. Passo a passo completo, profiles e troubleshooting em [`doc/DEVELOPMENT.md`](doc/DEVELOPMENT.md).

## Como rodar os testes

```bash
./gradlew test                 # testes unitários (JUnit 5 + AssertJ + Mockito)
./gradlew integrationTest      # testes de integração (Testcontainers MongoDB real)
./gradlew jacocoTestReport     # relatório de cobertura (HTML em build/reports/jacoco)
./gradlew pitest               # mutation testing (relatório em build/reports/pitest)
```

Estratégia de testes, Object Mother e gates de qualidade em [`doc/TESTS.md`](doc/TESTS.md).

## Stack

| Camada | Tecnologias |
|---|---|
| Linguagem / build | Java 21 (LTS), Gradle (Kotlin DSL) |
| Framework | Spring Boot 3.5.14 (Web, Validation, Actuator) |
| Persistência | MongoDB 7.0 + Spring Data MongoDB (GeoJSON nativo) |
| Migrations | Mongock 5.5.1 (índices `2dsphere` e `unique`) |
| API docs | springdoc-openapi 2.8.6 (Swagger UI) |
| Observabilidade | Logback structured (logstash JSON) + correlation id |
| Testes | JUnit 5, AssertJ, Mockito, Testcontainers |
| Qualidade | JaCoCo (gate 85% linhas / 75% branches), Pitest (mutation) |

Justificativas de cada escolha em [`doc/DOCUMENTATION.md`](doc/DOCUMENTATION.md#1-stack) e nos [ADRs](doc/README.md#adrs).

## Arquitetura

Arquitetura **hexagonal (ports & adapters)** com layout horizontal: o domínio é Java puro (sem Spring, sem Mongo), os casos de uso orquestram a regra de negócio através de **ports**, e os **adapters** (web, persistência, seed) ligam o núcleo ao mundo externo. MongoDB foi escolhido pelo suporte nativo a GeoJSON (`$geoIntersects`, `$nearSphere`).

```mermaid
flowchart LR
    Client([Cliente HTTP]) -->|REST/JSON| API[partners-api]
    API -->|Spring Data + MongoTemplate| DB[(MongoDB 7.0<br/>coleção partners)]
    API -.->|Mongock no startup| DB
    Seed[(sample-partners.json)] -.->|profile seed| API
```

Detalhes de pacotes, fluxos críticos e diagramas em [`doc/ARCHITECTURE.md`](doc/ARCHITECTURE.md).

## Decisões em destaque

| ADR | Tema |
|---|---|
| [0001](doc/adr/0001-arquitetura-hexagonal.md) | Arquitetura hexagonal (ports & adapters) |
| [0002](doc/adr/0002-mongodb-geojson-para-busca-geoespacial.md) | MongoDB + GeoJSON para busca geoespacial |
| [0003](doc/adr/0003-mongock-para-versionamento-de-schema.md) | Mongock para versionamento de schema |
| [0004](doc/adr/0004-validacao-em-tres-camadas.md) | Validação em três camadas |
| [0005](doc/adr/0005-problem-details-rfc7807.md) | Tratamento de erros com Problem Details (RFC 7807) |
| [0006](doc/adr/0006-object-mother-para-fixtures.md) | Object Mother para fixtures de teste |

## Deploy em produção

Sugestões prontas para **Fly.io** e **Railway** (free tier suficiente para o desafio), além de visão geral de **AWS ECS** e **Google Cloud Run**, em [`doc/DEPLOYMENT.md`](doc/DEPLOYMENT.md).

## Documentação

| Documento | Para quê |
|---|---|
| [`doc/README.md`](doc/README.md) | Índice da documentação e por onde começar |
| [`doc/ARCHITECTURE.md`](doc/ARCHITECTURE.md) | Arquitetura, pacotes, fluxos e diagramas |
| [`doc/DOCUMENTATION.md`](doc/DOCUMENTATION.md) | Referência da API (stack, schema, erros, endpoints) |
| [`doc/DEVELOPMENT.md`](doc/DEVELOPMENT.md) | Setup local, comandos, profiles, migrations |
| [`doc/TESTS.md`](doc/TESTS.md) | Estratégia de testes, Object Mother, JaCoCo, Pitest |
| [`doc/DEPLOYMENT.md`](doc/DEPLOYMENT.md) | Deploy em produção (Fly.io, Railway, ECS, Cloud Run) |
| [`doc/adr/`](doc/README.md#adrs) | Architecture Decision Records |
| [`PROGRESS.md`](PROGRESS.md) | Notas de domínio, decisões e roadmap por fases |
