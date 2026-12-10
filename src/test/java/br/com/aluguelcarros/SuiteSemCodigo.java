package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    /* ---------- validações de argumentos ---------- */

    @Test
    @DisplayName("NPE quando categoria é nula")
    void deveLancarNPE_QuandoCategoriaNula() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO,
                        false));
    }

    @Test
    @DisplayName("NPE quando nível do cliente é nulo")
    void deveLancarNPE_QuandoNivelNulo() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("NPE quando tipo de seguro é nulo")
    void deveLancarNPE_QuandoSeguroNulo() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0,
                        0, null, false));
    }

    @Test
    @DisplayName("IllegalArgumentException quando número de diárias <= 0")
    void deveLancarIAE_QuandoDiariasInvalidas() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("IllegalArgumentException quando quilometragem negativa")
    void deveLancarIAE_QuandoQuilometragemNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                        -10, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("IllegalArgumentException quando horas de atraso negativas")
    void deveLancarIAE_QuandoAtrasoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                        0, -1, TipoSeguro.SEM_SEGURO, false));
    }

    /* ---------- cálculo de diárias e descontos ---------- */

    @Test
    @DisplayName("Sem desconto por duração (1 diária, econômico)")
    void deveCalcularSemDescontoDuracao() {
        BigDecimal esperado = new BigDecimal("120.00"); // 1*120
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Desconto de 5% (3 diárias, intermediário)")
    void deveAplicarDesconto5PorCento() {
        // 3 * 180 = 540 ; 5% = 27 ; 540-27 = 513
        BigDecimal esperado = new BigDecimal("513.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.COMUM, 3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Desconto de 10% (7 diárias, SUV)")
    void deveAplicarDesconto10PorCento() {
        // 7 * 280 = 1960 ; 10% = 196 ; 1960-196 = 1764
        BigDecimal esperado = new BigDecimal("1764.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.COMUM, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Desconto de 15% (15 diárias, econômico)")
    void deveAplicarDesconto15PorCento() {
        // 15 * 120 = 1800 ; 15% = 270 ; 1800-270 = 1530
        BigDecimal esperado = new BigDecimal("1530.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    /* ---------- fidelidade ---------- */

    @Test
    @DisplayName("Fidelidade PRATA 5% a partir de 7 diárias")
    void deveAplicarFidelidadePrata() {
        // Intermediário 7 diárias: bruto 1260, desconto 10% => 1134
        // Fidelidade 5% sobre 1134 => 1077.30
        BigDecimal esperado = new BigDecimal("1077.30");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Fidelidade PRATA não aplicada abaixo de 7 diárias")
    void fidelidadePrataInaplicavel() {
        // 6 diárias intermediário: 6*180=1080, desconto 5% => 1026, sem fidelidade
        BigDecimal esperado = new BigDecimal("1026.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.PRATA, 6, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Fidelidade PRATA anulada por atraso anterior")
    void fidelidadePrataComAtrasoAnterior() {
        // 7 diárias intermediário, mesmo cálculo sem fidelidade
        BigDecimal esperado = new BigDecimal("1134.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Fidelidade OURO 10% a partir de 5 diárias")
    void deveAplicarFidelidadeOuro() {
        // SUV 5 diárias: bruto 1400, desconto 5% (5≤diárias≤6) => 1330
        // Fidelidade 10% sobre 1330 => 1197.00
        BigDecimal esperado = new BigDecimal("1197.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Fidelidade OURO não aplicada abaixo de 5 diárias")
    void fidelidadeOuroInaplicavel() {
        // 4 diárias SUV: bruto 1120, desconto 5% => 1064
        BigDecimal esperado = new BigDecimal("1064.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.OURO, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Fidelidade OURO anulada por atraso anterior")
    void fidelidadeOuroComAtrasoAnterior() {
        // 5 diárias SUV, sem fidelidade
        BigDecimal esperado = new BigDecimal("1330.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(esperado, resultado);
    }

    /* ---------- quilometragem excedente ---------- */

    @Test
    @DisplayName("Excedente até 100 km (tarifa 0,80)")
    void excedenteAte100km() {
        // 2 diárias econômico: franquia 200 km, usar 250 km => excedente 50 km
        // tarifa 0,80 => 40,00
        // diárias sem desconto: 2*120=240
        BigDecimal esperado = new BigDecimal("280.00"); // 240+40
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 2, 250, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Excedente 101-300 km (tarifa 1,00)")
    void excedente101a300km() {
        // 1 diária SUV: franquia 100 km, usar 250 km => excedente 150 km
        // tarifa 1,00 => 150,00
        // diária 280
        BigDecimal esperado = new BigDecimal("430.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.COMUM, 1, 250, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Excedente >300 km (tarifa 1,50)")
    void excedenteAcima300km() {
        // 1 diária econômico: franquia 100 km, usar 500 km => excedente 400 km
        // tarifa 1,50 => 600,00
        // diária 120
        BigDecimal esperado = new BigDecimal("720.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 1, 500, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    /* ---------- seguro ---------- */

    @Test
    @DisplayName("Seguro completo por diária")
    void seguroCompleto() {
        // 2 diárias SUV sem descontos: 2*280=560
        // seguro 45*2=90
        BigDecimal esperado = new BigDecimal("650.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.COMUM, 2, 0, 0, TipoSeguro.COMPLETO, false);
        assertEquals(esperado, resultado);
    }

    /* ---------- atraso ---------- */

    @Test
    @DisplayName("Atraso 0-1 hora isento")
    void atrasoIsento() {
        // 1 diária econômico: 120
        BigDecimal esperado = new BigDecimal("120.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Atraso 2-3 horas 20% da diária por hora")
    void atraso20PorHora() {
        // 1 diária SUV: 280
        // atraso 3h => 3 * 20% * 280 = 168
        BigDecimal esperado = new BigDecimal("448.00"); // 280+168
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Atraso >=4 horas cobra diária inteira")
    void atrasoDiariaInteira() {
        // 2 diárias econômico: 240
        // atraso 4h => +120
        BigDecimal esperado = new BigDecimal("360.00");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM, 2, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, resultado);
    }

    /* ---------- cenário completo (todos os componentes diferentes de zero) */

    @Test
    @DisplayName("Cálculo completo com todos os componentes")
    void calculoCompleto() {
        // Categoria: INTERMEDIARIO (180)
        // Diárias: 7 -> bruto 1260
        // Desconto duração 10% -> 1134
        // Fidelidade PRATA 5% -> 1077.30
        // Quilometragem: 7 diárias => franquia 700 km, usar 850 km => excedente 150 km -> tarifa 1,00 => 150.00
        // Seguro BASICO: 25*7 = 175
        // Atraso 3h -> 3 * 20% * 180 = 108
        // Total = 1077.30 + 150.00 + 175.00 + 108.00 = 1510.30
        BigDecimal esperado = new BigDecimal("1510.30");
        BigDecimal resultado = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.PRATA, 7, 850, 3, TipoSeguro.BASICO, false);
        assertEquals(esperado, resultado);
    }

    /* ---------- cobertura de caminhos de decisão internos ---------- */

    @Nested
    @DisplayName("Cobertura de decisões internas")
    class DecisoesInternas {

        @Test
        void caminhoCategoriaEconomico() {
            BigDecimal esperado = new BigDecimal("120.00");
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void caminhoCategoriaIntermediario() {
            BigDecimal esperado = new BigDecimal("180.00");
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void caminhoCategoriaSUV() {
            BigDecimal esperado = new BigDecimal("280.00");
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                    NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void descontoDuracaoZero() {
            BigDecimal esperado = new BigDecimal("240.00"); // 2*120
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 2, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void descontoDuracao5() {
            // 3 diárias econômico: 360 -5% = 342
            BigDecimal esperado = new BigDecimal("342.00");
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO,
                    NivelCliente.COMUM, 3, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }

        @Test
        void descontoDuracao10() {
            // 8 diárias SUV: 8*280=2240 -10% = 2016
            BigDecimal esperado = new BigDecimal("2016.00");
            assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV,
                    NivelCliente.COMUM, 8, 0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }
}