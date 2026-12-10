# Registro de execução

- Perfil: `aluguel-sem-especificacao`
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json), [003](tentativas/003/metadados.json), [004](tentativas/004/metadados.json)
- Estado final da geração: `truncada`
- Ocorrências e decisões do grupo: Tentativas 001 e 002 falharam com HTTP 413 (limite de tokens por minuto na Groq); tentativa 003 falhou com HTTP 429 (retry-after: 11s); tentativa 004 retornou HTTP 200 truncada pelo limite de 4096 tokens (motivo_termino: length). Aplicada remoção mínima do método cortado no final e exclusão dos 6 testes com erro de oráculo. tsDetect falhou na validação de abrangência por classe devido ao uso de @Nested na suíte.

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/NNN/` |
| Saída da execução Maven | `execucao.log` |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` |

`tsdetect/summary.json` indisponível: o script `scripts/quality.py` abortou antes de gerar o JSON por divergência de abrangência entre `tsDetect` (apenas classe principal) e Surefire (inclui classes `@Nested`). O arquivo `tsdetect/test-smells.csv` foi gerado antes da validação.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Classe principal (`SuiteSemEspecificacao`) | Gerada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemEspecificacao` | Adequação ao nome do arquivo e perfil Maven `aluguel-sem-especificacao` |
| `SuiteSemEspecificacao#testCalculoCompleto` | Método cortado na linha 258 por truncamento (4096 tokens) | Método incompleto removido e classe fechada | Ajuste mínimo de compilação por truncamento da resposta |
| `FidelidadeTests#testFidelidadePrataApto` | Esperava `758.10` para 7 diárias econômico Prata | Excluído | Erro de oráculo: aplicou 5% em vez de 10% de desconto de duração para 7–14 diárias (correto `718.20`) |
| `FidelidadeTests#testFidelidadePrataComAtrasoAnterior` | Esperava `798.00` para 7 diárias econômico Prata com atraso | Excluído | Erro de oráculo: aplicou 5% em vez de 10% de desconto de duração para 7–14 diárias (correto `756.00`) |
| `FidelidadeTests#testFidelidadeOuroSemDescontoPorDuracao` | Esperava `480.00` para 4 diárias econômico Ouro | Excluído | Erro de oráculo: assumiu 0% em vez de 5% de desconto de duração para 3–6 diárias (correto `456.00`) |
| `QuilometragemTests#testQuilometragemExcedenteGrande` | Esperava `690.00` para 2 diárias econômico e 500 km | Excluído | Erro de oráculo: aplicou tarifa única de 1,50/km em vez das faixas da especificação (correto `540.00`) |
| `SeguroTests#testSeguroBasico` (e `@Nested SeguroTests`) | Esperava `435.00` para 3 diárias econômico com seguro básico | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (correto `417.00`) |
| `SeguroTests#testSeguroCompleto` | Esperava `495.00` para 3 diárias econômico com seguro completo | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (correto `477.00`) |
