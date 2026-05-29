# ADR-0005: Tratamento de erros com Problem Details (RFC 7807)

## Status

Aceito.

## Contexto

A API precisa de respostas de erro consistentes e legíveis por máquina, sem vazar detalhes internos (stack traces, mensagens de exceção cruas) e sem que regra de negócio precise conhecer HTTP. O domínio sinaliza problemas via exceções (`DocumentAlreadyRegisteredException`, `PartnerNotFoundException`, `NoPartnerCoversPointException`, `InvalidGeometryException`, ...), mas essas exceções **não devem** saber sobre status HTTP.

## Decisão

Adotar **Problem Details (RFC 7807)** com um único ponto de tradução:

- O `@RestControllerAdvice` `GlobalExceptionHandler` é o **único** lugar que mapeia exceção → resposta HTTP. Cada handler devolve um `ProblemDetail`.
- O enum `ProblemType` é a taxonomia: cada entrada tem `slug`, `title` e `HttpStatus`. O campo `type` da resposta é montado como `{problem-details.base-uri}/{slug}` (base configurável em `application.yaml`, default `https://wastecoder.com/problems`).
- Mapeamento: `InvalidGeometryException`/`InvalidDomainValueException`/validações → 400; `PartnerNotFoundException`/`NoPartnerCoversPointException` → 404; `DocumentAlreadyRegisteredException` → 409; `DomainException` (catch-all) → 400; qualquer `Exception` → 500 com detalhe **genérico** (nunca ecoa `ex.getMessage()`; loga o stack em ERROR).
- Respostas de validação (`ConstraintViolationException` / `MethodArgumentNotValidException`) carregam um array `errors[]` de `{field, message}`, para o cliente dirigir feedback de formulário sem parsear `detail`. Erros com contexto (documento duplicado, ponto sem cobertura) anexam propriedades extras (`document`, `longitude`/`latitude`, `partnerId`).

A tabela completa está em [DOCUMENTATION.md §4](../DOCUMENTATION.md#4-erros-http).

## Alternativas consideradas

- **Corpo de erro ad-hoc por endpoint.** Rejeitada: inconsistente e não-padrão.
- **`@ResponseStatus` nas exceções de domínio.** Rejeitada: acoplaria o domínio a HTTP — exatamente o que a arquitetura evita.
- **Deixar o status 500 padrão do Spring vazar mensagens.** Rejeitada: vaza detalhes internos; duplicação seria reportada como 500 em vez de 409.

## Consequências

**Positivas:**
- Respostas de erro padronizadas (RFC 7807) e previsíveis; `type` estável para clientes.
- Domínio permanece HTTP-agnóstico; toda a tradução vive em um arquivo.
- `errors[]` habilita feedback de formulário direto.

**Negativas / custos:**
- Toda nova exceção de domínio exige uma entrada em `ProblemType` e um handler.
- O `base-uri` precisa ser configurado por ambiente para o `type` apontar para um domínio real.
