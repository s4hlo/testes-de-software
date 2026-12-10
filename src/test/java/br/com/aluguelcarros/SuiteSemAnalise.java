package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemAnalise {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    @Nested
    @DisplayName("Validação de argumentos")
    class ArgumentValidation {

        @Test
        void deveLancarNullPointerExceptionQuandoCategoriaNula() {
            assertThrows(NullPointerException.class,
                    () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void deveLancarNullPointerExceptionQuandoNivelNulo() {
            assertThrows(NullPointerException.class,
                    () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void deveLancarNullPointerExceptionQuandoSeguroNulo() {
            assertThrows(NullPointerException.class,
                    () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoDiariasZero() {
            assertThrows(IllegalArgumentException.class,
                    () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoQuilometragemNegativa() {
            assertThrows(IllegalArgumentException.class,
                    () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void deveLancarIllegalArgumentExceptionQuandoAtrasoNegativo() {
            assertThrows(IllegalArgumentException.class,
                    () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Nested
    @DisplayName("Cálculo de diárias e descontos")
    class DiariasDescontos {

        @Test
        void semDescontoDuracaoPara1e2Diarias() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // 2 * 180 = 360
            assertEquals(new BigDecimal("360.00"), total);
        }

        @Test
        void descontoDuracao5PorCentoPara3Diarias() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // bruto 3*120=360, 5% =18, final 342
            assertEquals(new BigDecimal("342.00"), total);
        }

        @Test
        void descontoDuracao10PorCentoPara10Diarias() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 10, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // bruto 10*280=2800, 10% =280, final 2520
            assertEquals(new BigDecimal("2520.00"), total);
        }

        @Test
        void descontoDuracao15PorCentoPara15Diarias() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 15, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // bruto 15*180=2700, 15% =405, final 2295
            assertEquals(new BigDecimal("2295.00"), total);
        }

        @Test
        void descontoFidelidadeOuroApos5DiariasSemAtrasoAnterior() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // bruto 5*180=900, duracao 5% (5=>5%) =>45, after duracao 855
            // fidelidade 10% of 855 =85.50, final 769.50
            assertEquals(new BigDecimal("769.50"), total);
        }

        @Test
        void semDescontoFidelidadeQuandoAtrasoAnterior() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 6, 0, 0,
                    TipoSeguro.SEM_SEGURO, true);
            // bruto 6*280=1680, duracao 5% =>84, after duracao 1596, fidelidade 0
            assertEquals(new BigDecimal("1596.00"), total);
        }
    }

    @Nested
    @DisplayName("Cálculo de quilometragem")
    class Quilometragem {

        @Test
        void tarifa0_80Ate100Excedente() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 250, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // franquia 200, excedente 50 *0.80 =40
            // diarias 2*180=360
            assertEquals(new BigDecimal("400.00"), total);
        }

        @Test
        void tarifa1_00Entre101E300Excedente() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 350, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // franquia 200, excedente 150 *1.00 =150
            // diarias 360
            assertEquals(new BigDecimal("510.00"), total);
        }

        @Test
        void tarifa1_50AcimaDe300Excedente() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 500, 0,
                    TipoSeguro.SEM_SEGURO, false);
            // franquia 100, excedente 400 *1.50 =600
            // diarias 280
            assertEquals(new BigDecimal("880.00"), total);
        }
    }

    @Nested
    @DisplayName("Cálculo de seguro")
    class Seguro {

        @Test
        void semSeguroNaoAlteraTotal() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                    TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("120.00"), total);
        }

        @Test
        void seguroBasicoAdiciona25PorDiaria() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0,
                    TipoSeguro.BASICO, false);
            // diarias 240 + seguro 2*25=50
            assertEquals(new BigDecimal("290.00"), total);
        }
    }

    @Nested
    @DisplayName("Cálculo de atraso")
    class Atraso {

        @Test
        void atrasoAte1HoraIsento() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 1,
                    TipoSeguro.SEM_SEGURO, false);
            assertEquals(new BigDecimal("180.00"), total);
        }

        @Test
        void atraso2HorasCobra20PorcentoPorHora() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 2,
                    TipoSeguro.SEM_SEGURO, false);
            // 20% of 180 =36 per hour *2 =72
            assertEquals(new BigDecimal("252.00"), total);
        }

        @Test
        void atraso3HorasCobra20PorcentoPorHora() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 3,
                    TipoSeguro.SEM_SEGURO, false);
            // 36*3=108
            assertEquals(new BigDecimal("288.00"), total);
        }

        @Test
        void atraso4HorasCobraUmaDiariaInteira() {
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 4,
                    TipoSeguro.SEM_SEGURO, false);
            // +180
            assertEquals(new BigDecimal("360.00"), total);
        }
    }

    @Nested
    @DisplayName("Casos integrados")
    class Integrado {

        @Test
        void exemploComplexo() {
            // Categoria SUV, Ouro, 8 diárias, 1200 km, 3h atraso, seguro completo, sem atraso anterior
            BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 8, 1200, 3,
                    TipoSeguro.COMPLETO, false);
            // Diárias brutas: 8*280=2240
            // Desconto duração 10% (8=>10%) =>224
            // After duracao: 2016
            // Fidelidade Ouro 10% (>=5) =>201.60
            // After fidelidade: 1814.40
            // Franquia km: 8*100=800, excedente 400 -> tarifa 1.50 =>600
            // Seguro: 8*45=360
            // Atraso 3h => 20% per hour: 0.20*280=56 per hour *3 =168
            // Total = 1814.40+600+360+168 = 2942.40
            assertEquals(new BigDecimal("2942.40"), total);
        }
    }
}