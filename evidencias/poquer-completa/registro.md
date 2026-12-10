# Registro de execução

- Perfil: `poquer-completa`
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json)
- Estado final da geração: `ok`
- Ocorrências e decisões do grupo: Tentativa 001 falhou com HTTP 429 (retry-after: 5s); tentativa 002 concluída com HTTP 200 (stop). Aplicada exclusão de 2 testes com NPE em List.of(..., null, ...) e 1 teste com erro de oráculo. tsDetect não reconheceu métodos na classe principal porque todos os testes estão em classes @Nested.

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
| Classe principal (`SuiteCompleta`) | Gerada como `MaoTest` | Renomeada para `SuiteCompleta` | Adequação ao nome do arquivo e perfil Maven `poquer-completa` |
| `Classificacao#sequenciaComAsNoMeioNaoEhSequencia` | Usava `ValorCarta.QUEEN` e `ValorCarta.KING` | Substituído por `DAMA` e `REI` | Ajuste de compilação para constantes válidas de `ValorCarta` |
| `Construtor#elementoValorNuloLancaNullPointerException` | Usava `List.of(..., null, ...)` | Excluído | `List.of` lança `NullPointerException` antes de chamar `new Mao(...)` |
| `Construtor#elementoNaipeNuloLancaNullPointerException` | Usava `List.of(..., null, ...)` | Excluído | `List.of` lança `NullPointerException` antes de chamar `new Mao(...)` |
| `Construtor#construtorAceitaListaImutavel` | Esperava `CARTA_ALTA` para `AS, DOIS, TRES, QUATRO, CINCO` | Excluído | Erro de oráculo: a mão forma `SEQUENCIA` baixa (`A-2-3-4-5`) |
