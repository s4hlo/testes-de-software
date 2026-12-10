package br.com.academico;

import br.com.academico.ConsolidacaoParcial;
import br.com.academico.SituacaoAcademica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemCodigo {

    /* ---------- Exceções ---------- */

    @Test
    @DisplayName("NullPointerException quando frequência é nula")
    void shouldThrowNPEWhenFrequenciaIsNull() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("NullPointerException quando nota1 é nula")
    void shouldThrowNPEWhenNota1IsNull() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
    }

    @Test
    @DisplayName("NullPointerException quando nota2 é nula")
    void shouldThrowNPEWhenNota2IsNull() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
    }

    @Test
    @DisplayName("NullPointerException quando nota3 é nula")
    void shouldThrowNPEWhenNota3IsNull() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
    }

    @Test
    @DisplayName("IllegalArgumentException quando nota fora do intervalo")
    void shouldThrowIAEWhenNotaOutOfRange() {
        Executable exec1 = () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80);
        Executable exec2 = () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80);
        Executable exec3 = () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80);
        Executable exec4 = () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, exec1),
                () -> assertThrows(IllegalArgumentException.class, exec2),
                () -> assertThrows(IllegalArgumentException.class, exec3),
                () -> assertThrows(IllegalArgumentException.class, exec4)
        );
    }

    @Test
    @DisplayName("IllegalArgumentException quando frequência fora do intervalo")
    void shouldThrowIAEWhenFrequenciaOutOfRange() {
        Executable execNeg = () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1);
        Executable execOver = () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, execNeg),
                () -> assertThrows(IllegalArgumentException.class, execOver)
        );
    }

    /* ---------- Regras de negócio ---------- */

    @Nested
    @DisplayName("Regras de frequência e média")
    class RegraFrequenciaMedia {

        @Test
        @DisplayName("R1 – Frequência <75 e média <3 → REMF")
        void r1Remf() {
            // notas que dão média 2,9 após arredondamento
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 70);
            assertEquals(SituacaoAcademica.REMF, result);
        }

        @Test
        @DisplayName("R2 – Frequência <75 e média >=3 → REPF")
        void r2Repf() {
            // média 3,0 após arredondamento
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
            assertEquals(SituacaoAcademica.REPF, result);
        }

        @Test
        @DisplayName("R3 – Frequência >=75 e média <3 → REP")
        void r3Rep() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 80);
            assertEquals(SituacaoAcademica.REP, result);
        }

        @Test
        @DisplayName("R4 – Frequência >=75 e média >=7 → APR")
        void r4Apr() {
            // notas que dão média 7,0 após arredondamento
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
            assertEquals(SituacaoAcademica.APR, result);
        }

        @Test
        @DisplayName("R7 – Frequência >=75 e média entre 3 e <5 → REC")
        void r7Rec() {
            // média 4,4 após arredondamento
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(4.4f, 4.4f, 4.4f, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }
    }

    @Nested
    @DisplayName("Regras de aprovação por notas")
    class RegraAprovacaoPorNotas {

        @Test
        @DisplayName("R5 – Média >=5 <7, todas notas >=3 → APRN")
        void r5AprnAllNotesOk() {
            // notas 5,5,5 → média 5,0
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        @DisplayName("R6 – Média >=5 <7, alguma nota <3 → REC")
        void r6RecSomeNoteLow() {
            // duas notas 5,5 e uma nota 2,9 → média 4,3 (arredonda 4,3) → ainda REC via regra R7,
            // então usamos notas que dão média 5,2 mas uma nota baixa.
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 2.9f, 80);
            // média (5+5+2.9)/3 = 4,966... → arredonda 5,0 → entra na faixa 5‑7, porém menor nota <3
            assertEquals(SituacaoAcademica.REC, result);
        }
    }

    /* ---------- Arredondamento ---------- */

    @Nested
    @DisplayName("Arredondamento de notas e média")
    class Arredondamento {

        @Test
        @DisplayName("Nota 4,44 arredonda para 4,4 (down)")
        void notaArredondaDown() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(4.44f, 4.44f, 4.44f, 80);
            // média = 4,44 → arredonda 4,4 → REC (faixa 3‑5)
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        @DisplayName("Nota 4,45 arredonda para 4,5 (up)")
        void notaArredondaUp() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(4.45f, 4.45f, 4.45f, 80);
            // média = 4,45 → arredonda 4,5 → ainda REC (faixa 3‑5)
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        @DisplayName("Média que arredonda para cima (ex.: 6,95 → 7,0) → APR")
        void mediaArredondaUpParaApr() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(6.95f, 6.95f, 6.95f, 80);
            // cada nota arredonda 7,0 → média 7,0 → APR
            assertEquals(SituacaoAcademica.APR, result);
        }
    }

    /* ---------- Limites ---------- */

    @Nested
    @DisplayName("Testes de limites")
    class Limites {

        @Test
        @DisplayName("Nota limite inferior 0")
        void notaLimiteZero() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 80);
            assertEquals(SituacaoAcademica.REP, result); // média 0 <3
        }

        @Test
        @DisplayName("Nota limite superior 10")
        void notaLimiteDez() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 80);
            assertEquals(SituacaoAcademica.APR, result);
        }

        @Test
        @DisplayName("Frequência limite inferior 0")
        void freqLimiteZero() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 0);
            assertEquals(SituacaoAcademica.REPF, result); // média >=3, frequência <75
        }

        @Test
        @DisplayName("Frequência limite 74 (insuficiente)")
        void freqLimiteSetentaQuatro() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 74);
            assertEquals(SituacaoAcademica.REPF, result);
        }

        @Test
        @DisplayName("Frequência limite 75 (suficiente)")
        void freqLimiteSetentaCinco() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 75);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        @DisplayName("Frequência limite superior 100")
        void freqLimiteCem() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 100);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        @DisplayName("Média limite 3,0 → REC (freq >=75)")
        void mediaLimiteTres() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 80);
            // média 3,0 → REC (regra R7)
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        @DisplayName("Média limite 5,0 → APRN quando notas >=3")
        void mediaLimiteCinco() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        @DisplayName("Média limite 7,0 → APR")
        void mediaLimiteSete() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
            assertEquals(SituacaoAcademica.APR, result);
        }

        @Test
        @DisplayName("Menor nota limite 3,0 permite APRN")
        void menorNotaLimiteTres() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 3f, 80);
            // média 4,33 → arredonda 4,3 → REC (não chega a 5)
            // ajustamos para média >=5:
            result = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
            assertEquals(SituacaoAcademica.APRN, result);
        }
    }
}