# ADR-0004: Validação em três camadas

## Status

Aceito.

## Contexto

A entrada precisa ser validada em pontos diferentes, com responsabilidades distintas: barrar requests malformados o quanto antes (camada web), garantir as invariantes do agregado, e impedir que value objects e geometrias inválidas sequer existam. Um detalhe do Java tem peso aqui: o **construtor canônico de um `record` não dispara Bean Validation sozinho** — anotar o record não basta; alguém precisa invocar o `Validator`.

## Decisão

Três camadas, com donos claros:

1. **DTO web** (`adapter/web/dto/request/*Request`) — Bean Validation disparado pelo `@Valid` do Spring nos parâmetros do controller. Barra payload malformado antes de chegar ao caso de uso.
2. **Agregado de domínio** (`domain/Partner`) — anotações Bean Validation no record, **invocadas explicitamente** pelo caso de uso via `jakarta.validation.Validator` injetado (estilo `ensureValid`). O caso de uso é o ponto de enforcement.
3. **Value objects e geometria** (`PartnerId`, `Document`, `geo/*`) — validação **manual no construtor compacto**; sempre dispara na construção. Lança `InvalidDomainValueException` ou `InvalidGeometryException`.

Nenhuma camada captura a exceção para traduzir em HTTP — isso é responsabilidade única do `GlobalExceptionHandler` (ver [ADR-0005](0005-problem-details-rfc7807.md)).

## Alternativas consideradas

- **Validar só no DTO web.** Rejeitada: o domínio ficaria sem proteção própria; reutilizar a regra fora do controller (ex.: no seed) não validaria nada.
- **Validar só no domínio.** Rejeitada: erros de forma do request (campo ausente/tipo errado) renderiam mensagens piores e mais tarde no fluxo.
- **Confiar no construtor do record para Bean Validation.** Inviável: o record não dispara as anotações automaticamente — daí o `Validator` explícito no caso de uso.

## Consequências

**Positivas:**
- Cada camada falha cedo no que é sua responsabilidade; mensagens melhores por contexto.
- Value objects são sempre válidos por construção — impossível ter um `Point` fora de faixa.
- Validações de domínio valem para qualquer entrada (web, seed, etc.).

**Negativas / custos:**
- Alguma duplicação aparente de regras entre DTO e domínio (intencional — propósitos diferentes).
- É preciso lembrar de invocar o `Validator` no caso de uso; o record não o faz por você.
