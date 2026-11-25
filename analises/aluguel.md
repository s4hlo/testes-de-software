# Critérios de teste — aluguel

> Orientação: As linhas preenchidas usam um pedido fictício e servem para testar a montagem dos prompts. Substituam todas essas linhas pela análise da funcionalidade deste arquivo antes de preparar o plano oficial. Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem as faixas de diárias, quilometragem e atraso e as regras de fidelidade.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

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

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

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

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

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

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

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
