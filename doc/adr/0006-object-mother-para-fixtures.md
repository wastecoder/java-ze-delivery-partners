# ADR-0006: Object Mother para fixtures de teste

## Status

Aceito.

## Contexto

Os testes precisam construir objetos de domínio, commands, documents e payloads repetidamente. Construção inline ad-hoc espalha literais mágicos pelos testes, duplica o conhecimento de "como é um parceiro válido" e torna frágil qualquer mudança no agregado (uma alteração no construtor quebra dezenas de testes). Também há cenários geoespaciais não-triviais (área cobrindo a origem, endereço próximo vs. distante) que merecem um nome.

## Decisão

Usar o padrão **Object Mother** (Martin Fowler, estilo clássico) para **todas** as fixtures, em `src/test/java/com/wastecoder/partners/testsupport/mother/`:

- Cada Mother é uma classe `final` com **construtor privado** e apenas **métodos estáticos**, nomeados pelo cenário: `aValidPartner()`, `aPartnerCoveringOriginWithNearbyAddress()`, `aCommandWithBlankTradingName()`.
- **Sem** builders `with*` nem API fluente. Cenário novo → método novo.
- Valores canônicos como `public static final` (ex.: `PartnerMother.DEFAULT_TRADING_NAME`), para os testes assertarem contra a constante em vez de duplicar literais.
- Mothers compõem entre si (`PartnerMother` usa `PartnerIdMother`, `DocumentMother`, `MultiPolygonMother`, `PointMother`).

## Alternativas consideradas

- **Construção inline em cada teste.** Rejeitada: duplica literais, frágil a mudanças no construtor, esconde a intenção do cenário.
- **Test Data Builder fluente (`with*`).** Rejeitada para este projeto: o estilo clássico de Mother (métodos nomeados por cenário) deixa a intenção explícita e evita combinações arbitrárias; alinhado ao `picpay-simplificado`.

## Consequências

**Positivas:**
- Intenção do cenário fica no nome do método; testes mais legíveis.
- Mudanças no agregado concentram-se nas Mothers, não espalhadas pelos testes.
- Asserções contra constantes evitam literais duplicados.

**Negativas / custos:**
- Mais um método na Mother a cada cenário novo (em vez de improvisar no teste).
- É preciso disciplina para não cair na construção inline.
