# Registro de execução

- Perfil: `poquer-sem-especificacao`
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json)
- Estado final da geração: `ok`
- Ocorrências e decisões do grupo: Tentativa 001 falhou com HTTP 429 (retry-after: 35s); tentativa 002 concluída com HTTP 200 (stop). Aplicados ajustes de compilação (package, linha morta JOVEM e enum ValorCarta) e exclusão de 2 testes com NPE em List.of(..., null, ...). tsDetect não reconheceu métodos na classe principal porque todos os testes estão em classes @Nested.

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
| Declaração `package` | Gerada como `package br.com.poquer.test;` | Alterado para `package br.com.poquer;` | Adequação ao pacote do projeto |
| Classe principal (`SuiteSemEspecificacao`) | Gerada como `MaoTest` | Renomeada para `SuiteSemEspecificacao` | Adequação ao nome do arquivo e perfil Maven `poquer-sem-especificacao` |
| `Classificacao#cartaAlta` e `Classificacao#naoSequenciaComAsNoMeio` | Linha morta com `ValorCarta.JOVEM` e uso de `QUEEN`/`KING` | Removida linha morta e substituído por `DAMA`/`REI` | Ajuste de compilação para constantes válidas de `ValorCarta` |
| `Construtor#listaValoresComElementoNuloLancaNullPointerException` | Usava `List.of(..., null, ...)` | Excluído | `List.of` lança `NullPointerException` antes de chamar `new Mao(...)` |
| `Construtor#listaNaipesComElementoNuloLancaNullPointerException` | Usava `List.of(..., null, ...)` | Excluído | `List.of` lança `NullPointerException` antes de chamar `new Mao(...)` |
