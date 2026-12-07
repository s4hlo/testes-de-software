Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Classificação de mão de pôquer

## API pública

Classe `Mao` no pacote `br.com.poquer`.

```java
public Mao(java.util.List<ValorCarta> valores, java.util.List<Naipe> naipes)
public ClassificacaoMao classificar() // método de Mao
```

O enum `ValorCarta` contém `AS`, `DOIS`, `TRES`, `QUATRO`, `CINCO`, `SEIS`, `SETE`, `OITO`, `NOVE`, `DEZ`, `VALETE`, `DAMA` e `REI`. O enum `Naipe` contém `COPAS`, `OUROS`, `PAUS` e `ESPADAS`.

## Código

`src/main/java/br/com/poquer/ClassificacaoMao.java`

```java
package br.com.poquer;

public enum ClassificacaoMao {
    SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, QUADRA, TRINCA_E_PAR, CINCO_DO_MESMO_NAIPE,
    SEQUENCIA, TRINCA, DOIS_PARES, UM_PAR, CARTA_ALTA
}
```

`src/main/java/br/com/poquer/Mao.java`

```java
package br.com.poquer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Mao {
    private final List<ValorCarta> valores;
    private final List<Naipe> naipes;

    public Mao(List<ValorCarta> valores, List<Naipe> naipes) {
        this.valores = List.copyOf(valores);
        this.naipes = List.copyOf(naipes);
        if (this.valores.size() != 5 || this.naipes.size() != 5) {
            throw new IllegalArgumentException("Uma mão deve conter cinco valores e cinco naipes");
        }

        Set<Map.Entry<ValorCarta, Naipe>> cartasDistintas = new HashSet<>();
        for (int indice = 0; indice < this.valores.size(); indice++) {
            if (!cartasDistintas.add(Map.entry(this.valores.get(indice), this.naipes.get(indice)))) {
                throw new IllegalArgumentException("Uma mão deve conter cinco cartas distintas");
            }
        }
    }

    public ClassificacaoMao classificar() {
        List<Integer> valoresOrdenados = valores.stream()
                .map(ValorCarta::numero).distinct().sorted().toList();
        boolean sequenciaAltaComAs = valoresOrdenados.equals(List.of(1, 10, 11, 12, 13));
        boolean sequencia = sequenciaAltaComAs
                || (valoresOrdenados.size() == 5 && valoresOrdenados.get(4) - valoresOrdenados.get(0) == 4);
        boolean mesmoNaipe = naipes.stream().allMatch(naipe -> naipe == naipes.get(0));

        int[] frequencias = new int[14];
        for (ValorCarta valor : valores) {
            frequencias[valor.numero()]++;
        }
        int pares = 0;
        int maiorFrequencia = 0;
        for (int frequencia : frequencias) {
            if (frequencia == 2) {
                pares++;
            }
            maiorFrequencia = Math.max(maiorFrequencia, frequencia);
        }

        if (mesmoNaipe && sequenciaAltaComAs) {
            return ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE;
        }
        if (mesmoNaipe && sequencia) {
            return ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE;
        }
        if (maiorFrequencia == 4) {
            return ClassificacaoMao.QUADRA;
        }
        if (maiorFrequencia == 3 && pares == 1) {
            return ClassificacaoMao.TRINCA_E_PAR;
        }
        if (mesmoNaipe) {
            return ClassificacaoMao.CINCO_DO_MESMO_NAIPE;
        }
        if (sequencia) {
            return ClassificacaoMao.SEQUENCIA;
        }
        if (maiorFrequencia == 3) {
            return ClassificacaoMao.TRINCA;
        }
        if (pares == 2) {
            return ClassificacaoMao.DOIS_PARES;
        }
        if (pares == 1) {
            return ClassificacaoMao.UM_PAR;
        }
        return ClassificacaoMao.CARTA_ALTA;
    }
}
```

`src/main/java/br/com/poquer/Naipe.java`

