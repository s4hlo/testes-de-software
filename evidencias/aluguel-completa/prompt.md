Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Custo de locação de carro

## API pública

Classe `CalculadoraCustoLocacao` no pacote `br.com.aluguelcarros`. O tipo `BigDecimal` é de `java.math`.

```java
public CalculadoraCustoLocacao()
public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente,
    int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro,
    boolean possuiAtrasoAnterior)
```

- `CategoriaVeiculo` — `ECONOMICO`, `INTERMEDIARIO`, `SUV`.
- `NivelCliente` — `COMUM`, `PRATA`, `OURO`.
- `TipoSeguro` — `SEM_SEGURO`, `BASICO`, `COMPLETO`.

## Código

`src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java`

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        }

        if (numeroDiarias <= 0)
        {
            throw new IllegalArgumentException("Número de diárias deve ser maior que zero");
        }

        if (quilometrosRodados < 0)
        {
            throw new IllegalArgumentException("Quilometragem rodada não pode ser negativa");
        }

        if (horasAtraso < 0)
        {
            throw new IllegalArgumentException("Horas de atraso não podem ser negativas");
        }

        BigDecimal valorDiaria;
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            valorDiaria = new BigDecimal("180.00");
        }
        else
        {
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        if (nivelCliente == NivelCliente.PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.05");
        }
        else if (nivelCliente == NivelCliente.OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoFidelidade = BigDecimal.ZERO;
        }

        BigDecimal descontoFidelidade = valorDiariasComDesconto.multiply(taxaDescontoFidelidade);
        BigDecimal valorFinalDiarias = valorDiariasComDesconto.subtract(descontoFidelidade);

        // O uso de long evita estouro ao multiplicar uma quantidade grande de diárias.
        long franquiaQuilometros = 100L * numeroDiarias;
        long quilometrosExcedentes = (long) quilometrosRodados - franquiaQuilometros;
        BigDecimal custoQuilometragem;
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        else
        {
            BigDecimal tarifaQuilometrica;
            if (quilometrosExcedentes <= 100)
            {
                tarifaQuilometrica = new BigDecimal("0.80");
            }
            else if (quilometrosExcedentes <= 300)
            {
                tarifaQuilometrica = new BigDecimal("1.00");
            }
            else
            {
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        else
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/aluguelcarros/CategoriaVeiculo.java`

```java
package br.com.aluguelcarros;

public enum CategoriaVeiculo
{
    ECONOMICO,
    INTERMEDIARIO,
    SUV
}
```

`src/main/java/br/com/aluguelcarros/NivelCliente.java`

```java
package br.com.aluguelcarros;

public enum NivelCliente
{
    COMUM,
    PRATA,
    OURO
}
```

`src/main/java/br/com/aluguelcarros/TipoSeguro.java`

```java
package br.com.aluguelcarros;

public enum TipoSeguro
{
    SEM_SEGURO,
    BASICO,
    COMPLETO
}
```

## Especificação

### Entradas válidas

Informe categoria, nível e seguro. O número de diárias deve ser positivo. Quilometragem rodada e horas de atraso devem ser inteiros não negativos. `possuiAtrasoAnterior` indica se o cliente tem registro de atraso anterior.

### Resultados e exceções

O total em reais soma diárias após descontos, quilometragem excedente, seguro e atraso. O retorno é um `BigDecimal` com duas casas decimais e arredondamento `HALF_UP`.

| Componente | Regra |
|---|---|
| Diária | `ECONOMICO` R$ 120, `INTERMEDIARIO` R$ 180, `SUV` R$ 280. |
| Desconto por duração | Sobre as diárias brutas: 1–2 → 0%, 3–6 → 5%, 7–14 → 10%, 15 ou mais → 15%. |
| Fidelidade | Sobre as diárias após o desconto por duração: `PRATA` 5% a partir de 7 diárias, `OURO` 10% a partir de 5. `COMUM` ou cliente com atraso anterior recebe 0%. |
| Quilometragem | Franquia de 100 km por diária. Cobra-se todo o excedente a uma única tarifa: até 100 km → R$ 0,80/km, 101–300 km → R$ 1,00/km, acima de 300 km → R$ 1,50/km. |
| Seguro por diária | `SEM_SEGURO` R$ 0, `BASICO` R$ 25, `COMPLETO` R$ 45. |
| Atraso | 0–1 h → isento, 2–3 h → 20% da diária sem desconto por hora, 4 h ou mais → uma diária sem desconto. |

Categoria, nível ou seguro nulo geram `NullPointerException`. Com esses argumentos presentes, menos de uma diária, quilometragem negativa ou atraso negativo geram `IllegalArgumentException`.

## Análise

# Critérios de teste — aluguel



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| `categoria` | Econômico (válida) | `ECONOMICO`, diária de R$ 120 |
| `categoria` | Intermediário (válida) | `INTERMEDIARIO`, diária de R$ 180 |
| `categoria` | SUV (válida) | `SUV`, diária de R$ 280 |
| `categoria` | Nula (inválida) | `null`, gera `NullPointerException` |
| `nivelCliente` | Comum (válida) | `COMUM`, sem desconto de fidelidade |
| `nivelCliente` | Prata (válida) | `PRATA` |
| `nivelCliente` | Ouro (válida) | `OURO` |
| `nivelCliente` | Nulo (inválida) | `null`, gera `NullPointerException` |
| `seguro` | Sem seguro (válida) | `SEM_SEGURO`, R$ 0 por diária |
| `seguro` | Básico (válida) | `BASICO`, R$ 25 por diária |
| `seguro` | Completo (válida) | `COMPLETO`, R$ 45 por diária |
| `seguro` | Nulo (inválida) | `null`, gera `NullPointerException` |
| `numeroDiarias` | Não positivo (inválida) | Inteiros menores que 1, geram `IllegalArgumentException` |
| `numeroDiarias` | Sem desconto por duração (válida) | 1 a 2 diárias, desconto de 0% |
| `numeroDiarias` | Desconto de 5% (válida) | 3 a 6 diárias |
| `numeroDiarias` | Desconto de 10% (válida) | 7 a 14 diárias |
| `numeroDiarias` | Desconto de 15% (válida) | 15 diárias ou mais |
| `quilometrosRodados` | Negativa (inválida) | Inteiros menores que 0, geram `IllegalArgumentException` |
| `quilometrosRodados` | Dentro da franquia (válida) | De 0 até 100 km por diária, sem cobrança |
| Excedente de quilometragem (km rodados menos 100 por diária) | Excedente pequeno (válida) | 1 a 100 km excedentes, todo o excedente a R$ 0,80/km |
| Excedente de quilometragem | Excedente médio (válida) | 101 a 300 km excedentes, todo o excedente a R$ 1,00/km |
| Excedente de quilometragem | Excedente grande (válida) | Mais de 300 km excedentes, todo o excedente a R$ 1,50/km |
| `horasAtraso` | Negativo (inválida) | Inteiros menores que 0, geram `IllegalArgumentException` |
| `horasAtraso` | Isento (válida) | 0 a 1 hora, sem cobrança |
| `horasAtraso` | Atraso cobrado por hora (válida) | 2 a 3 horas, 20% da diária sem desconto por hora |
| `horasAtraso` | Atraso de uma diária (válida) | 4 horas ou mais, uma diária sem desconto |
| `possuiAtrasoAnterior` | Sem atraso anterior (válida) | `false`, a fidelidade pode ser aplicada |
| `possuiAtrasoAnterior` | Com atraso anterior (válida) | `true`, fidelidade de 0% |
| Fidelidade `PRATA` | Prata com duração insuficiente (válida) | Menos de 7 diárias, 0% |
| Fidelidade `PRATA` | Prata com duração suficiente (válida) | 7 diárias ou mais, 5% sobre as diárias já descontadas pela duração |
| Fidelidade `OURO` | Ouro com duração insuficiente (válida) | Menos de 5 diárias, 0% |
| Fidelidade `OURO` | Ouro com duração suficiente (válida) | 5 diárias ou mais, 10% sobre as diárias já descontadas pela duração |
| Retorno | Valor monetário | `BigDecimal` com duas casas decimais e arredondamento `HALF_UP` |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| `numeroDiarias` | 1 | Abaixo de 1 é inválido. O limite 1 é válido e pertence à faixa sem desconto. |
| `numeroDiarias` | 2 / 3 | 2 pertence à faixa de 0%. 3 pertence à faixa de 5%. |
| `numeroDiarias` | 6 / 7 | 6 pertence à faixa de 5%. 7 pertence à faixa de 10%. |
| `numeroDiarias` | 14 / 15 | 14 pertence à faixa de 10%. 15 pertence à faixa de 15%. |
| Fidelidade `OURO` | 4 / 5 diárias | Com 4 diárias o Ouro recebe 0%. A partir de 5, inclusive, recebe 10%. |
| Fidelidade `PRATA` | 6 / 7 diárias | Com 6 diárias o Prata recebe 0%. A partir de 7, inclusive, recebe 5%. |
| `quilometrosRodados` | 0 | Abaixo de 0 é inválido. O limite 0 é válido e não gera cobrança. |
| Excedente de quilometragem | 0 / 1 km excedente | Quilometragem igual à franquia (excedente 0) não é cobrada. Excedente de 1 km já é cobrado a R$ 0,80/km. |
| Excedente de quilometragem | 100 / 101 km excedentes | 100 pertence à tarifa de R$ 0,80. 101 pertence à tarifa de R$ 1,00, aplicada a todo o excedente. |
| Excedente de quilometragem | 300 / 301 km excedentes | 300 pertence à tarifa de R$ 1,00. 301 pertence à tarifa de R$ 1,50, aplicada a todo o excedente. |
| `horasAtraso` | 0 | Abaixo de 0 é inválido. O limite 0 é válido e isento. |
| `horasAtraso` | 1 / 2 | 1 hora é isenta. 2 horas já são cobradas por hora. |
| `horasAtraso` | 3 / 4 | 3 horas são cobradas por hora (60% da diária). 4 horas passam a custar uma diária inteira. |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| E1 | Categoria, nível ou seguro nulo; demais argumentos indiferentes | Lançar `NullPointerException` |
| E2 | Categoria, nível e seguro presentes; diárias menor que 1 | Lançar `IllegalArgumentException` |
| E3 | Categoria, nível e seguro presentes; quilometragem negativa | Lançar `IllegalArgumentException` |
| E4 | Categoria, nível e seguro presentes; horas de atraso negativas | Lançar `IllegalArgumentException` |
| F1 | Entradas válidas; nível `COMUM`; diárias e atraso anterior indiferentes | Fidelidade de 0% |
| F2 | Entradas válidas; nível `PRATA`; 7 diárias ou mais; sem atraso anterior | Fidelidade de 5% sobre as diárias após o desconto por duração |
| F3 | Entradas válidas; nível `PRATA`; menos de 7 diárias; atraso anterior indiferente | Fidelidade de 0% |
| F4 | Entradas válidas; nível `PRATA`; 7 diárias ou mais; com atraso anterior | Fidelidade de 0% |
| F5 | Entradas válidas; nível `OURO`; 5 diárias ou mais; sem atraso anterior | Fidelidade de 10% sobre as diárias após o desconto por duração |
| F6 | Entradas válidas; nível `OURO`; menos de 5 diárias; atraso anterior indiferente | Fidelidade de 0% |
| F7 | Entradas válidas; nível `OURO`; 5 diárias ou mais; com atraso anterior | Fidelidade de 0% |
| T1 | Entradas válidas | Total = diárias após desconto por duração e fidelidade + quilometragem excedente + seguro × diárias + atraso, com duas casas e `HALF_UP` |

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `calcularCustoLocacao`, checagem de nulos | `categoria == null \|\| nivelCliente == null \|\| seguro == null`. Por curto-circuito, o nível só é avaliado quando a categoria não é nula, e o seguro só quando categoria e nível não são nulos. | Exercitar o resultado verdadeiro causado por cada condição isoladamente (categoria nula; só nível nulo; só seguro nulo) e o resultado falso. |
| `calcularCustoLocacao`, validação de diárias | `numeroDiarias <= 0`, avaliada só depois que os três objetos são não nulos. | Exercitar verdadeiro e falso. |
| `calcularCustoLocacao`, validação de quilometragem | `quilometrosRodados < 0`, avaliada só com diárias válidas. | Exercitar verdadeiro e falso. |
| `calcularCustoLocacao`, validação de atraso | `horasAtraso < 0`, avaliada só com diárias e quilometragem válidas. | Exercitar verdadeiro e falso. |
| `calcularCustoLocacao`, seleção da diária | Cadeia `if/else if/else` sobre a categoria: `ECONOMICO`, `INTERMEDIARIO` e, no `else`, `SUV`. | Exercitar os três ramos. |
| `calcularCustoLocacao`, desconto por duração | Cadeia `<= 2`, `<= 6`, `<= 14` e `else` sobre o número de diárias. | Exercitar os quatro ramos. |
| `calcularCustoLocacao`, fidelidade Prata | `nivelCliente == PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior`. Por curto-circuito, a duração só é avaliada para Prata, e o atraso anterior só para Prata com 7 diárias ou mais. | Exercitar o resultado verdadeiro e o falso causado por cada condição (nível diferente de Prata; Prata com menos de 7 diárias; Prata com 7 ou mais e atraso anterior). |
| `calcularCustoLocacao`, fidelidade Ouro | `nivelCliente == OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior`, avaliada só quando a decisão do Prata é falsa. Mesmo curto-circuito da linha anterior. | Exercitar o resultado verdadeiro e o falso causado por cada condição (nível `COMUM`; Ouro com menos de 5 diárias; Ouro com 5 ou mais e atraso anterior). |
| `calcularCustoLocacao`, fidelidade padrão | Ramo `else` que atribui 0% quando as duas decisões de fidelidade são falsas. | Exercitar o ramo. |
| `calcularCustoLocacao`, existência de excedente | Calcula `quilometrosRodados - 100L * numeroDiarias` em `long` e testa `<= 0`. | Exercitar verdadeiro (excedente negativo e igual a zero) e falso (excedente positivo). |
| `calcularCustoLocacao`, tarifa do excedente | Dentro do ramo com excedente, cadeia `<= 100`, `<= 300` e `else`. | Exercitar os três ramos. |
| `calcularCustoLocacao`, seguro | Cadeia `SEM_SEGURO`, `BASICO` e, no `else`, `COMPLETO`; o valor por diária é multiplicado pelo número de diárias. | Exercitar os três ramos. |
| `calcularCustoLocacao`, atraso | Cadeia `<= 1`, `<= 3` e `else`; o segundo ramo multiplica 20% da diária pelas horas e o terceiro usa uma diária. | Exercitar os três ramos. |
| `calcularCustoLocacao`, total | Soma os quatro componentes e aplica `setScale(2, HALF_UP)`. | Exercitar um caminho válido em que desconto por duração, fidelidade, excedente, seguro e atraso sejam todos diferentes de zero. |
