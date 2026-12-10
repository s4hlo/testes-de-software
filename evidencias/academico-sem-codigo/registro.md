# Registro de execução

- Perfil: `academico-sem-codigo`
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json)
- Estado final da geração: `ok`
- Ocorrências e decisões do grupo: Tentativa 001 falhou com HTTP 429 (retry-after: 24s); tentativa 002 concluída com HTTP 200 (stop). Aplicado ajuste de compilação (package) e exclusão de 1 teste com erro de oráculo. tsDetect falhou na validação de abrangência por classe devido ao uso de @Nested na suíte.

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
| Declaração `package` | Gerada como `package br.com.academico.test;` | Alterado para `package br.com.academico;` | Adequação ao pacote do projeto |
| Classe principal (`SuiteSemCodigo`) | Gerada como `ConsolidacaoParcialTest` | Renomeada para `SuiteSemCodigo` | Adequação ao nome do arquivo e perfil Maven `academico-sem-codigo` |
| `Arredondamento#mediaArredondaDownParaRec` | Esperava `REC` para notas `6.94f, 6.94f, 6.94f` e frequência `80` | Excluído | Erro de oráculo: média `6.9` com todas as notas >= 3,0 resulta em `APRN` pela especificação |