```java
package br.com.poquer;

public enum Naipe {
    COPAS, OUROS, PAUS, ESPADAS
}
```

`src/main/java/br/com/poquer/ValorCarta.java`

```java
package br.com.poquer;

public enum ValorCarta {
    AS(1), DOIS(2), TRES(3), QUATRO(4), CINCO(5), SEIS(6), SETE(7),
    OITO(8), NOVE(9), DEZ(10), VALETE(11), DAMA(12), REI(13);

    private final int numero;

    ValorCarta(int numero) {
        this.numero = numero;
    }

    int numero() {
        return numero;
    }
}
```

## Especificação

### Entradas válidas

Passe duas listas com cinco elementos cada. `valores[i]` e `naipes[i]` formam uma carta. Os cinco pares devem ser distintos. A ordem da mão é livre, desde que valor e naipe de cada carta permaneçam juntos ao reordenar as listas.

### Resultados e exceções

Uma sequência tem cinco valores consecutivos distintos. O ás pode ocupar a primeira posição na sequência mais baixa ou a última na sequência mais alta. Em outras posições, a passagem de rei para ás quebra a sequência.

O método devolve a primeira classificação aplicável, nesta ordem de prioridade:

1. `SEQUENCIA_REAL_DO_MESMO_NAIPE` — 10–J–Q–K–A do mesmo naipe.
2. `SEQUENCIA_DO_MESMO_NAIPE` — sequência do mesmo naipe.
3. `QUADRA` — quatro cartas do mesmo valor.
4. `TRINCA_E_PAR` — três cartas de um valor e duas de outro.
5. `CINCO_DO_MESMO_NAIPE` — cinco cartas do mesmo naipe sem sequência.
6. `SEQUENCIA` — sequência com mais de um naipe.
7. `TRINCA` — três cartas do mesmo valor.
8. `DOIS_PARES` — dois pares de valores distintos.
9. `UM_PAR` — duas cartas do mesmo valor.
10. `CARTA_ALTA` — demais mãos.

Lista nula ou elemento nulo provoca `NullPointerException`. Lista com tamanho diferente de cinco ou par de valor e naipe repetido provoca `IllegalArgumentException`.

## Análise

