# Registro de execução

- Perfil: `aluguel-sem-codigo`
- Consulta e tentativas: [001](tentativas/001/metadados.json)
- Estado final da geração: `truncada`
- Ocorrências e decisões do grupo: Resposta da tentativa 001 truncada pelo limite de 4096 tokens de conclusão (motivo_termino: length). Aplicada remoção mínima do método cortado no final e exclusão do teste com erro de oráculo. tsDetect falhou na validação de abrangência por classe devido ao uso de @Nested na suíte.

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
| Classe principal (`SuiteSemCodigo`) | Gerada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemCodigo` | Adequação ao nome do arquivo e perfil Maven `aluguel-sem-codigo` |
| `DecisoesInternas#descontoDuracao15` | Método cortado na linha 338 por truncamento (4096 tokens) | Método incompleto removido e chaves fechadas | Ajuste mínimo de compilação por truncamento da resposta |
| `DecisoesInternas#seguroBasico` | Esperava `615.00` para 3 diárias intermediário com seguro básico | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (total correto `588.00`) |
