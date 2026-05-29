# Desenvolvimento

Tudo o que você precisa para rodar e mexer no `partners-api` localmente.

- [1. Pré-requisitos](#1-pré-requisitos)
- [2. Subir o ambiente](#2-subir-o-ambiente)
- [3. Comandos úteis](#3-comandos-úteis)
- [4. Profiles](#4-profiles)
- [5. Configuração](#5-configuração)
- [6. Migrations (Mongock)](#6-migrations-mongock)
- [7. Docker](#7-docker)
- [8. Onde achar as coisas no código](#8-onde-achar-as-coisas-no-código)

## 1. Pré-requisitos

- **JDK 21** (o build usa toolchain Gradle; basta ter um JDK 21 disponível).
- **Docker Desktop** em execução — necessário para `bootRun` (docker-compose) e para os testes de integração (Testcontainers).
- O wrapper do Gradle já vem versionado (`gradlew.bat` / `gradlew`). Não precisa instalar Gradle.

## 2. Subir o ambiente

### 2.1 Modo dev (app local + Mongo em container)

```bash
.\gradlew.bat bootRun
```

O `spring-boot-docker-compose` lê o `compose.yaml` e sobe o MongoDB automaticamente; a app roda fora do container. O profile `seed` (ativo por padrão) carrega os parceiros de exemplo no startup. API em `http://localhost:8080`.

### 2.2 Só a infraestrutura

```bash
docker compose up -d        # sobe mongodb + mongo-express
docker compose ps           # status
```

- MongoDB: `localhost:27017` (usuário `root` / senha `secret`).
- mongo-express (UI web do Mongo): `http://localhost:8081` (basic auth `admin` / `admin`).

### 2.3 Parar tudo

```bash
docker compose down         # para os containers (mantém o volume mongo_data)
docker compose down -v      # para e apaga o volume (zera o banco)
```

### 2.4 Dev pela IDE

Rodar `TestPartnersApiApplication` (em `src/test/java`) sobe um servidor dev apoiado por um Mongo via Testcontainers, em vez do compose.

## 3. Comandos úteis

| Comando | O que faz |
|---|---|
| `.\gradlew.bat bootRun` | Roda a app (sobe o Mongo via compose). |
| `.\gradlew.bat build` | Build completo, incluindo testes e verificação de cobertura. |
| `.\gradlew.bat test` | Testes unitários (exclui `*IntegrationTest`). |
| `.\gradlew.bat integrationTest` | Testes de integração (Testcontainers Mongo). |
| `.\gradlew.bat check` | Roda testes + integração + gate de cobertura JaCoCo. |
| `.\gradlew.bat jacocoTestReport` | Gera o relatório de cobertura (HTML/XML). |
| `.\gradlew.bat pitest` | Mutation testing. |
| `.\gradlew.bat test --tests "com.wastecoder.partners.SomeClassTest"` | Uma classe de teste. |
| `.\gradlew.bat test --tests "com.wastecoder.partners.SomeClassTest.someMethod"` | Um método de teste. |

Detalhes de testes e relatórios em [TESTS.md](TESTS.md).

## 4. Profiles

- **`seed`** — ativo por padrão (`spring.profiles.active: seed` no `application.yaml`). Dispara o `PartnerSeederRunner` (um `CommandLineRunner` `@Profile("seed")`), que carrega `src/main/resources/seed/sample-partners.json` no startup. A carga é idempotente: respeita o índice `unique` em `document`, então rodar de novo não duplica parceiros.
- **Desativar o seed:** rode sem o profile, por exemplo `SPRING_PROFILES_ACTIVE= .\gradlew.bat bootRun` (ou ajuste `spring.profiles.active`). Em produção o profile `seed` **não** deve estar ativo (ver [DEPLOYMENT.md](DEPLOYMENT.md)).

## 5. Configuração

Definida em [`src/main/resources/application.yaml`](../src/main/resources/application.yaml). As credenciais e a URI são parametrizadas por variáveis de ambiente, documentadas no [`.env.example`](../.env.example) versionado — copie-o para um `.env` local (gitignored) e ajuste os valores.

| Chave | Default | Para quê |
|---|---|---|
| `spring.data.mongodb.uri` | `${SPRING_DATA_MONGODB_URI:-mongodb://root:secret@localhost:27017/partners?authSource=admin}` | Conexão com o Mongo. Em produção, setar a env `SPRING_DATA_MONGODB_URI`. |
| `spring.data.mongodb.auto-index-creation` | `false` | Índices são criados pelo Mongock, não pelo Spring Data. |
| `spring.docker.compose.enabled` | `true` | Sobe o `compose.yaml` automaticamente no `bootRun`. |
| `mongock.enabled` | `true` | Liga as migrations Mongock. |
| `mongock.migration-scan-package` | `...adapter.config.mongock.migrations` | Onde estão os changelogs. |
| `logging.structured.format.console` | `logstash` | Logs em JSON (nativo do Spring Boot 3.4+). |
| `logging.level.com.wastecoder.partners` | `INFO` | Nível de log da aplicação. |
| `problem-details.base-uri` | `https://wastecoder.com/problems` | Base do `type` URI nas respostas Problem Details. |

### 5.1 Variáveis de ambiente (`.env`)

As variáveis abaixo são consumidas pelo `docker compose` (interpolação `${VAR:-default}` no `compose.yaml`). O `docker compose` lê o `.env` da raiz automaticamente; sem `.env`, valem os defaults — então `docker compose up` funciona num clone novo.

| Variável | Default | Consumida por |
|---|---|---|
| `MONGO_INITDB_ROOT_USERNAME` | `root` | mongodb + mongo-express |
| `MONGO_INITDB_ROOT_PASSWORD` | `secret` | mongodb + mongo-express |
| `MONGO_INITDB_DATABASE` | `partners` | mongodb |
| `MONGO_PORT` | `27017` | mongodb (porta no host) |
| `MONGO_EXPRESS_USERNAME` | `admin` | mongo-express (basic auth) |
| `MONGO_EXPRESS_PASSWORD` | `admin` | mongo-express (basic auth) |
| `MONGO_EXPRESS_PORT` | `8081` | mongo-express (porta no host) |
| `SPRING_DATA_MONGODB_URI` | (vazio) | app Spring — produção / futuro serviço `app` (item 29). **Não** é lido pelo `bootRun` em dev. |

> O app rodando via `./gradlew bootRun` roda **fora** do Docker e **não** lê o `.env`; em dev ele usa o default da `spring.data.mongodb.uri` no `application.yaml`. `SPRING_DATA_MONGODB_URI` só tem efeito quando setada como env real (produção) ou pelo serviço `app` do compose (item 29).

## 6. Migrations (Mongock)

Os índices da coleção `partners` são criados por um changelog Mongock, não por `auto-index-creation`.

### 6.1 Changelog atual

| Changelog | Conteúdo |
|---|---|
| `V001__CreatePartnerIndexes` | `coverageArea_2dsphere`, `address_2dsphere`, `document_unique`. |

Veja [`adapter/config/mongock/migrations/V001__CreatePartnerIndexes.java`](../src/main/java/com/wastecoder/partners/adapter/config/mongock/migrations/V001__CreatePartnerIndexes.java).

### 6.2 Como criar uma migration nova

1. Crie uma classe em `adapter/config/mongock/migrations` seguindo o padrão `VNNN__Descricao`.
2. Anote com `@ChangeUnit(id = "...", order = "NNN", author = "...")`.
3. Implemente `@Execution` (a mudança) e `@RollbackExecution` (a reversão), recebendo `MongoTemplate` no construtor.
4. O `order` deve ser maior que o do último changelog. Mongock registra o que já rodou e só executa os pendentes.

## 7. Docker

Serviços do [`compose.yaml`](../compose.yaml):

| Serviço | Imagem | Portas | Notas |
|---|---|---|---|
| `mongodb` | `mongo:7.0` | `${MONGO_PORT:-27017}` | Healthcheck via `mongosh ping`; volume `mongo_data`. |
| `mongo-express` | `mongo-express:1.0.2` | `${MONGO_EXPRESS_PORT:-8081}` | UI web; sobe após o Mongo ficar *healthy*. |
| `app` | build local (`Dockerfile`) | `${APP_PORT:-8080}` | A app empacotada. Atrás do profile `full` (ver abaixo); `depends_on` o Mongo *healthy*. |

As credenciais e portas vêm de variáveis com default (`${VAR:-default}`), preenchidas pelo `.env` quando presente (ver §5.1). Sem `.env`, os defaults mantêm o `docker compose up` funcionando.

### 7.1 Modo full container

O serviço `app` fica atrás do profile **`full`** do compose, então não é iniciado por `docker compose up` nem pelo `bootRun` (que sobe os serviços do compose) — isso evita conflito de porta com a app local. Para subir app + Mongo juntos:

```bash
docker compose --profile full up --build
```

O `Dockerfile` é multi-stage (`gradle:8-jdk21` faz o `bootJar`; `eclipse-temurin:21-jre-alpine` roda só o `.jar`). Dentro da rede do compose a app alcança o Mongo no host `mongodb` — o serviço `app` monta sua própria `SPRING_DATA_MONGODB_URI` a partir das credenciais (não usa a do `.env`, que aponta para `localhost`). O profile Spring `seed` fica ligado por padrão, então o full container já sobe com os parceiros de exemplo.

## 8. Onde achar as coisas no código

| O que você quer mexer | Onde está |
|---|---|
| Endpoints HTTP | `adapter/web/PartnerController.java` |
| Mapeamento de erros → HTTP | `adapter/web/GlobalExceptionHandler.java` + `ProblemType.java` |
| Regra de negócio (casos de uso) | `application/usecase/` |
| Contrato de persistência | `application/port/out/PartnerRepository.java` |
| Query geoespacial | `adapter/persistence/PartnerRepositoryImpl.java` |
| Modelo de domínio | `domain/` (e `domain/geo/`) |
| Índices do Mongo | `adapter/config/mongock/migrations/` |
| Carga de dados de exemplo | `adapter/seed/` |
| Configuração | `src/main/resources/application.yaml` |
