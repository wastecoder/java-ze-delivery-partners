# ADR-0002: MongoDB + GeoJSON para busca geoespacial

## Status

Aceito.

## Contexto

A funcionalidade central é: dada uma coordenada, encontrar o parceiro **mais próximo** entre os que têm **área de cobertura contendo** o ponto. Isso exige duas operações geoespaciais combinadas — *point-in-polygon* (a área cobre o ponto?) e *nearest* (qual o endereço mais próximo?) — sobre dados GeoJSON (`Point` e `MultiPolygon`). Performance importa: quanto mais parceiros, mais rápido a busca deve ser.

## Decisão

Usar **MongoDB** como banco, pelo suporte **nativo a GeoJSON**:

- Índices `2dsphere` em `coverageArea` e `address`.
- A busca combina `coverageArea $geoIntersects {ponto}` (filtra áreas que contêm o ponto) com `address $nearSphere {ponto}` (ordena por distância), com `limit(1)`. Implementada em `PartnerRepositoryImpl.findNearestCoveringPoint` via `MongoTemplate`.
- Índice `unique` em `document` garante a unicidade do documento no nível do banco.

GeoJSON tem armadilhas tratadas no domínio: coordenadas são `[longitude, latitude]`; `MultiPolygon` tem três níveis de aninhamento; cada anel deve ser fechado.

## Alternativas consideradas

- **PostgreSQL + PostGIS.** Rejeitada. Embora PostGIS seja poderoso, exigiria modelar geometria em SQL e mapear GeoJSON manualmente; o MongoDB resolve o caso de uso com operadores nativos e menos cerimônia. **Decisão fechada** — não reabrir.
- **Cálculo geoespacial em memória na aplicação.** Rejeitada: não escala com o número de parceiros e joga para a app uma responsabilidade que o banco indexa nativamente.

## Consequências

**Positivas:**
- Query geoespacial expressa diretamente com operadores nativos e acelerada por índice `2dsphere`.
- Modelo de documento casa naturalmente com GeoJSON; pouco mapeamento.

**Negativas / custos:**
- Sem transações multi-documento no fluxo (não necessárias aqui).
- Testes geoespaciais precisam de Mongo real (Testcontainers) — mocks divergem. Ver [TESTS.md](../TESTS.md).
- A ordem `[lng, lat]` e o fechamento de anéis são fonte de bug se não validados — por isso o domínio valida na construção.
