# Deploy em produção

Como colocar o `partners-api` em produção. O foco é **simplicidade** — o avaliador do desafio precisa subir o serviço sozinho. As opções sugeridas têm free tier suficiente.

- [1. Pré-requisitos](#1-pré-requisitos)
- [2. Variáveis de ambiente](#2-variáveis-de-ambiente)
- [3. Fly.io](#3-flyio)
- [4. Railway](#4-railway)
- [5. AWS ECS](#5-aws-ecs)
- [6. Google Cloud Run](#6-google-cloud-run)
- [7. Checklist de produção](#7-checklist-de-produção)

## 1. Pré-requisitos

A app já está pronta para empacotar:

1. **`Dockerfile` multi-stage** (na raiz):
   - Stage 1 (`gradle:8-jdk21`): `gradle bootJar`.
   - Stage 2 (`eclipse-temurin:21-jre-alpine`): recebe só o `.jar` e roda `java -jar`.
2. **`.env` / `.env.example`**: as variáveis que produção precisa setar estão documentadas no [`.env.example`](../.env.example) versionado.

Construa a imagem com o próprio Docker — as plataformas abaixo fazem isso a partir do `Dockerfile`:

```bash
docker build -t partners-api .
```

Para rodar o stack completo localmente (app + Mongo), veja o modo full container em [DEVELOPMENT.md §7.1](DEVELOPMENT.md#71-modo-full-container).

A app **não** depende de um Mongo local em produção — aponte `SPRING_DATA_MONGODB_URI` para um **MongoDB Atlas** (free tier M0) ou para um Mongo gerenciado do provedor. Atlas é o caminho mais simples e portável entre Fly.io, Railway, ECS e Cloud Run.

## 2. Variáveis de ambiente

A lista canônica das variáveis (com os defaults de dev) está no [`.env.example`](../.env.example) versionado na raiz. As que o `docker compose` consome (credenciais do Mongo, mongo-express, portas) estão documentadas em [DEVELOPMENT.md §5.1](DEVELOPMENT.md#51-variáveis-de-ambiente-env). Em produção, foque nas variáveis do app abaixo — setadas como env reais na plataforma (as do `docker compose` só importam se você subir o Mongo via compose em vez de um Mongo gerenciado):

| Variável | Exemplo / valor em prod | Observação |
|---|---|---|
| `SPRING_DATA_MONGODB_URI` | `mongodb+srv://user:pass@cluster.mongodb.net/partners?retryWrites=true&w=majority` | Conexão com o Mongo gerenciado (Atlas). **Secret**. |
| `SPRING_PROFILES_ACTIVE` | *(vazio)* | **Não** ativar `seed` em produção — não pré-carregue os PDVs de exemplo. |
| `PROBLEM_DETAILS_BASE_URI` | `https://<seu-dominio>/problems` | Base do `type` URI das respostas de erro. |
| `SPRING_DOCKER_COMPOSE_ENABLED` | `false` | Desliga o docker-compose embutido (só faz sentido em dev). |
| `SERVER_PORT` | `8080` | A maioria das plataformas injeta a porta via `PORT` — mapeie se necessário. |

> Spring Boot mapeia env vars para propriedades por *relaxed binding*: `SPRING_DATA_MONGODB_URI` → `spring.data.mongodb.uri`.

## 3. Fly.io

Free tier cobre uma VM pequena. Mongo via **Atlas** (recomendado) ou volume.

```bash
# 1. Instalar e logar
fly auth login

# 2. Gerar fly.toml a partir do projeto (detecta o Dockerfile)
fly launch --no-deploy

# 3. Configurar secrets (não vão para o repositório)
fly secrets set SPRING_DATA_MONGODB_URI="mongodb+srv://..."
fly secrets set PROBLEM_DETAILS_BASE_URI="https://<app>.fly.dev/problems"
fly secrets set SPRING_DOCKER_COMPOSE_ENABLED=false

# 4. Deploy
fly deploy
```

No `fly.toml`, exponha a porta interna `8080` e configure o health check para `GET /actuator/health`.

## 4. Railway

Deploy direto do repositório; Railway detecta o `Dockerfile`.

1. **New Project → Deploy from GitHub repo** (aponte para o repositório privado).
2. Adicione o banco: **New → Database → MongoDB** (ou use Atlas e só configure a URI).
3. Em **Variables**, defina `SPRING_DATA_MONGODB_URI` (use a referência da variável do plugin Mongo), `PROBLEM_DETAILS_BASE_URI` e `SPRING_DOCKER_COMPOSE_ENABLED=false`.
4. Railway faz build e deploy automaticamente a cada push. A URL pública sai em **Settings → Networking**.

## 5. AWS ECS

Para quem já está na AWS (visão geral):

1. Build e push da imagem para o **ECR** (`docker build` / `docker push`).
2. Crie um **Task Definition** (Fargate) com o container, porta `8080` e as variáveis da [seção 2](#2-variáveis-de-ambiente) — segredos via **AWS Secrets Manager** / SSM Parameter Store.
3. Crie um **Service** atrás de um **Application Load Balancer**, com health check em `/actuator/health`.
4. Banco: **MongoDB Atlas** (mais simples) ou Amazon DocumentDB (compatível com a maior parte da API Mongo — validar os operadores geoespaciais antes).

## 6. Google Cloud Run

Serverless, escala a zero — ótimo para o free tier:

```bash
# Build e push para o Artifact Registry / Container Registry
gcloud builds submit --tag gcr.io/<projeto>/partners-api

# Deploy
gcloud run deploy partners-api \
  --image gcr.io/<projeto>/partners-api \
  --port 8080 \
  --allow-unauthenticated \
  --set-env-vars SPRING_DOCKER_COMPOSE_ENABLED=false,PROBLEM_DETAILS_BASE_URI=https://<url>/problems \
  --set-secrets SPRING_DATA_MONGODB_URI=mongodb-uri:latest
```

Banco em **MongoDB Atlas**. Cloud Run injeta `PORT=8080` por padrão, que casa com a porta do Spring Boot.

## 7. Checklist de produção

- [x] `Dockerfile` multi-stage versionado na raiz — a imagem é construída a partir dele.
- [ ] `SPRING_DATA_MONGODB_URI` apontando para Mongo gerenciado, **como secret** (nunca no repositório).
- [ ] Profile `seed` **desativado** (`SPRING_PROFILES_ACTIVE` sem `seed`).
- [ ] `SPRING_DOCKER_COMPOSE_ENABLED=false`.
- [ ] Índices: o **Mongock cria os índices no startup** (`coverageArea_2dsphere`, `address_2dsphere`, `document_unique`) — sem passo manual.
- [ ] Health check da plataforma apontando para `GET /actuator/health`.
- [ ] `PROBLEM_DETAILS_BASE_URI` com o domínio público.
