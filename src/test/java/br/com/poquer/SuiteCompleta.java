package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    /* ---------- Helper to build a hand ---------- */
    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    /* ---------- Constructor validation ---------- */
    @Nested
    @DisplayName("Construtor")
    class Construtor {

        @Test
        void listaValoresNulaLancaNullPointerException() {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
        }

        @Test
        void listaNaipesNulaLancaNullPointerException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            assertThrows(NullPointerException.class, () -> new Mao(valores, null));
        }

        @Test
        void tamanhoInvalidoValoresLancaIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void tamanhoInvalidoNaipesLancaIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void cartaRepetidaLancaIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.OUROS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }
    }

    /* ---------- Classificação de mãos ---------- */
    @Nested
    @DisplayName("Classificação")
    class Classificacao {

        /* 1. Sequência Real do Mesmo Naipe (10 J Q K A) */
        @Test
        void sequenciaRealDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
        }

        /* 2. Sequência do Mesmo Naipe (ex.: 9‑10‑J‑Q‑K) */
        @Test
        void sequenciaDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
        }

        /* 2b. Sequência baixa A‑2‑3‑4‑5 do mesmo naipe */
        @Test
        void sequenciaBaixaMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
        }

        /* 3. Quadra */
        @Test
        void quadra() {
            List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.QUADRA, criarMao(valores, naipes).classificar());
        }

        /* 4. Trinca e Par (Full House) */
        @Test
        void trincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.VALETE, ValorCarta.VALETE);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, criarMao(valores, naipes).classificar());
        }

        /* 5. Cinco do mesmo naipe sem sequência */
        @Test
        void cincoDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
        }

        /* 6. Sequência misturada (ex.: 2‑3‑4‑5‑6) */
        @Test
        void sequenciaMista() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.SEQUENCIA, criarMao(valores, naipes).classificar());
        }

        /* 6b. Sequência alta A‑10‑J‑Q‑K misturada */
        @Test
        void sequenciaAltaMista() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.SEQUENCIA, criarMao(valores, naipes).classificar());
        }

        /* 7. Trinca sem par */
        @Test
        void trinca() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.DOIS, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.TRINCA, criarMao(valores, naipes).classificar());
        }

        /* 8. Dois pares */
        @Test
        void doisPares() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.DOIS_PARES, criarMao(valores, naipes).classificar());
        }

        /* 9. Um par */
        @Test
        void umPar() {
            List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.UM_PAR, criarMao(valores, naipes).classificar());
        }

        /* 10. Carta alta */
        @Test
        void cartaAlta() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.CARTA_ALTA, criarMao(valores, naipes).classificar());
        }

        /* ---------- Casos de borda para sequências ---------- */
        @Test
        void sequenciaComAsNoMeioNaoEhSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.CARTA_ALTA, criarMao(valores, naipes).classificar());
        }

        @Test
        void sequenciaComDistanciaMaiorQueQuatroNaoEhSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.NOVE);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.CARTA_ALTA, criarMao(valores, naipes).classificar());
        }

        /* ---------- Verificação de curto-circuito ---------- */
        @Test
        void curtoCircuitoSequenciaAltaComAsSomenteQuandoMesmoNaipe() {
            // mesmo naipe = false, mas valores formam sequência alta; deve cair em SEQUENCIA, não em SEQUENCIA_REAL_DO_MESMO_NAIPE
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.OUROS);
            assertEquals(ClassificacaoMao.SEQUENCIA, criarMao(valores, naipes).classificar());
        }

        @Test
        void curtoCircuitoMesmaNaipeSemSequenciaNaoAtingeSequenciaDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.SEIS);
            List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
        }

        @Test
        void curtoCircuitoQuadraPrioridadeSobreTrincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertEquals(ClassificacaoMao.QUADRA, criarMao(valores, naipes).classificar());
        }
    }
}