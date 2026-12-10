package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();

    @Test
    @DisplayName("NullPointerException quando categoria é nula")
    void testNullCategoriaThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("NullPointerException quando nivelCliente é nulo")
    void testNullNivelThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("NullPointerException quando seguro é nulo")
    void testNullSeguroThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando número de diárias <= 0")
    void testNumeroDiariasZeroThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando quilometragem é negativa")
    void testQuilometragemNegativaThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    @DisplayName("IllegalArgumentException quando horas de atraso são negativas")
    void testHorasAtrasoNegativaThrows() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Nested
    @DisplayName("Teste de valores de diária por categoria")
    class DiarioTests {

        @Test
        void testValorDiariaEconomico() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("120.00"), total);
        }

        @Test
        void testValorDiariaIntermediario() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("180.00"), total);
        }

        @Test
        void testValorDiariaSUV() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("280.00"), total);
        }
    }

    @Nested
    @DisplayName("Descontos por duração")
    class DescontoDuracaoTests {

        @Test
        void testDescontoDuracao5Porcento() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*4 = 480 ; 5% = 24 ; 480-24 = 456
            assertEquals(new BigDecimal("456.00"), total);
        }

        @Test
        void testDescontoDuracao10Porcento() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*7 = 840 ; 10% = 84 ; 756
            assertEquals(new BigDecimal("756.00"), total);
        }

        @Test
        void testDescontoDuracao15Porcento() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 15, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*15 = 1800 ; 15% = 270 ; 1530
            assertEquals(new BigDecimal("1530.00"), total);
        }
    }

    @Nested
    @DisplayName("Descontos de fidelidade")
    class FidelidadeTests {

        @Test
        void testFidelidadePrataSemDescontoPorDuracao() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 6, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // base 720, duracao 5% => 36, subtotal 684, no fidelidade
            assertEquals(new BigDecimal("684.00"), total);
        }

        @Test
        void testFidelidadeOuroApto() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // base 600, duracao 5% =>30, subtotal 570, fidelidade 10% =>57, final 513
            assertEquals(new BigDecimal("513.00"), total);
        }

        @Test
        void testFidelidadeOuroComAtrasoAnterior() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, true);
            // base 600, duracao 5% =>30, subtotal 570, fidelidade 0
            assertEquals(new BigDecimal("570.00"), total);
        }
    }

    @Nested
    @DisplayName("Cálculo de quilometragem")
    class QuilometragemTests {

        @Test
        void testQuilometragemDentroFranquia() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 200, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*2 = 240, sem desconto, sem km extra
            assertEquals(new BigDecimal("240.00"), total);
        }

        @Test
        void testQuilometragemExcedentePequeno() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 250, 0, TipoSeguro.SEM_SEGURO, false);
            // franquia 200, excedente 50 *0.80 =40 ; diarias 240
            assertEquals(new BigDecimal("280.00"), total);
        }

        @Test
        void testQuilometragemExcedenteMedio() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 350, 0, TipoSeguro.SEM_SEGURO, false);
            // excedente 150 *1.00 =150 ; diarias 240
            assertEquals(new BigDecimal("390.00"), total);
        }
    }

    @Nested
    @DisplayName("Cálculo de atraso")
    class AtrasoTests {

        @Test
        void testAtrasoIsentoZeroHoras() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("120.00"), total);
        }

        @Test
        void testAtrasoIsentoUmaHora() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("120.00"), total);
        }

        @Test
        void testAtrasoPorHoraDuasHoras() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false);
            // 20% *2 = 48
            assertEquals(new BigDecimal("168.00"), total);
        }

        @Test
        void testAtrasoPorHoraTresHoras() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false);
            // 20% *3 = 72
            assertEquals(new BigDecimal("192.00"), total);
        }

        @Test
        void testAtrasoDiariaQuatroHoras() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false);
            // custo atraso = diária inteira 120
            assertEquals(new BigDecimal("240.00"), total);
        }
    }
}