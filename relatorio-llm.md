# Relatório da atividade com LLMs

## Identificação e ambiente

- Integrantes: Rafael Magno Freitas Nunes, Mateus Freitas de Oliveira
- artifactId: RafaelNunes-MateusOliveira
- Java: OpenJDK 17.0.20.1 (`openjdk@17` arm64)
- Maven: Apache Maven 3.9.16 (`./mvnw`) / 3.10.0
- Sistema operacional: macOS 26.3.1 (aarch64) nas execuções e medições locais; consultas à API realizadas em Windows 11 (`Windows-11-10.0.26300-SP0`)

## Reprodução das consultas por API

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`
- Python: 3.12.10 (consultas à API em [eventos.jsonl](evidencias/eventos.jsonl)) e 3.14.8 (execução local do `tsDetect`)
- Plano congelado: [manifesto](plano-llm/manifesto.json)
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl)
- Comando utilizado: `python3 scripts/gerar_testes_llm.py gerar` (com retomada individual via `--perfil <perfil>` após erros de cota)
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados:
  1. **Truncamentos pelo teto de `4096` `completion_tokens` (`motivo_termino: "length"`):** ocorreram em `aluguel-completa` (tentativa 001), `aluguel-sem-codigo` (tentativa 001) e `aluguel-sem-especificacao` (tentativa 004). Conforme o protocolo, as respostas HTTP 200 foram preservadas e apenas o último bloco/método cortado foi removido na transcrição para permitir compilação.
  2. **Limites de taxa da Groq (HTTP 413/429):** `aluguel-sem-especificacao` recebeu HTTP 413 nas tentativas 001 e 002 (01/12/2026) e HTTP 429 na tentativa 003 (07/12/2026, espera de 11s) antes de concluir na tentativa 004. As 4 condições de `poquer` e as 4 de `academico` receberam HTTP 429 na tentativa 001 (esperas entre 4s e 35s conforme `Retry-After`) e concluíram com HTTP 200 (`stop`) na tentativa 002.
  3. **Incompatibilidade do `tsDetect` com `@Nested`:** em todas as 12 suítes geradas pela LLM há uso de classes `@Nested`, o que levou o script `scripts/quality.py` a abortar antes de gravar `summary.json` (embora Surefire, JaCoCo, PIT e `test-smells.csv` tenham sido gerados antes da validação). Seguindo o protocolo, manteve-se a estrutura `@Nested` original e registrou-se `ND` para `summary.json` com a respectiva justificativa.

## Análises anteriores às consultas

Preencham os arquivos abaixo antes da geração. Registrem as classes de equivalência, os valores-limite, as tabelas de decisão e as obrigações de cobertura aplicáveis. Justifiquem critérios dispensados quando necessário. Os casos concretos e seus oráculos serão projetados pela LLM e discutidos após a geração.

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `./mvnw -Paluguel-completa,medir,tsdetect verify > evidencias/aluguel-completa/execucao.log 2>&1` | Surefire (28/28), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `./mvnw -Paluguel-sem-codigo,medir,tsdetect verify > evidencias/aluguel-sem-codigo/execucao.log 2>&1` | Surefire (30/30), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `./mvnw -Paluguel-sem-especificacao,medir,tsdetect verify > evidencias/aluguel-sem-especificacao/execucao.log 2>&1` | Surefire (23/23), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `./mvnw -Paluguel-sem-analise,medir,tsdetect verify > evidencias/aluguel-sem-analise/execucao.log 2>&1` | Surefire (22/22), JaCoCo e PIT concluídos; `tsDetect` não reconheceu métodos na classe principal por uso exclusivo de `@Nested` (exit code 1). | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | `./mvnw -Ppoquer-completa,medir,tsdetect verify > evidencias/poquer-completa/execucao.log 2>&1` | Surefire (22/22), JaCoCo e PIT concluídos; `tsDetect` não reconheceu métodos na classe principal por uso exclusivo de `@Nested` (exit code 1). | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | `./mvnw -Ppoquer-sem-codigo,medir,tsdetect verify > evidencias/poquer-sem-codigo/execucao.log 2>&1` | Surefire (24/24), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | `./mvnw -Ppoquer-sem-especificacao,medir,tsdetect verify > evidencias/poquer-sem-especificacao/execucao.log 2>&1` | Surefire (20/20), JaCoCo e PIT concluídos; `tsDetect` não reconheceu métodos na classe principal por uso exclusivo de `@Nested` (exit code 1). | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | `./mvnw -Ppoquer-sem-analise,medir,tsdetect verify > evidencias/poquer-sem-analise/execucao.log 2>&1` | Surefire (14/14), JaCoCo e PIT concluídos; `tsDetect` não reconheceu métodos na classe principal por uso exclusivo de `@Nested` (exit code 1). | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | `./mvnw -Pacademico-completa,medir,tsdetect verify > evidencias/academico-completa/execucao.log 2>&1` | Surefire (25/25), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | `./mvnw -Pacademico-sem-codigo,medir,tsdetect verify > evidencias/academico-sem-codigo/execucao.log 2>&1` | Surefire (26/26), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | `./mvnw -Pacademico-sem-especificacao,medir,tsdetect verify > evidencias/academico-sem-especificacao/execucao.log 2>&1` | Surefire (20/20), JaCoCo e PIT concluídos; `tsDetect` falhou na validação de abrangência por `@Nested` (exit code 1). | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | `./mvnw -Pacademico-sem-analise,medir,tsdetect verify > evidencias/academico-sem-analise/execucao.log 2>&1` | Surefire (24/24), JaCoCo e PIT concluídos; `tsDetect` não reconheceu métodos na classe principal por uso exclusivo de `@Nested` (exit code 1). | [registro](evidencias/academico-sem-analise/registro.md) |

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 28 | 0 | 0 | 0 | 3 | 52/54 | 46/48 | 34/40 | 6 | 0 | 0 | 0 |
| aluguel-sem-codigo | 30 | 0 | 0 | 0 | 2 | 54/54 | 48/48 | 36/40 | 4 | 0 | 0 | 0 |
| aluguel-sem-especificacao | 23 | 0 | 0 | 0 | 7 | 49/54 | 40/48 | 31/40 | 7 | 2 | 0 | 0 |
| aluguel-sem-analise | 22 | 0 | 0 | 0 | 3 | 53/54 | 42/48 | 32/40 | 5 | 3 | 0 | 0 |
| poquer-completa | 22 | 0 | 0 | 0 | 3 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | 0 |
| poquer-sem-codigo | 24 | 0 | 0 | 0 | 1 | 45/45 | 45/46 | 35/36 | 1 | 0 | 0 | 0 |
| poquer-sem-especificacao | 20 | 0 | 0 | 0 | 2 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | 0 |
| poquer-sem-analise | 14 | 0 | 0 | 0 | 1 | 45/45 | 45/46 | 35/36 | 1 | 0 | 0 | 0 |
| academico-completa | 25 | 0 | 0 | 0 | 0 | 22/23 | 21/22 | 25/27 | 2 | 0 | 0 | 0 |
| academico-sem-codigo | 26 | 0 | 0 | 0 | 1 | 22/23 | 21/22 | 25/27 | 2 | 0 | 0 | 0 |
| academico-sem-especificacao | 20 | 0 | 0 | 0 | 1 | 22/23 | 21/22 | 25/27 | 2 | 0 | 0 | 0 |
| academico-sem-analise | 24 | 0 | 0 | 0 | 1 | 22/23 | 22/22 | 18/27 | 9 | 0 | 0 | 0 |

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=22`, `Surefire=28`), abortando em [execucao.log](evidencias/aluguel-completa/execucao.log). |
| aluguel-sem-codigo | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=24`, `Surefire=30`), abortando em [execucao.log](evidencias/aluguel-sem-codigo/execucao.log). |
| aluguel-sem-especificacao | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=6`, `Surefire=23`), abortando em [execucao.log](evidencias/aluguel-sem-especificacao/execucao.log). |
| aluguel-sem-analise | ND | ND | ND | `summary.json` indisponível: todos os 22 testes estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`), abortando em [execucao.log](evidencias/aluguel-sem-analise/execucao.log). |
| poquer-completa | ND | ND | ND | `summary.json` indisponível: todos os 22 testes estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`), abortando em [execucao.log](evidencias/poquer-completa/execucao.log). |
| poquer-sem-codigo | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=14`, `Surefire=24`), abortando em [execucao.log](evidencias/poquer-sem-codigo/execucao.log). |
| poquer-sem-especificacao | ND | ND | ND | `summary.json` indisponível: todos os 20 testes estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`), abortando em [execucao.log](evidencias/poquer-sem-especificacao/execucao.log). |
| poquer-sem-analise | ND | ND | ND | `summary.json` indisponível: todos os 14 testes estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`), abortando em [execucao.log](evidencias/poquer-sem-analise/execucao.log). |
| academico-completa | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=8`, `Surefire=25`), abortando em [execucao.log](evidencias/academico-completa/execucao.log). |
| academico-sem-codigo | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=6`, `Surefire=26`), abortando em [execucao.log](evidencias/academico-sem-codigo/execucao.log). |
| academico-sem-especificacao | ND | ND | ND | `summary.json` indisponível: `tsDetect` não reconhece testes dentro de classes `@Nested` (`tsDetect=16`, `Surefire=20`), abortando em [execucao.log](evidencias/academico-sem-especificacao/execucao.log). |
| academico-sem-analise | ND | ND | ND | `summary.json` indisponível: todos os testes estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`), abortando em [execucao.log](evidencias/academico-sem-analise/execucao.log). |

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | -3,70 | -4,17 | -5,00 | Não se aplica |
| aluguel | Completa − Sem especificação | +5,56 | +12,50 | +7,50 | Não se aplica |
| aluguel | Completa − Sem análise | -1,85 | +8,33 | +5,00 | Não se aplica |
| poquer | Completa − Sem código | 0,00 | +2,17 | +2,78 | Não se aplica |
| poquer | Completa − Sem especificação | 0,00 | 0,00 | 0,00 | Não se aplica |
| poquer | Completa − Sem análise | 0,00 | +2,17 | +2,78 | Não se aplica |
| academico | Completa − Sem código | 0,00 | 0,00 | 0,00 | Não se aplica |
| academico | Completa − Sem especificação | 0,00 | 0,00 | 0,00 | Não se aplica |
| academico | Completa − Sem análise | 0,00 | -4,55 | +25,93 | Não se aplica |