# Critérios de teste — poquer



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| `valores` | Lista nula (inválida) | `null`, gera `NullPointerException` |
| `valores` | Lista com elemento nulo (inválida) | Algum elemento é `null`, gera `NullPointerException` |
| `valores` | Tamanho menor que cinco (inválida) | 0 a 4 elementos, gera `IllegalArgumentException` |
| `valores` | Tamanho cinco (válida) | Exatamente 5 elementos não nulos |
| `valores` | Tamanho maior que cinco (inválida) | 6 ou mais elementos, gera `IllegalArgumentException` |
| `naipes` | Lista nula (inválida) | `null`, gera `NullPointerException` |
| `naipes` | Lista com elemento nulo (inválida) | Algum elemento é `null`, gera `NullPointerException` |
| `naipes` | Tamanho menor que cinco (inválida) | 0 a 4 elementos, gera `IllegalArgumentException` |
| `naipes` | Tamanho cinco (válida) | Exatamente 5 elementos não nulos |
| `naipes` | Tamanho maior que cinco (inválida) | 6 ou mais elementos, gera `IllegalArgumentException` |
| Cartas (pares valor e naipe) | Cartas distintas (válida) | Os cinco pares `valores[i]`, `naipes[i]` são diferentes entre si |
| Cartas (pares valor e naipe) | Carta repetida (inválida) | Algum par valor e naipe aparece mais de uma vez, gera `IllegalArgumentException` |
| Ordem das cartas | Ordem qualquer (válida) | Reordenar as cartas, mantendo cada valor com seu naipe, não altera a classificação |
| Naipes da mão | Mesmo naipe (válida) | As cinco cartas têm o mesmo naipe |
| Naipes da mão | Naipes mistos (válida) | Há pelo menos dois naipes diferentes |
| Repetição de valores | Cinco valores distintos (válida) | Padrão 1+1+1+1+1 |
| Repetição de valores | Um par (válida) | Padrão 2+1+1+1 |
| Repetição de valores | Dois pares (válida) | Padrão 2+2+1 |
| Repetição de valores | Trinca (válida) | Padrão 3+1+1 |
| Repetição de valores | Trinca e par (válida) | Padrão 3+2 |
| Repetição de valores | Quadra (válida) | Padrão 4+1 |
| Sequência | Sequência sem ás (válida) | Cinco valores consecutivos entre `DOIS` e `REI` |
| Sequência | Sequência baixa com ás (válida) | A–2–3–4–5, com o ás na primeira posição |
| Sequência | Sequência alta com ás (válida) | 10–J–Q–K–A, com o ás na última posição |
| Sequência | Passagem de rei para ás no meio (válida, não é sequência) | Valores que só seriam consecutivos dando a volta de rei para ás, como J–Q–K–A–2 |
| Sequência | Valores distintos não consecutivos (válida, não é sequência) | Cinco valores distintos cuja distância entre o maior e o menor passa de 4 |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Tamanho de `valores` | 4 / 5 / 6 | 4 e 6 são inválidos. Somente 5 é válido. |
| Tamanho de `naipes` | 4 / 5 / 6 | 4 e 6 são inválidos. Somente 5 é válido. |
| Repetição de cartas | 0 / 1 carta repetida | Nenhum par repetido é válido. Um único par repetido já é inválido. |
| Distância entre o maior e o menor valor (cinco valores distintos) | 4 / 5 | Distância 4 forma sequência. Distância 5 ou mais não forma, exceto 10–J–Q–K–A. |
| Ás na sequência baixa | A–2–3–4–5 | Menor sequência possível. O ás conta como valor 1. |
| Ás na sequência alta | 10–J–Q–K–A | Maior sequência possível. O ás conta acima do rei. |
| Passagem de rei para ás | Q–K–A–2–3, K–A–2–3–4, J–Q–K–A–2 | O ás fora da primeira ou da última posição quebra a sequência. Essas mãos não são sequência. |
| Maior sequência do mesmo naipe sem ás | 9–10–J–Q–K | É `SEQUENCIA_DO_MESMO_NAIPE`. Trocar o 9 pelo ás passa para `SEQUENCIA_REAL_DO_MESMO_NAIPE`. |
| Naipes iguais | 5 / 4 cartas do mesmo naipe | Cinco cartas do mesmo naipe contam como mesmo naipe. Quatro não contam. |
| Frequência máxima de um valor | 2 / 3 / 4 | 2 forma par, 3 forma trinca, 4 forma quadra. |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| E1 | Alguma lista nula ou com elemento nulo | Lançar `NullPointerException` |
| E2 | Listas sem nulos; alguma lista com tamanho diferente de 5 | Lançar `IllegalArgumentException` |
| E3 | Listas sem nulos e com 5 elementos; algum par valor e naipe repetido | Lançar `IllegalArgumentException` |
| R1 | Mão válida; mesmo naipe; valores 10–J–Q–K–A | `SEQUENCIA_REAL_DO_MESMO_NAIPE` |
| R2 | Mão válida; mesmo naipe; outra sequência (incluindo A–2–3–4–5) | `SEQUENCIA_DO_MESMO_NAIPE` |
| R3 | Mão válida; quatro cartas do mesmo valor; naipes indiferentes | `QUADRA` |
| R4 | Mão válida; três cartas de um valor e duas de outro; naipes indiferentes | `TRINCA_E_PAR` |
| R5 | Mão válida; mesmo naipe; não é sequência | `CINCO_DO_MESMO_NAIPE` |
| R6 | Mão válida; naipes mistos; sequência (incluindo A–2–3–4–5 e 10–J–Q–K–A) | `SEQUENCIA` |
| R7 | Mão válida; naipes mistos; três cartas de um valor e duas de valores diferentes entre si | `TRINCA` |
| R8 | Mão válida; naipes mistos; dois pares de valores distintos e uma carta avulsa | `DOIS_PARES` |
| R9 | Mão válida; naipes mistos; um par e três cartas de valores distintos | `UM_PAR` |
| R10 | Mão válida; naipes mistos; cinco valores distintos sem sequência | `CARTA_ALTA` |

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Construtor `Mao`, cópia das listas | `List.copyOf(valores)` e depois `List.copyOf(naipes)` lançam `NullPointerException` para lista nula ou com elemento nulo, antes de qualquer verificação de tamanho. | Exercitar cada lista nula e cada lista com elemento nulo, além do caminho sem exceção. |
| Construtor `Mao`, verificação de tamanho | `valores.size() != 5 \|\| naipes.size() != 5`. Por curto-circuito, o tamanho de `naipes` só é avaliado quando `valores` tem 5 elementos. | Exercitar verdadeiro por `valores` com tamanho diferente de 5, verdadeiro só por `naipes` com tamanho diferente de 5, e falso. |
| Construtor `Mao`, laço de cartas distintas | Insere cada par valor e naipe em um `HashSet`; se `add` devolve falso, lança `IllegalArgumentException`. | Exercitar o laço completo sem repetição e a saída antecipada com uma carta repetida. |
| `classificar`, sequência alta com ás | `sequenciaAltaComAs` compara os valores distintos ordenados com `[1, 10, 11, 12, 13]`. | Exercitar verdadeiro e falso. |
| `classificar`, sequência | `sequenciaAltaComAs \|\| (tamanho == 5 && maior - menor == 4)`. Por curto-circuito, o restante só é avaliado quando não é a sequência alta, e a diferença só quando há 5 valores distintos. | Exercitar verdadeiro pela sequência alta; falso por haver valores repetidos; verdadeiro pela diferença 4; falso por diferença diferente de 4. |
| `classificar`, mesmo naipe | `allMatch` compara todos os naipes com o primeiro. | Exercitar verdadeiro e falso. |
| `classificar`, contagem de frequências | Laço que conta pares (`frequencia == 2`) e guarda a maior frequência. | Exercitar o laço com nenhum, um e dois pares e com maiores frequências 1, 2, 3 e 4. |
| `classificar`, sequência real | `mesmoNaipe && sequenciaAltaComAs`. Por curto-circuito, a sequência alta só é avaliada com mesmo naipe. | Exercitar verdadeiro, falso por naipes mistos e falso por mesmo naipe sem sequência alta. |
| `classificar`, sequência do mesmo naipe | `mesmoNaipe && sequencia`, alcançada só quando a decisão anterior é falsa. | Exercitar verdadeiro, falso por naipes mistos e falso por mesmo naipe sem sequência. |
| `classificar`, quadra | `maiorFrequencia == 4`. | Exercitar verdadeiro e falso. |
| `classificar`, trinca e par | `maiorFrequencia == 3 && pares == 1`. Por curto-circuito, a contagem de pares só é avaliada com frequência máxima 3. | Exercitar verdadeiro, falso por frequência máxima diferente de 3 e falso por trinca sem par. |
| `classificar`, cinco do mesmo naipe | `mesmoNaipe`, alcançada sem sequência. Como as cartas são distintas, mão com mesmo naipe nunca tem valores repetidos, então as decisões de quadra e trinca e par são sempre falsas nesse caminho. | Exercitar verdadeiro e falso. |
| `classificar`, sequência com naipes mistos | `sequencia`, alcançada só com naipes mistos. | Exercitar verdadeiro com sequência comum, com A–2–3–4–5 e com 10–J–Q–K–A, e falso. |
| `classificar`, trinca, dois pares, um par e carta alta | Decisões em cadeia `maiorFrequencia == 3`, `pares == 2` e `pares == 1`, com retorno final `CARTA_ALTA`. | Exercitar o verdadeiro de cada decisão e o retorno final. |
