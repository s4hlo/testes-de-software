Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Consolidação parcial acadêmica

## API pública

Classe `ConsolidacaoParcial` no pacote `br.com.academico`.

```java
public static SituacaoAcademica consolidarParcialmente(
    Float nota1, Float nota2, Float nota3, Integer frequencia)
```

O enum de retorno `SituacaoAcademica` contém `REMF`, `REPF`, `REP`, `APR`, `APRN` e `REC`.

## Código

`src/main/java/br/com/academico/ConsolidacaoParcial.java`

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);

        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/academico/SituacaoAcademica.java`

```java
package br.com.academico;

public enum SituacaoAcademica {
    REPF, REP, REC, APR, APRN, REMF
}
```

## Especificação

### Entradas válidas

As três notas devem ser finitas e pertencer a [0, 10]. A frequência, em porcentagem inteira já calculada sobre a base aplicável, deve pertencer a [0, 100].

### Resultados e exceções

Cada nota é arredondada para uma casa decimal com `HALF_UP`. A média aritmética dessas três notas também é arredondada para uma casa decimal com `HALF_UP`. As decisões usam os valores arredondados.

| Condição | `SituacaoAcademica` |
|---|---|
| Frequência abaixo de 75% e média menor que 3 | `REMF` — reprovado por média e faltas |
| Frequência abaixo de 75% e média de pelo menos 3 | `REPF` — reprovado por faltas |
| Frequência de pelo menos 75% e média menor que 3 | `REP` — reprovado por média |
| Frequência de pelo menos 75% e média de pelo menos 7 | `APR` — aprovado por média |
| Frequência de pelo menos 75%, média de 5 até abaixo de 7 e todas as notas de pelo menos 3 | `APRN` — aprovado por notas |
| Frequência de pelo menos 75% e demais casos com média de pelo menos 3 | `REC` — em recuperação |

Para entradas com um único argumento inválido, nulos provocam `NullPointerException` e valores fora do domínio, incluindo notas não finitas, provocam `IllegalArgumentException`.

## Análise

# Critérios de teste — academico



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| `nota1`, `nota2`, `nota3` (cada uma) | Nota válida | Valor finito em [0, 10] |
| `nota1`, `nota2`, `nota3` (cada uma) | Nota nula (inválida) | `null`, gera `NullPointerException` |
| `nota1`, `nota2`, `nota3` (cada uma) | Nota negativa (inválida) | Valor finito menor que 0, gera `IllegalArgumentException` |
| `nota1`, `nota2`, `nota3` (cada uma) | Nota acima de 10 (inválida) | Valor finito maior que 10, gera `IllegalArgumentException` |
| `nota1`, `nota2`, `nota3` (cada uma) | Nota não finita (inválida) | `NaN`, infinito positivo ou infinito negativo, gera `IllegalArgumentException` |
| `frequencia` | Frequência insuficiente (válida) | Inteiros de 0 a 74 |
| `frequencia` | Frequência suficiente (válida) | Inteiros de 75 a 100 |
| `frequencia` | Frequência nula (inválida) | `null`, gera `NullPointerException` |
| `frequencia` | Frequência negativa (inválida) | Inteiros menores que 0, gera `IllegalArgumentException` |
| `frequencia` | Frequência acima de 100 (inválida) | Inteiros maiores que 100, gera `IllegalArgumentException` |
| Arredondamento de cada nota | Arredonda para baixo | Segunda casa decimal menor que 5; a nota mantém a primeira casa |
| Arredondamento de cada nota | Arredonda para cima | Segunda casa decimal de pelo menos 5; a primeira casa sobe (`HALF_UP`) |
| Média arredondada | Média baixa | Menor que 3 |
| Média arredondada | Média intermediária inferior | De 3 até abaixo de 5 |
| Média arredondada | Média intermediária superior | De 5 até abaixo de 7 |
| Média arredondada | Média alta | De 7 a 10 |
| Menor nota arredondada | Alguma nota baixa | Pelo menos uma nota arredondada menor que 3 |
| Menor nota arredondada | Todas as notas suficientes | As três notas arredondadas são pelo menos 3 |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Cada nota | 0 | Abaixo de 0 é inválido. O limite 0 é válido. |
| Cada nota | 10 | Acima de 10 é inválido, mesmo que o valor arredondado fosse 10,0. O limite 10 é válido. |
| `frequencia` | 0 | Abaixo de 0 é inválido. O limite 0 é válido e insuficiente. |
| `frequencia` | 74 / 75 | 74 pertence à frequência insuficiente. 75 pertence à frequência suficiente. |
| `frequencia` | 100 | Acima de 100 é inválido. O limite 100 é válido e suficiente. |
| Média arredondada | 3,0 | Abaixo de 3,0 é média baixa. 3,0 pertence à faixa de pelo menos 3. Uma média bruta que arredonda para 3,0 também pertence a essa faixa. |
| Média arredondada | 5,0 | Abaixo de 5,0 não permite `APRN`. 5,0 pertence à faixa de 5 até abaixo de 7. |
| Média arredondada | 7,0 | Abaixo de 7,0 não é `APR`. 7,0 pertence à média alta. Uma média bruta que arredonda para 7,0 também pertence a essa faixa. |
| Menor nota arredondada | 3,0 | Abaixo de 3,0 impede `APRN`. 3,0 é suficiente. Uma nota que arredonda para 3,0 (por exemplo, com segunda casa 5) também é suficiente. |
| Arredondamento de nota | Segunda casa 4 / 5 | Segunda casa 4 arredonda para baixo. Segunda casa 5 arredonda para cima. |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| E1 | Exatamente um argumento nulo; os demais válidos | Lançar `NullPointerException` |
| E2 | Exatamente um argumento fora do domínio (nota não finita, nota fora de [0, 10] ou frequência fora de [0, 100]); os demais válidos | Lançar `IllegalArgumentException` |
| R1 | Frequência menor que 75; média menor que 3; menor nota indiferente | `REMF` |
| R2 | Frequência menor que 75; média de pelo menos 3; menor nota indiferente | `REPF` |
| R3 | Frequência de pelo menos 75; média menor que 3; menor nota indiferente | `REP` |
| R4 | Frequência de pelo menos 75; média de pelo menos 7; menor nota indiferente | `APR` |
| R5 | Frequência de pelo menos 75; média de 5 até abaixo de 7; todas as notas de pelo menos 3 | `APRN` |
| R6 | Frequência de pelo menos 75; média de 5 até abaixo de 7; alguma nota menor que 3 | `REC` |
| R7 | Frequência de pelo menos 75; média de 3 até abaixo de 5; menor nota indiferente | `REC` |

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, frequência nula | `Objects.requireNonNull(frequencia)` é a primeira verificação, antes de qualquer nota. | Exercitar frequência nula e não nula. |
| `consolidarParcialmente`, faixa da frequência | `frequencia < 0 \|\| frequencia > 100`. Por curto-circuito, o limite superior só é avaliado quando a frequência não é negativa. | Exercitar verdadeiro por frequência negativa, verdadeiro por frequência acima de 100 e falso. |
| `arredondarNota`, nota nula | `Objects.requireNonNull(nota)`. O método é chamado para `nota1`, `nota2` e `nota3`, nessa ordem, então a validação de uma nota só ocorre se as anteriores forem válidas. | Exercitar nota nula em cada uma das três chamadas e nota não nula. |
| `arredondarNota`, domínio da nota | `!Float.isFinite(nota) \|\| nota < 0 \|\| nota > 10`. Por curto-circuito, `nota < 0` só é avaliada para notas finitas, e `nota > 10` só para notas finitas e não negativas. | Exercitar verdadeiro por nota não finita, verdadeiro por nota negativa, verdadeiro por nota acima de 10 e falso; exercitar o resultado verdadeiro em cada uma das três notas. |
| `arredondarNota`, arredondamento | Converte a nota com `Float.toString` para `BigDecimal` e aplica `setScale(1, HALF_UP)`. | Exercitar notas que arredondam para cima e para baixo. |
| `consolidarParcialmente`, cálculo da média | Soma as três notas arredondadas e divide por 3 com uma casa e `HALF_UP`. | Exercitar uma soma cuja divisão arredonda para cima e outra que arredonda para baixo. |
| `consolidarParcialmente`, média baixa | `media < 3`; quando verdadeira, o operador ternário `frequencia < 75` escolhe entre `REMF` e `REP`. | Exercitar a decisão verdadeira com os dois resultados do ternário e a decisão falsa. |
| `consolidarParcialmente`, reprovação por faltas | `frequencia < 75`, alcançada só com média de pelo menos 3. | Exercitar verdadeiro e falso. |
| `consolidarParcialmente`, aprovação por média | `media >= 7`, alcançada só com média de pelo menos 3 e frequência de pelo menos 75. | Exercitar verdadeiro e falso. |
| `consolidarParcialmente`, aprovação por notas | Calcula a menor nota arredondada e avalia `media >= 5 && menorNota >= 3`. Por curto-circuito, a menor nota só é comparada quando a média é pelo menos 5. | Exercitar verdadeiro, falso por média menor que 5 e falso por média de pelo menos 5 com menor nota abaixo de 3. |
| `consolidarParcialmente`, recuperação | Retorno final `REC` quando nenhuma decisão anterior retorna. | Exercitar o caminho até o retorno final. |
