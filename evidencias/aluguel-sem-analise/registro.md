# Registro de execução

- Perfil: `aluguel-sem-analise`
- Consulta e tentativas: [001](tentativas/001/metadados.json)
- Estado final da geração: `ok`
- Ocorrências e decisões do grupo: Consulta concluída com HTTP 200 (stop) na tentativa 001. Aplicada exclusão dos 3 testes com erro de oráculo. tsDetect não reconheceu métodos na classe principal porque todos os testes estão em classes @Nested.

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
| Classe principal (`SuiteSemAnalise`) | Gerada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemAnalise` | Adequação ao nome do arquivo e perfil Maven `aluguel-sem-analise` |
| `DiariasDescontos#descontoFidelidadePrataApos7DiariasSemAtrasoAnterior` | Esperava `758.10` para 7 diárias econômico Prata | Excluído | Erro de oráculo: aplicou 5% em vez de 10% de desconto de duração para 7–14 diárias (correto `718.20`) |
| `Quilometragem#semCustoQuandoDentroDaFranquia` | Esperava `360.00` para 3 diárias econômico dentro da franquia | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (correto `342.00`) |
| `Seguro#seguroCompletoAdiciona45PorDiaria` | Esperava `975.00` para 3 diárias SUV com seguro completo | Excluído | Erro de oráculo: esqueceu desconto de duração de 5% para 3–6 diárias (correto `933.00`) |
