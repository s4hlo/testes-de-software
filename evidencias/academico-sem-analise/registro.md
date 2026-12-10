# Registro de execução

- Perfil: `academico-sem-analise`
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json)
- Estado final da geração: `ok`
- Ocorrências e decisões do grupo: Tentativa 001 falhou com HTTP 429 (retry-after: 5s); tentativa 002 concluída com HTTP 200 (stop). Aplicados ajustes de compilação (nomes de 2 métodos com >=) e exclusão da linha falha do @CsvSource. tsDetect não reconheceu métodos na classe principal porque todos os testes estão em classes @Nested.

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

`tsdetect/summary.json` indisponível: o script `scripts/quality.py` abortou antes de gerar o JSON porque todos os testes da suíte estão em classes `@Nested` (`Arquivo sem testes reconhecidos pelo tsDetect`). O arquivo `tsdetect/test-smells.csv` foi gerado antes da validação.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Classe principal (`SuiteSemAnalise`) | Gerada como `ConsolidacaoParcialTest` | Renomeada para `SuiteSemAnalise` | Adequação ao nome do arquivo e perfil Maven `academico-sem-analise` |
| `BusinessRules#aprnQuandoMediaEntre5E7EMenorNota>=3` e `recQuandoMediaEntre3E5EMedia>=3` | Operador `>=` no nome dos métodos | Substituído `>=` por `MaiorOuIgual` | Ajuste mínimo de compilação (identificador Java inválido) |
| `BusinessRules#tabelaDecisao` (linha `"5.5,80,REC"`) | Passava notas iguais `(5.5, 5.5, 5.5)` esperando `REC` | Linha `"5.5,80,REC"` removida do `@CsvSource` | Erro de oráculo: com todas as notas >= 3,0 e média 5,5, o resultado correto é `APRN` |
