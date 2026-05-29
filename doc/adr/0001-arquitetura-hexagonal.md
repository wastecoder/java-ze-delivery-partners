# ADR-0001: Arquitetura hexagonal (ports & adapters)

## Status

Aceito.

## Contexto

O desafio é avaliado, entre outros atributos, por **separação de conceitos**, **testabilidade** e **manutenibilidade**. O layout padrão do Spring (`controller` / `service` / `repository`) tende a misturar regra de negócio com framework: a regra vaza para dentro de classes anotadas com `@Service`, o domínio acaba dependendo de Spring e Mongo, e testar a lógica exige subir contexto ou mockar infraestrutura.

A lógica central aqui é geoespacial e tem invariantes próprias (faixas de coordenadas, anéis fechados, MultiPolygon com três níveis, documento único). Vale isolá-la do mecanismo de persistência e do transporte HTTP.

## Decisão

Adotar **arquitetura hexagonal (ports & adapters)** com layout horizontal sob `com.wastecoder.partners`:

- `domain/` — agregados, value objects, geometria e exceções. Java puro; a única dependência externa permitida no agregado `Partner` é `jakarta.validation.constraints.*`. Sem Spring, sem Mongo, sem Lombok.
- `application/` — casos de uso (`usecase/`), **ports** de entrada (`port/in/`) e saída (`port/out/`), e `viewmodel/` com Commands/Results.
- `adapter/` — `web/` (REST + Problem Details), `persistence/` (Mongo), `seed/` (carga de exemplo), `config/` (Mongock).

**Regra de dependência:** sempre apontando para dentro — adapter → application → domain. O domínio não conhece HTTP nem banco.

**A convenção de nomes carrega o papel arquitetural** (`*UseCase`, `*UseCaseImpl`, `*Repository`, `*RepositoryImpl`, `*Document`, `*Request`/`*Response`) — ver a tabela em [ARCHITECTURE.md](../ARCHITECTURE.md#sufixo--papel--localização).

## Alternativas consideradas

- **MVC flat (`controller`/`service`/`repository`).** Rejeitada: mistura regra de negócio com framework; domínio acoplado a Spring/Mongo; pior testabilidade. O `PROGRESS.md` rejeita isso explicitamente.
- **Hexagonal por feature module** (como no `picpay-simplificado`). Não adotada: o domínio aqui é essencialmente um agregado (`Partner`); um único módulo coeso não justifica fatiar por feature.

## Consequências

**Positivas:**
- Domínio é Java puro, testável sem contexto Spring.
- Trocar o adapter (ex.: outro banco) não toca a regra de negócio.
- Fronteiras explícitas via ports facilitam mockar nos testes de caso de uso.

**Negativas / custos:**
- Mais arquivos e indireções (ports + impls + mappers) do que o MVC flat.
- A convenção de sufixos vira um contrato que precisa ser respeitado.
