package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    // ---------- validações de argumentos ----------
    @Test
    @DisplayName("Frequência nula lança NullPointerException")
    void frequenciaNula() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("Nota nula em cada posição lança NullPointerException")
    void notaNulaPosicoes() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80))
        );
    }

    @Test
    @DisplayName("Frequência fora do intervalo lança IllegalArgumentException")
    void frequenciaForaDoIntervalo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101))
        );
    }

    @Test
    @DisplayName("Nota fora do intervalo lança IllegalArgumentException")
    void notaForaDoIntervalo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, Float.NaN, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, Float.POSITIVE_INFINITY, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, Float.NEGATIVE_INFINITY, 80))
        );
    }

    // ---------- arredondamento de notas ----------
    @Test
    @DisplayName("Arredondamento para baixo (segunda casa <5)")
    void arredondamentoParaBaixo() {
        // 4.24 -> 4.2
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.24f, 4.24f, 4.24f, 80);
        // média = 4.2, frequência >=75, média entre 3 e 5 => REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Arredondamento para cima (segunda casa >=5)")
    void arredondamentoParaCima() {
        // 4.25 -> 4.3
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.25f, 4.25f, 4.25f, 80);
        // média = 4.3, ainda REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    // ---------- cálculo da média ----------
    @Test
    @DisplayName("Média que arredonda para cima (ex.: 6.666 -> 6.7)")
    void mediaArredondaParaCima() {
        // notas 6.66, 6.66, 6.66 -> cada arredonda 6.7, média 6.7
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(6.66f, 6.66f, 6.66f, 80);
        // média 6.7, frequência >=75, média entre 5 e 7, menor nota 6.7 >=3 => APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Média que arredonda para baixo (ex.: 6.643 -> 6.6)")
    void mediaArredondaParaBaixo() {
        // notas 6.64, 6.64, 6.64 -> cada 6.6, média 6.6
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(6.64f, 6.64f, 6.64f, 80);
        // média 6.6, frequência >=75, menor nota 6.6 >=3 => APRN
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // ---------- regras de negócio ----------
    @Nested
    @DisplayName("Regras de frequência e média")
    class Regras {

        @Test
        @DisplayName("REMF: frequência <75 e média <3")
        void remf() {
            // notas 2.4, 2.4, 2.4 -> cada 2.4, média 2.4
            assertEquals(SituacaoAcademica.REMF,
                    ConsolidacaoParcial.consolidarParcialmente(2.4f, 2.4f, 2.4f, 70));
        }

        @Test
        @DisplayName("REPF: frequência <75 e média >=3")
        void repf() {
            // notas 3.0, 3.0, 3.0 -> média 3.0
            assertEquals(SituacaoAcademica.REPF,
                    ConsolidacaoParcial.consolidarParcialmente(3.0f, 3.0f, 3.0f, 70));
        }

        @Test
        @DisplayName("REP: frequência >=75 e média <3")
        void rep() {
            assertEquals(SituacaoAcademica.REP,
                    ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 80));
        }

        @Test
        @DisplayName("APR: frequência >=75 e média >=7")
        void apr() {
            // notas 7.0, 7.0, 7.0 -> média 7.0
            assertEquals(SituacaoAcademica.APR,
                    ConsolidacaoParcial.consolidarParcialmente(7.0f, 7.0f, 7.0f, 80));
        }

        @Test
        @DisplayName("APRN: frequência >=75, média entre 5 e <7, todas notas >=3")
        void aprn() {
            // notas 5.0, 5.0, 5.0 -> média 5.0, menor nota 5.0
            assertEquals(SituacaoAcademica.APRN,
                    ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("REC por nota menor que 3 apesar da média >=5")
        void recPorNotaBaixa() {
            // notas 5.0, 5.0, 2.9 -> menor nota 2.9 <3
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 2.9f, 80));
        }

        @Test
        @DisplayName("REC por média entre 3 e <5")
        void recMediaIntermediaria() {
            // notas 4.0, 4.0, 4.0 -> média 4.0
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(4.0f, 4.0f, 4.0f, 80));
        }
    }

    // ---------- limites de domínio ----------
    @Nested
    @DisplayName("Testes de limites")
    class Limites {

        @Test
        @DisplayName("Nota limite inferior 0")
        void notaZero() {
            assertEquals(SituacaoAcademica.REMF,
                    ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 70));
        }

        @Test
        @DisplayName("Nota limite superior 10")
        void notaDez() {
            assertEquals(SituacaoAcademica.APR,
                    ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 100));
        }

        @Test
        @DisplayName("Frequência limite inferior 0")
        void freqZero() {
            assertEquals(SituacaoAcademica.REMF,
                    ConsolidacaoParcial.consolidarParcialmente(2.5f, 2.5f, 2.5f, 0));
        }

        @Test
        @DisplayName("Frequência limite superior 100")
        void freqCem() {
            assertEquals(SituacaoAcademica.APR,
                    ConsolidacaoParcial.consolidarParcialmente(9f, 9f, 9f, 100));
        }

        @Test
        @DisplayName("Frequência 74 (insuficiente) e média 3")
        void freq74Media3() {
            assertEquals(SituacaoAcademica.REPF,
                    ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 74));
        }

        @Test
        @DisplayName("Frequência 75 (suficiente) e média 3")
        void freq75Media3() {
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 75));
        }

        @Test
        @DisplayName("Média arredondada exatamente 3.0")
        void mediaExatamente3() {
            // notas 2.95, 3.05, 3.0 -> arredondam 3.0, 3.1, 3.0 => média 3.0
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(2.95f, 3.05f, 3.0f, 80));
        }

        @Test
        @DisplayName("Média arredondada exatamente 5.0")
        void mediaExatamente5() {
            // notas 5.0, 5.0, 5.0
            assertEquals(SituacaoAcademica.APRN,
                    ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Média arredondada exatamente 7.0")
        void mediaExatamente7() {
            // notas 7.0, 7.0, 7.0
            assertEquals(SituacaoAcademica.APR,
                    ConsolidacaoParcial.consolidarParcialmente(7.0f, 7.0f, 7.0f, 80));
        }

        @Test
        @DisplayName("Menor nota arredondada exatamente 3.0")
        void menorNotaExatamente3() {
            // notas 3.0, 4.0, 5.0 -> menor 3.0, média 4.0 => REC (média <5)
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(3.0f, 4.0f, 5.0f, 80));
        }
    }
}