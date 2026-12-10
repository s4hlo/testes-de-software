package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteCompleta {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();

    /* ---------- validações de argumentos ---------- */

    @Test
    @DisplayName("NullPointerException quando categoria é nula")
    void deveLancarNPEQuandoCategoriaNula() {
        Executable exec = () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("NullPointerException quando nivelCliente é nulo")
    void deveLancarNPEQuandoNivelClienteNulo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("NullPointerException quando tipoSeguro é nulo")
    void deveLancarNPEQuandoSeguroNulo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                null, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando número de diárias <= 0")
    void deveLancarIAEQuandoDiariasInvalidas() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando quilometragem negativa")
    void deveLancarIAEQuandoQuilometragemNegativa() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando horas de atraso negativas")
    void deveLancarIAEQuandoAtrasoNegativo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5,
                TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    /* ---------- seleção de diária ---------- */

    @Test
    @DisplayName("Valor da diária ECONOMICO = 120.00")
    void deveCalcularComDiariaEconomico() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("Valor da diária INTERMEDIARIO = 180.00")
    void deveCalcularComDiariaIntermediario() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("180.00"), total);
    }

    @Test
    @DisplayName("Valor da diária SUV = 280.00")
    void deveCalcularComDiariaSUV() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("280.00"), total);
    }

    /* ---------- desconto por duração ---------- */

    @Test
    @DisplayName("Desconto 5% para 4 diárias (ECONOMICO)")
    void descontoDuracao5Porcento() {
        // 4 * 120 = 480 ; 5% = 24 ; total = 456
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 4, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("456.00"), total);
    }

    @Test
    @DisplayName("Desconto 10% para 10 diárias (INTERMEDIARIO)")
    void descontoDuracao10Porcento() {
        // 10 * 180 = 1800 ; 10% = 180 ; total = 1620
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 10, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1620.00"), total);
    }

    @Test
    @DisplayName("Desconto 15% para 20 diárias (SUV)")
    void descontoDuracao15Porcento() {
        // 20 * 280 = 5600 ; 15% = 840 ; total = 4760
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 20, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("4760.00"), total);
    }

    /* ---------- fidelidade ---------- */

    @Test
    @DisplayName("Fidelidade PRATA 5% a partir de 7 diárias sem atraso anterior")
    void fidelidadePrataComDesconto() {
        // Diária SUV 280, 7 diárias = 1960
        // Desconto duração (7 diárias -> 10%) = 196
        // Valor após duração = 1764
        // Fidelidade 5% = 88.20
        // Total = 1764 - 88.20 = 1675.80
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.PRATA, 7, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1675.80"), total);
    }

    @Test
    @DisplayName("Fidelidade PRATA sem desconto quando diárias < 7")
    void fidelidadePrataSemDescontoPorDuracaoInsuficiente() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.PRATA, 6, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        // 6 * 280 = 1680 ; desconto 5% = 84 ; sem fidelidade
        assertEquals(new BigDecimal("1596.00"), total);
    }

    @Test
    @DisplayName("Fidelidade OURO 10% a partir de 5 diárias sem atraso anterior")
    void fidelidadeOuroComDesconto() {
        // Diária INTERMEDIARIO 180, 5 diárias = 900
        // Desconto duração (5 diárias -> 5%) = 45
        // Valor após duração = 855
        // Fidelidade 10% = 85.50
        // Total = 769.50
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("769.50"), total);
    }

    @Test
    @DisplayName("Fidelidade OURO sem desconto quando há atraso anterior")
    void fidelidadeOuroSemDescontoPorAtrasoAnterior() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0,
                TipoSeguro.SEM_SEGURO, true);
        // 5 * 180 = 900 ; desconto 5% = 45 ; sem fidelidade
        assertEquals(new BigDecimal("855.00"), total);
    }

    /* ---------- quilometragem excedente ---------- */

    @Test
    @DisplayName("Excedente 50 km (tarifa 0.80) para 1 diária")
    void quilometragemExcedentePequeno() {
        // Diária ECONOMICO 120, franquia = 100 km, rodado = 150 km => excedente 50
        // Custo km = 50 * 0.80 = 40
        // Total = 120 + 40 = 160
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 150, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("160.00"), total);
    }

    @Test
    @DisplayName("Excedente 150 km (tarifa 1.00) para 2 diárias")
    void quilometragemExcedenteMedio() {
        // Diárias ECONOMICO 2*120=240 ; franquia = 200 km ; rodado = 350 km => excedente 150
        // Custo km = 150 * 1.00 = 150
        // Total = 240 + 150 = 390
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 350, 0,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("390.00"), total);
    }

    /* ---------- seguro ---------- */

    @Test
    @DisplayName("Seguro BASICO = 25.00 por diária")
    void seguroBasico() {
        // 2 diárias SUV = 560 ; seguro = 2*25 = 50 ; total = 610
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 2, 0, 0,
                TipoSeguro.BASICO, false);
        assertEquals(new BigDecimal("610.00"), total);
    }

    @Test
    @DisplayName("Seguro COMPLETO = 45.00 por diária")
    void seguroCompleto() {
        // 1 diária ECONOMICO = 120 ; seguro = 45 ; total = 165
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                TipoSeguro.COMPLETO, false);
        assertEquals(new BigDecimal("165.00"), total);
    }

    /* ---------- atraso ---------- */

    @Test
    @DisplayName("Atraso 2 horas = 20% da diária por hora")
    void atrasoDuasHoras() {
        // Diária INTERMEDIARIO 180 ; atraso = 180*0.20*2 = 72 ; total = 252
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 2,
                TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("252.00"), total);
    }

    /* ---------- caminho completo com todos os componentes diferentes de zero ---------- */

    @Test
    @DisplayName("Cálculo completo: desconto duração, fidelidade, km excedente, seguro e atraso")
    void caminhoCompleto() {
        // Dados:
        // Categoria: INTERMEDIARIO (180)
        // Diárias: 8 -> bruto = 1440
        // Desconto duração (8 -> 10%) = 144
        // Valor após duração = 1296
        // Nivel: PRATA, sem atraso anterior, 8 >=7 -> fidelidade 5% = 64.80
        // Valor diárias final = 1231.20
        // Quilometragem: 8 diárias => franquia 800 km, rodado 950 km => excedente 150 km -> tarifa 1.00
        // Custo km = 150 * 1.00 = 150
        // Seguro: COMPLETO 45 * 8 = 360
        // Atraso: 3 horas -> 20% da diária * 3 = 180 * 0.20 * 3 = 108
        // Total = 1231.20 + 150 + 360 + 108 = 1849.20
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.PRATA, 8, 950, 3,
                TipoSeguro.COMPLETO, false);
        assertEquals(new BigDecimal("1849.20"), total);
    }

    /* ---------- cobertura de decisões de fidelidade (Prata) ---------- */

    @Nested
    @DisplayName("Fidelidade Prata - caminhos de decisão")
    class FidelidadePrata {

        @Test
        void nivelDiferenteDePrata() {
            // Nivel COMUM, 10 diárias -> nenhum desconto fidelidade
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 10, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // 10*280=2800 ; desconto 10% = 280 ; total = 2520
            assertEquals(new BigDecimal("2520.00"), total);
        }

        @Test
        void prataMenosDe7Diarias() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.PRATA, 6, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // 6*280=1680 ; desconto 5% =84 ; total =1596
            assertEquals(new BigDecimal("1596.00"), total);
        }

        @Test
        void prataComAtrasoAnterior() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.PRATA, 7, 0, 0,
                    TipoSeguro.SEM_SEGURO, true);
            // 7*280=1960 ; desconto 10% =196 ; sem fidelidade =1764
            assertEquals(new BigDecimal("1764.00"), total);
        }
    }

    /* ---------- cobertura de decisões de fidelidade (Ouro) ---------- */

    @Nested
    @DisplayName("Fidelidade Ouro - caminhos de decisão")
    class FidelidadeOuro {

        @Test
        void nivelDiferenteDeOuro() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 5, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // 5*120=600 ; desconto 5% =30 ; total =570
            assertEquals(new BigDecimal("570.00"), total);
        }

        @Test
        void ouroMenosDe5Diarias() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 4, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // 4*120=480 ; desconto 5% =24 ; total =456
            assertEquals(new BigDecimal("456.00"), total);
        }

        @Test
        void ouroComAtrasoAnterior() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 5, 0, 0,
                    TipoSeguro.SEM_SEGURO, true);
            // 5*120=600 ; desconto 5% =30 ; sem fidelidade =570
            assertEquals(new BigDecimal("570.00"), total);
        }
    }
}