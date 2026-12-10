# Registro de execução

- Perfil: `aluguel-completa`
- Consulta e tentativas: [001](tentativas/001/metadados.json)
- Estado final da geração: `truncada`
- Ocorrências e decisões do grupo: Resposta da tentativa 001 truncada pelo limite de 4096 tokens de conclusão (motivo_termino: length). Aplicada remoção mínima do bloco @Nested incompleto no corte e exclusão dos 2 testes com erro de oráculo. tsDetect falhou na validação de abrangência por classe devido ao uso de @Nested na suíte.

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
| Classe principal (`SuiteCompleta`) | Gerada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteCompleta` | Adequação ao nome do arquivo e perfil Maven `aluguel-completa` |
| `TarifaQuilometragem#tarifaAte100km` (bloco `@Nested`) | Método cortado na linha 337 por truncamento (4096 tokens) | Bloco `@Nested` incompleto removido e chaves fechadas | Ajuste mínimo de compilação por truncamento da resposta |
| `SuiteCompleta#quilometragemExcedenteGrande` | Esperava `1140.00` para 3 diárias intermediário + 400 km excedentes | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (total correto `1113.00`) |
| `SuiteCompleta#atrasoQuatroHoras` | Esperava `560.00` para 2 diárias SUV com 4h de atraso | Excluído | Erro de oráculo: esqueceu de somar a diária adicional de atraso (total correto `840.00`) |
