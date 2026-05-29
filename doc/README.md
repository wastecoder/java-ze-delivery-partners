# Documentação

Esta pasta concentra a documentação técnica do `partners-api`. O [README da raiz](../README.md) é o ponto de entrada e um resumo; aqui está o detalhe.

## Documentos

| Documento | Para quê serve |
|---|---|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Arquitetura hexagonal, estrutura de pacotes, fluxos críticos e diagramas (contexto, sequência, classes). |
| [DOCUMENTATION.md](DOCUMENTATION.md) | Referência da API: stack, schema do MongoDB, taxonomia de erros e especificação dos endpoints. |
| [DEVELOPMENT.md](DEVELOPMENT.md) | Como rodar localmente, comandos Gradle, profiles, variáveis de configuração, migrations Mongock e Docker. |
| [TESTS.md](TESTS.md) | Estratégia de testes, padrão Object Mother, estilo de teste, JaCoCo e Pitest. |
| [DEPLOYMENT.md](DEPLOYMENT.md) | Deploy em produção: Fly.io, Railway, AWS ECS e Google Cloud Run. |
| [CHALLENGE.md](CHALLENGE.md) | Enunciado original do desafio (AB InBev / Zé Delivery). |

## ADRs

Architecture Decision Records — o *porquê* de cada decisão estrutural.

| ADR | Tema |
|---|---|
| [0001](adr/0001-arquitetura-hexagonal.md) | Arquitetura hexagonal (ports & adapters) |
| [0002](adr/0002-mongodb-geojson-para-busca-geoespacial.md) | MongoDB + GeoJSON para busca geoespacial |
| [0003](adr/0003-mongock-para-versionamento-de-schema.md) | Mongock para versionamento de schema |
| [0004](adr/0004-validacao-em-tres-camadas.md) | Validação em três camadas |
| [0005](adr/0005-problem-details-rfc7807.md) | Tratamento de erros com Problem Details (RFC 7807) |
| [0006](adr/0006-object-mother-para-fixtures.md) | Object Mother para fixtures de teste |

## Por onde começar

- Quero **usar a API** → [DOCUMENTATION.md](DOCUMENTATION.md)
- Quero **rodar localmente** → [DEVELOPMENT.md](DEVELOPMENT.md)
- Quero **entender a arquitetura** → [ARCHITECTURE.md](ARCHITECTURE.md)
- Quero **entender o porquê das decisões** → [ADRs](#adrs)
- Quero **escrever ou rodar testes** → [TESTS.md](TESTS.md)
- Quero **colocar em produção** → [DEPLOYMENT.md](DEPLOYMENT.md)

## Convenções de manutenção

- **Mermaid sempre que possível** — diagramas viram código versionável e revisável em diff.
- **Tabelas em vez de prosa** ao enumerar campos, comandos, status ou erros.
- **Linkar entre docs** quando um conceito aparece em mais de um lugar, em vez de duplicar.
- **Adicionar um ADR antes de mudar uma decisão estrutural** — não silenciosamente. Ao substituir, datar o status do ADR antigo.
- **Documentação em português; código em inglês** (ver [CLAUDE.md](../CLAUDE.md)).
