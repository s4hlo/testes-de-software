package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    /* ---------- Validação de argumentos ---------- */

    @Test
    @DisplayName("Frequência nula lança NullPointerException")
    void frequenciaNula() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        assertEquals("frequencia", ex.getMessage());
    }

    @Test
    @DisplayName("Nota nula em cada posição lança NullPointerException")
    void notaNulaPosicoes() {
        NullPointerException ex1 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
        assertEquals("nota", ex1.getMessage());

        NullPointerException ex2 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
        assertEquals("nota", ex2.getMessage());

        NullPointerException ex3 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
        assertEquals("nota", ex3.getMessage());
    }

    @Test
    @DisplayName("Frequência fora do intervalo lança IllegalArgumentException")
    void frequenciaForaDoIntervalo() {
        IllegalArgumentException exNeg = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
        assertEquals("Frequência deve estar entre 0 e 100", exNeg.getMessage());

        IllegalArgumentException exSup = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
        assertEquals("Frequência deve estar entre 0 e 100", exSup.getMessage());
    }

    @Test
    @DisplayName("Nota fora do intervalo ou não finita lança IllegalArgumentException")
    void notaInvalida() {
        // negativa
        IllegalArgumentException exNeg = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", exNeg.getMessage());

        // acima de 10
        IllegalArgumentException exSup = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", exSup.getMessage());

        // NaN
        IllegalArgumentException exNaN = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", exNaN.getMessage());

        // infinito positivo
        IllegalArgumentException exInfPos = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", exInfPos.getMessage());

        // infinito negativo
        IllegalArgumentException exInfNeg = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.NEGATIVE_INFINITY, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", exInfNeg.getMessage());
    }

    /* ---------- Arredondamento de notas ---------- */

    @Test
    @DisplayName("Arredondamento para baixo (segunda casa <5)")
    void arredondamentoParaBaixo() {
        // 4.24 -> 4.2
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(4.24f, 4.24f, 4.24f, 80);
        // média = 4.2, frequência >=75, média entre 3 e 5 => REC
        assertEquals(SituacaoAcademica.REC, situ);
    }

    @Test
    @DisplayName("Arredondamento para cima (segunda casa >=5)")
    void arredondamentoParaCima() {
        // 4.25 -> 4.3
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(4.25f, 4.25f, 4.25f, 80);
        // média = 4.3, ainda REC
        assertEquals(SituacaoAcademica.REC, situ);
    }

    /* ---------- Cálculo da média (arredondamento da média) ---------- */

    @Test
    @DisplayName("Média que arredonda para 2.9 (media <3) com frequência insuficiente => REMF")
    void mediaBaixaFrequenciaInsuficiente() {
        // notas 2.9, 2.9, 2.9 -> já arredondadas 2.9, soma 8.7 /3 = 2.9
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 70);
        assertEquals(SituacaoAcademica.REMF, situ);
    }

    @Test
    @DisplayName("Média que arredonda para 2.9 com frequência suficiente => REP")
    void mediaBaixaFrequenciaSuficiente() {
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 80);
        assertEquals(SituacaoAcademica.REP, situ);
    }

    @Test
    @DisplayName("Média que arredonda para 3.0 com frequência insuficiente => REPF")
    void mediaEntre3e5FrequenciaInsuficiente() {
        // notas 3.0, 3.0, 3.0
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(3.0f, 3.0f, 3.0f, 70);
        assertEquals(SituacaoAcademica.REPF, situ);
    }

    @Test
    @DisplayName("Média que arredonda para 6.9 com frequência suficiente e menor nota >=3 => APRN")
    void aprovadaComNotasSuficientes() {
        // notas 7.0, 6.8, 6.9 -> arredondam 7.0, 6.8, 6.9 média 6.9
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(7.0f, 6.8f, 6.9f, 80);
        assertEquals(SituacaoAcademica.APRN, situ);
    }

    @Test
    @DisplayName("Média >=7 com frequência suficiente => APR")
    void aprovacaoPorMediaAlta() {
        // notas 8.0, 8.0, 8.0
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(8.0f, 8.0f, 8.0f, 80);
        assertEquals(SituacaoAcademica.APR, situ);
    }

    @Test
    @DisplayName("Média entre 3 e 5 com frequência suficiente => REC")
    void mediaEntre3e5FrequenciaSuficiente() {
        // notas 4.0, 4.0, 4.0
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(4.0f, 4.0f, 4.0f, 80);
        assertEquals(SituacaoAcademica.REC, situ);
    }

    /* ---------- Limites de frequência ---------- */

    @Test
    @DisplayName("Frequência limite 74 (insuficiente) com média alta => REPF")
    void limiteFrequencia74() {
        // notas 7.0,7.0,7.0 média 7.0
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(7.0f, 7.0f, 7.0f, 74);
        assertEquals(SituacaoAcademica.REPF, situ);
    }

    @Test
    @DisplayName("Frequência limite 75 (suficiente) com média alta => APR")
    void limiteFrequencia75() {
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(7.0f, 7.0f, 7.0f, 75);
        assertEquals(SituacaoAcademica.APR, situ);
    }

    @Test
    @DisplayName("Frequência 0 (insuficiente) e média baixa => REMF")
    void frequenciaZeroMediaBaixa() {
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 0);
        assertEquals(SituacaoAcademica.REMF, situ);
    }

    @Test
    @DisplayName("Frequência 100 (suficiente) e média baixa => REP")
    void frequenciaCemMediaBaixa() {
        SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(2.5f, 2.5f, 2.5f, 100);
        assertEquals(SituacaoAcademica.REP, situ);
    }

    /* ---------- Cobertura de caminhos internos ---------- */

    @Nested
    @DisplayName("Caminhos de arredondamento de notas individuais")
    class ArredondamentoIndividual {

        @Test
        void notaComSegundaCasa4ArredondaParaBaixo() {
            // 5.44 -> 5.4
            SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(5.44f, 5.44f, 5.44f, 80);
            // média 5.4, menor nota 5.4 >=3, média >=5 => APRN
            assertEquals(SituacaoAcademica.APRN, situ);
        }

        @Test
        void notaComSegundaCasa5ArredondaParaCima() {
            // 5.45 -> 5.5
            SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(5.45f, 5.45f, 5.45f, 80);
            // média 5.5 => APRN
            assertEquals(SituacaoAcademica.APRN, situ);
        }
    }

    @Nested
    @DisplayName("Cálculo da média com arredondamento da divisão")
    class MediaDivisaoArredondamento {

        @Test
        void mediaArredondaParaCima() {
            // soma 10.0 + 10.0 + 9.9 = 29.9 -> 29.9/3 = 9.966... -> 10.0 após HALF_UP
            SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 9.9f, 80);
            assertEquals(SituacaoAcademica.APR, situ);
        }

        @Test
        void mediaArredondaParaBaixo() {
            // soma 5.0 + 5.0 + 4.9 = 14.9 -> 14.9/3 = 4.966... -> 5.0 after HALF_UP (border)
            SituacaoAcademica situ = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 4.9f, 80);
            // média 5.0, menor nota 4.9 arredonda 4.9 -> <3? no, mas menor nota <3? no, porém menor nota <3? false, so APRN? need menorNota>=3 true, so APRN
            assertEquals(SituacaoAcademica.APRN, situ);
        }
    }
}