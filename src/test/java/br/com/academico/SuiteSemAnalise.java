package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteSemAnalise {

    // Helper to compute expected media rounding as in implementation
    private static BigDecimal mediaRounded(Float n1, Float n2, Float n3) {
        BigDecimal a = new BigDecimal(n1.toString()).setScale(1, java.math.RoundingMode.HALF_UP);
        BigDecimal b = new BigDecimal(n2.toString()).setScale(1, java.math.RoundingMode.HALF_UP);
        BigDecimal c = new BigDecimal(n3.toString()).setScale(1, java.math.RoundingMode.HALF_UP);
        return a.add(b).add(c).divide(BigDecimal.valueOf(3), 1, java.math.RoundingMode.HALF_UP);
    }

    @Nested
    @DisplayName("Validação de argumentos nulos")
    class NullArguments {

        @Test
        void notasNulasLancamNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
        }

        @Test
        void frequenciaNulaLancaNPE() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        }
    }

    @Nested
    @DisplayName("Validação de domínio")
    class DomainValidation {

        @ParameterizedTest(name = "nota fora do intervalo [{0}]")
        @CsvSource({
                "-0.1,5,5,80",
                "10.1,5,5,80",
                "5,-1,5,80",
                "5,11,5,80",
                "5,5,-0.5,80",
                "5,5,10.5,80"
        })
        void notaForaDoDomínioLançaIllegalArgumentException(Float n1, Float n2, Float n3, Integer freq) {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, freq));
        }

        @Test
        void notaInfinitaLançaIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
        }

        @ParameterizedTest(name = "frequencia fora do intervalo [{0}]")
        @CsvSource({ "-1,5,5,5", "101,5,5,5" })
        void frequenciaForaDoDomínioLançaIllegalArgumentException(Integer freq, Float n1, Float n2, Float n3) {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, freq));
        }
    }

    @Nested
    @DisplayName("Cenários de regra de negócio")
    class BusinessRules {

        @Test
        void remfQuandoFrequenciaAbaixo75EMediaMenorQue3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
            assertEquals(SituacaoAcademica.REMF, result);
        }

        @Test
        void repQuandoFrequenciaAcimaOuIgual75EMediaMenorQue3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 80);
            assertEquals(SituacaoAcademica.REP, result);
        }

        @Test
        void repfQuandoFrequenciaAbaixo75EMediaMaiorOuIgual3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
            assertEquals(SituacaoAcademica.REPF, result);
        }

        @Test
        void aprQuandoFrequenciaAcima75EMediaMaiorOuIgual7() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(8f, 7.5f, 7f, 80);
            assertEquals(SituacaoAcademica.APR, result);
        }

        @Test
        void aprnQuandoMediaEntre5E7EMenorNotaMaiorOuIgual3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(5f, 6f, 7f, 80);
            assertEquals(SituacaoAcademica.APRN, result);
        }

        @Test
        void recQuandoMediaEntre5E7MasAlgumaNotaMenorQue3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 7f, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @Test
        void recQuandoMediaEntre3E5EMediaMaiorOuIgual3() {
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(4f, 3f, 3f, 80);
            assertEquals(SituacaoAcademica.REC, result);
        }

        @ParameterizedTest(name = "media={0} freq={1} => {2}")
        @CsvSource({
                // media < 3, freq <75 -> REMF
                "2.0,70,REMF",
                // media < 3, freq >=75 -> REP
                "2.0,80,REP",
                // media >=3 <5, freq <75 -> REPF
                "3.5,70,REPF",
                // media >=7 -> APR
                "7.2,80,APR",
                // media 5-6.9, todas notas >=3 -> APRN
                "5.5,80,APRN",
                // media 3-4.9, freq >=75 -> REC
                "4.2,80,REC"
        })
        void tabelaDecisao(String mediaStr, int freq, String expected) {
            // Convert mediaStr to three notas que geram essa média arredondada
            // Usaremos notas iguais à média para simplificar
            Float nota = Float.valueOf(mediaStr);
            SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(nota, nota, nota, freq);
            assertEquals(SituacaoAcademica.valueOf(expected), result);
        }
    }
}