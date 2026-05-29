# ADR-0003: Mongock para versionamento de schema

## Status

Aceito.

## Contexto

Os índices da coleção `partners` (`2dsphere` em `coverageArea` e `address`, `unique` em `document`) são essenciais para a correção e a performance. Criá-los de forma implícita (`auto-index-creation`) é frágil: a criação fica acoplada ao mapeamento das entidades, sem histórico nem controle de quando roda, e dificil de versionar/reverter. Precisamos de migrations versionadas — mas o banco é MongoDB, não relacional.

## Decisão

Usar **Mongock** (`5.5.1`) para versionar o schema:

- `spring.data.mongodb.auto-index-creation: false` — o Spring Data **não** cria índices.
- Os índices são criados por um changelog Mongock: `V001__CreatePartnerIndexes` (em `adapter/config/mongock/migrations`), com `@Execution` criando os três índices e `@RollbackExecution` removendo-os.
- Novos changelogs seguem o padrão `VNNN__Descricao` com `order` crescente; Mongock registra o que já rodou e executa só os pendentes no startup.

## Alternativas consideradas

- **Flyway.** Rejeitada: é **SQL-only**, não funciona com MongoDB.
- **`auto-index-creation: true`.** Rejeitada: sem versionamento nem rollback explícito; acopla criação de índice ao mapeamento; comportamento implícito no startup.
- **Liquibase.** Não adotada: o suporte a MongoDB é menos direto que o do Mongock para este caso.

## Consequências

**Positivas:**
- Índices versionados, auditáveis e reversíveis; criação determinística no startup.
- Caminho claro para evoluir o schema (novos changelogs ordenados).

**Negativas / custos:**
- Uma dependência e um padrão a mais para manter.
- Changelogs aplicados não devem ser editados — mudanças vêm como novos changelogs.
