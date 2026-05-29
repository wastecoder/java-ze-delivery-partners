# Testes

Estratégia, padrões e ferramentas de qualidade do `partners-api`.

- [1. Estratégia](#1-estratégia)
- [2. Estrutura de pastas](#2-estrutura-de-pastas)
- [3. Object Mother](#3-object-mother)
- [4. Estilo de teste unitário](#4-estilo-de-teste-unitário)
- [5. Testes de integração](#5-testes-de-integração)
- [6. JaCoCo (cobertura)](#6-jacoco-cobertura)
- [7. Pitest (mutation testing)](#7-pitest-mutation-testing)
- [8. Como adicionar um teste novo](#8-como-adicionar-um-teste-novo)

## 1. Estratégia

Duas naturezas de teste, separadas por sufixo de classe:

| Tipo | Sufixo | Ferramentas | Roda em |
|---|---|---|---|
| Unitário | `*Test` | JUnit 5 + AssertJ + Mockito | `./gradlew test` |
| Integração | `*IntegrationTest` | JUnit 5 + Testcontainers (Mongo real) | `./gradlew integrationTest` |

A task `test` **exclui** `*IntegrationTest`; a `integrationTest` os inclui e roda depois (`shouldRunAfter`). O gate de cobertura (`check`) depende das duas.

> Testes de integração **devem** usar o Mongo real via Testcontainers ([`TestcontainersConfiguration`](../src/test/java/com/wastecoder/partners/TestcontainersConfiguration.java)). Não mockar o driver — queries geoespaciais (`$geoIntersects`/`$nearSphere`) divergem silenciosamente de mocks. Ver [ADR-0002](adr/0002-mongodb-geojson-para-busca-geoespacial.md).

## 2. Estrutura de pastas

`src/test` espelha `src/main`, mais o pacote `testsupport`:

```
src/test/java/com/wastecoder/partners
├── domain/                         # testes de VOs e geometria (unit)
│   ├── PartnerIdTest, DocumentTest
│   └── geo/ PointTest, LinearRingTest, PolygonTest, MultiPolygonTest
├── application/usecase/            # testes de casos de uso (unit, ports mockados)
├── adapter/
│   ├── web/                        # PartnerControllerTest (unit), *IntegrationTest, GlobalExceptionHandlerTest
│   │   └── logging/                # CorrelationIdFilterTest
│   ├── persistence/                # PartnerRepositoryImplTest + *IntegrationTest
│   ├── seed/                       # SamplePartnerJsonMapperTest + PartnerSeederIntegrationTest
│   └── config/mongock/             # MongockChangelogIntegrationTest
├── testsupport/mother/             # Object Mothers
├── TestcontainersConfiguration     # bean reutilizável do Mongo container
└── TestPartnersApiApplication      # servidor dev apoiado em Testcontainers
```

## 3. Object Mother

Fixtures **sempre** via padrão Object Mother (Martin Fowler, estilo clássico) — nunca construção ad-hoc inline de objetos de domínio, commands, documents ou payloads. As Mothers vivem em `src/test/java/com/wastecoder/partners/testsupport/mother/`.

Regras (ver [ADR-0006](adr/0006-object-mother-para-fixtures.md) e o [CLAUDE.md](../CLAUDE.md)):

- Cada Mother é uma classe `final` com **construtor privado** e só **métodos estáticos**.
- Métodos nomeados pelo **cenário** que produzem: `aValidPartner()`, `aCommandWithBlankTradingName()`, `aPartnerCoveringOriginWithNearbyAddress()`.
- **Sem** builders `with*` nem API fluente. Precisa de um cenário novo? Adicione um método novo.
- Valores canônicos como `public static final` (ex.: `PartnerMother.DEFAULT_TRADING_NAME`), para os testes assertarem contra a constante em vez de duplicar literais.

| Mother | Para quê |
|---|---|
| `PartnerMother` | Agregado `Partner` (válido, cobrindo origem, endereço próximo/distante). |
| `PartnerIdMother`, `DocumentMother` | Value objects. |
| `PointMother`, `LinearRingMother`, `PolygonMother`, `MultiPolygonMother` | Geometria GeoJSON. |
| `CreatePartnerCommandMother` | Command de entrada do caso de uso. |
| `CreatePartnerRequestPayloadMother` | Payload JSON do request web. |
| `PartnerDocumentMother` | Documento de persistência Mongo. |

## 4. Estilo de teste unitário

Alinhado ao projeto `picpay-simplificado`:

- `@ExtendWith(MockitoExtension.class)` com campos `@Mock` (em vez de `mock(...)` manual).
- Todo `@Test` com `@DisplayName("GIVEN ... WHEN ... THEN ...")`.
- Corpo estruturado com comentários `// Given`, `// When`, `// Then`.
- Invocar o SUT por `Assertions.assertDoesNotThrow(() -> ...)` nos caminhos felizes e `Assertions.assertThrows(Ex.class, () -> ...)` nos de falha — capturando a exceção quando for assertar sobre seus campos.
- AssertJ `assertThat` só para asserções de valor, **nunca** para invocar o SUT (não usar `assertThatThrownBy`).
- Testes web com `MockMvc` dispensam `assertDoesNotThrow`/`assertThrows` (o `@RestControllerAdvice` traduz exceção em resposta HTTP, verificada por `andExpect(status()...)`), mas mantêm Given/When/Then + `@DisplayName`.

## 5. Testes de integração

- Usam `@SpringBootTest` (ou fatias) com o Mongo real via `TestcontainersConfiguration`.
- Cobrem o que mocks não conseguem garantir: a query geoespacial (`PartnerRepositoryImplIntegrationTest`), os índices do Mongock (`MongockChangelogIntegrationTest`), a carga de seed (`PartnerSeederIntegrationTest`), o filtro de correlation id (`CorrelationIdIntegrationTest`) e o fluxo HTTP completo (`PartnerControllerIntegrationTest`).
- Docker Desktop precisa estar rodando.

## 6. JaCoCo (cobertura)

- Versão `0.8.12`. Gate no build (`jacocoTestCoverageVerification`, ligado ao `check`):

| Counter | Mínimo |
|---|---|
| `LINE` | 85% |
| `BRANCH` | 75% |

- Excludes (código sem lógica para cobrir): `**/adapter/web/dto/**`, `**/adapter/persistence/document/**`, `PartnersApiApplication.class`.
- O relatório agrega os `.exec` de `test` e `integrationTest`.

```bash
.\gradlew.bat jacocoTestReport       # HTML em build/reports/jacoco/test/html/index.html
.\gradlew.bat check                  # roda o gate (falha se abaixo do mínimo)
```

## 7. Pitest (mutation testing)

- Versão `1.17.4` (plugin JUnit5 `1.2.1`), mutators `STRONGER`.
- Alvos: `com.wastecoder.partners.application.*` e `...adapter.web.*Controller`.
- Thresholds: mutação 80%, cobertura 80%.

```bash
.\gradlew.bat pitest                 # relatório em build/reports/pitest/index.html
```

## 8. Como adicionar um teste novo

1. Escolha a natureza: lógica isolada → unitário (`*Test`); algo que toca o Mongo/geoespacial → integração (`*IntegrationTest`).
2. Reaproveite/estenda uma **Mother** para o cenário; se faltar cenário, adicione um método estático nomeado a ela (não construa inline).
3. Siga o estilo da [seção 4](#4-estilo-de-teste-unitário): `@DisplayName` GIVEN/WHEN/THEN + Given/When/Then.
4. Caso de uso → mocke os ports out. Controller → `MockMvc` + `andExpect(status()...)`. Persistência/geoespacial → integração com Testcontainers.
5. Rode `./gradlew test` (ou `integrationTest`) e confira o gate com `./gradlew check`.