## Resumo por funcionalidade

As tabelas abaixo reorganizam os dados de [Métricas por perfil](#métricas-por-perfil) por funcionalidade, com a mutação em percentual. Em todas as 12 suítes os testes executados passaram (0 falhas e 0 erros no Surefire); as exclusões são os testes removidos antes da execução por erro de oráculo da LLM ou por truncamento.

### aluguel

| Suíte | Testes | Exclusões | Linhas | Ramos | Mutantes mortos |
|---|---|---|---|---|---|
| completa | 28 | 3 | 52/54 | 46/48 | 34/40 (85,0%) |
| sem-codigo | 30 | 2 | **54/54** | **48/48** | **36/40 (90,0%)** |
| sem-especificacao | 23 | 7 | 49/54 | 40/48 | 31/40 (77,5%) |
| sem-analise | 22 | 3 | 53/54 | 42/48 | 32/40 (80,0%) |

`sem-codigo` obteve o melhor resultado porque a resposta de `completa` foi truncada no limite de `4096` tokens. `sem-especificacao` foi a pior condição, com o maior número de exclusões por erro nas faixas de desconto e de quilometragem.

### poquer

| Suíte | Testes | Exclusões | Linhas | Ramos | Mutantes mortos |
|---|---|---|---|---|---|
| completa | 22 | 3 | 45/45 | **46/46** | **36/36 (100,0%)** |
| sem-codigo | 24 | 1 | 45/45 | 45/46 | 35/36 (97,2%) |
| sem-especificacao | 20 | 2 | 45/45 | **46/46** | **36/36 (100,0%)** |
| sem-analise | 14 | 1 | 45/45 | 45/46 | 35/36 (97,2%) |

Todas as condições ficaram próximas do máximo; a diferença entre elas é de no máximo 1 ramo e 1 mutante.

### academico

| Suíte | Testes | Exclusões | Linhas | Ramos | Mutantes mortos |
|---|---|---|---|---|---|
| completa | 25 | **0** | 22/23 | 21/22 | **25/27 (92,6%)** |
| sem-codigo | 26 | 1 | 22/23 | 21/22 | **25/27 (92,6%)** |
| sem-especificacao | 20 | 1 | 22/23 | 21/22 | **25/27 (92,6%)** |
| sem-analise | 24 | 1 | 22/23 | **22/22** | 18/27 (66,7%) |

`completa` foi a única das 12 suítes sem nenhuma exclusão. Sem a análise do grupo, a mutação caiu `25,93 pp`, com 9 mutantes sobreviventes por falta de valores nas fronteiras.

## Discussão

- aluguel:
  - **Comparação das quatro condições:** `aluguel-sem-codigo` obteve o melhor conjunto de métricas (`54/54` linhas, `48/48` ramos, `36/40` mutantes mortos), superando `aluguel-completa` (`52/54` linhas, `46/48` ramos, `34/40` mutantes; `Completa − Sem código = -3,70 pp` em linhas, `-4,17 pp` em ramos e `-5,00 pp` em mutação). Isso ocorreu porque a resposta de `aluguel-completa` foi **truncada** em `4096` tokens exatamente ao iniciar `@Nested class TarifaQuilometragem` (`tarifaAte100km`), e a exclusão subsequente de `atrasoQuatroHoras` (por erro de oráculo da LLM) removeu justamente o caso de 4 horas de atraso, deixando descoberto o ramo/mutante da linha 141 de `CalculadoraCustoLocacao.java` (`horasAtraso <= 1` / `else if (horasAtraso <= 3)`).
  - **Contribuição da análise do grupo (`Completa − Sem análise`):** mesmo truncada, `aluguel-completa` superou `aluguel-sem-analise` em ramos (`+8,33 pp`, `46/48` vs. `42/48`) e mutação (`+5,00 pp`, `34/40` vs. `32/40`). Sem a análise de decisão e curto-circuito do grupo, `aluguel-sem-analise` não cobriu ramos importantes da regra de fidelidade (linha 83 de `CalculadoraCustoLocacao.java`, gerando `3` mutantes `NO_COVERAGE` e `1` `SURVIVED` na linha 83). Já `aluguel-sem-especificacao` teve o pior desempenho (`49/54` linhas, `40/48` ramos, `31/40` mutantes, com `6` testes excluídos por erro de oráculo), evidenciando que apenas o código sem a especificação induziu a LLM a errar faixas de desconto de duração (3–6 vs. 7–14 diárias) e tarifas de quilometragem.
  - **Erros recorrentes e mutantes sobreviventes:** nas 4 suítes, a LLM errou contas compostas envolvendo o desconto de duração de 5% (3–6 diárias) e 10% (7–14 diárias), como em `SuiteCompleta#quilometragemExcedenteGrande`, `SuiteSemCodigo#seguroBasico` e `SuiteSemAnalise#semCustoQuandoDentroDaFranquia`. Além disso, em todas as 4 condições sobreviveram os `ConditionalsBoundaryMutator` das linhas 68 (`numeroDiarias <= 14`), 103 (`quilometrosExcedentes <= 0`), 110 (`quilometrosExcedentes <= 100`) e 114 (`quilometrosExcedentes <= 300`), indicando ausência de valores-limite exatos (`14` vs. `15` diárias; `100` vs. `101` km excedentes; `300` vs. `301` km excedentes).
  - **Test smells e melhorias:** a análise via `summary.json` ficou `ND` porque o `tsDetect` não contabiliza métodos em classes `@Nested`. Como melhoria no projeto de testes, recomendaríamos: (1) usar uma estrutura plana ou adaptar a extração para evitar `@Nested` quando o detector for exigido, (2) adicionar testes explícitos nos limites exatos (`14`, `15` diárias; `100`, `101`, `300`, `301` km excedentes) e (3) aumentar o limite de tokens ou modularizar a geração para evitar truncamentos em funcionalidades com muitas regras combinadas.

- poquer:
  - **Comparação das quatro condições:** todas as quatro suítes atingiram `100%` de cobertura de linhas (`45/45`) e `97,83%` a `100%` de cobertura de ramos (`46/46` em `completa` e `sem-especificacao`; `45/46` em `sem-codigo` e `sem-analise`). `poquer-completa` e `poquer-sem-especificacao` mataram **100% dos mutantes (`36/36`)**, enquanto `poquer-sem-codigo` e `poquer-sem-analise` deixaram apenas `1` mutante sobrevivente (`35/36`, `Completa − Sem análise = +2,78 pp`).
  - **Contribuição da análise do grupo e mutante sobrevivente:** o único mutante sobrevivente em `poquer-sem-codigo` e `poquer-sem-analise` ocorreu na linha 15 do construtor de `Mao.java` (`RemoveConditionalMutator_EQUAL_ELSE`), ligado à validação de elementos nulos ou tamanho/consistência na construção da mão. Em `poquer-completa`, a análise caixa-preta e caixa-branca direcionou a criação de casos cobrindo todas as combinações de validação e fronteiras de sequência (ás baixo `A-2-3-4-5`, ás alto `10-J-Q-K-A`, ás no meio inválido).
  - **Erros recorrentes da LLM:** (1) uso de constantes em inglês ou abreviadas (`QUEEN`, `KING`, `J`, `Q`, `K`, `JOVEM`) em vez dos nomes reais do enum `ValorCarta` (`VALETE`, `DAMA`, `REI`) em `completa`, `sem-codigo` e `sem-especificacao`; (2) uso de `List.of(..., null, ...)` para testar `NullPointerException` no construtor de `Mao` (em `SuiteCompleta$Construtor#elementoValorNuloLancaNullPointerException`, `SuiteSemEspecificacao$Construtor#listaValoresComElementoNuloLancaNullPointerException` e `SuiteSemAnalise$Validacao#elementoNulo`), fazendo a própria JVM lançar NPE antes de invocar `new Mao(...)` — o correto seria `Arrays.asList(..., null, ...)`; e (3) erro de classificação em `SuiteCompleta#construtorAceitaListaImutavel` e `SuiteSemCodigo#curtoCircuitoCincoMesmoNaipeFalso`, onde a LLM esperou `CARTA_ALTA` para `AS, DOIS, TRES, QUATRO, CINCO` (que é `SEQUENCIA`).
  - **Test smells e melhorias:** a contagem oficial ficou `ND` pelo uso de `@Nested` (em `completa`, `sem-especificacao` e `sem-analise`, 100% dos métodos estavam em `@Nested`). Como melhoria, revisaríamos os testes de elementos nulos trocando `List.of` por `Arrays.asList` (para efetivamente exercitar a validação dentro de `Mao`) e padronizaríamos os prompts com o nome exato das constantes de `ValorCarta`.

- academico:
  - **Comparação das quatro condições:** `academico-completa` foi a única das 12 suítes a passar **100% dos testes sem nenhuma exclusão (`25/25`)**. Em cobertura de linhas e ramos, `completa`, `sem-codigo` e `sem-especificacao` empataram (`22/23` linhas, `21/22` ramos, `25/27` mutantes mortos, deltas de `0,00 pp`). Já `academico-sem-analise`, apesar de ter coberto `22/22` ramos (`Δ ramos = -4,55 pp`), teve queda expressiva na eficácia de mutação: matou apenas `18/27` mutantes, deixando **9 mutantes sobreviventes** (`Completa − Sem análise = +25,93 pp` em mutação).
  - **Contribuição da análise do grupo (`Completa − Sem análise = +25,93 pp`):** este foi o resultado mais expressivo de todo o estudo de ablação. Sem os valores-limite e condições detalhadas em [analises/academico.md](analises/academico.md), `academico-sem-analise` usou valores distantes das fronteiras (por exemplo, `2.0`, `3.5`, `5.5`, `7.2` no `@CsvSource` de `BusinessRules#tabelaDecisao`), cobrindo os ramos mas falhando em matar os `ConditionalsBoundaryMutator` nas linhas `24` (`frequencia < 0 || frequencia > 100`), `35` e `37` (`frequencia < 75`), `40` (`media >= 7`), `44` (`media >= 5 && menorNota >= 3`) e `52` (`nota < 0 || nota > 10`) de `ConsolidacaoParcial.java`. Em contrapartida, nas condições com a análise do grupo (`completa`, `sem-codigo` e `sem-especificacao`), apenas `2` mutantes de fronteira sobreviveram (linhas `35` e `44` de `ConsolidacaoParcial.java`).
  - **Erros recorrentes da LLM e oráculos:** em `SuiteSemCodigo$Arredondamento#mediaArredondaDownParaRec` (`6.94f, 6.94f, 6.94f`), `SuiteSemEspecificacao#mediaEntre5e7ComNotaBaixa` (`2.9f, 9.0f, 9.0f` cuja média `6.966...` arredonda para `7.0` → `APR`) e `SuiteSemAnalise$BusinessRules#tabelaDecisao` (caso `[6]` `"5.5,80,REC"` com todas as notas iguais a `5.5`), a LLM confundiu a condição de `REC` vs. `APRN` ou errou o arredondamento `HALF_UP` da média. Além disso, em `academico-sem-analise`, a LLM gerou identificadores inválidos com `>=` no nome de dois métodos (`aprnQuandoMediaEntre5E7EMenorNota>=3` e `recQuandoMediaEntre3E5EMedia>=3`).
  - **Test smells e melhorias:** assim como nos outros módulos, o `tsDetect` retornou `ND` por conta de `@Nested`. Como melhoria, incluiríamos casos específicos nos valores-limite exatos que ainda sobreviveram na linha `35` (`media < 3` com `frequencia == 74` e `75`) e na linha `44` (`media == 5.0` e `menorNota == 3.0`), além de manter o uso de valores próximos às fronteiras em todas as regras de arredondamento.
