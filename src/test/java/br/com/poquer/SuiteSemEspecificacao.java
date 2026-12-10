package br.com.poquer;

import br.com.poquer.ClassificacaoMao;
import br.com.poquer.Mao;
import br.com.poquer.Naipe;
import br.com.poquer.ValorCarta;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    // ---------- Helper ----------
    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    // ---------- Constructor Tests ----------
    @Nested
    @DisplayName("Construtor")
    class Construtor {

        @Test
        void listaValoresNulaLancaNullPointerException() {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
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
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void tamanhoInvalidoNaipesLancaIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void cartaRepetidaLancaIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void construtorAceitaMaoValida() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertDoesNotThrow(() -> criarMao(valores, naipes));
        }
    }

    // ---------- Classification Tests ----------
    @Nested
    @DisplayName("Classificação")
    class Classificacao {

        // Sequência Real do Mesmo Naipe (Royal Flush)
        @Test
        void sequenciaRealDoMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        // Sequência do Mesmo Naipe (Straight Flush) - baixa
        @Test
        void sequenciaDoMesmoNaipeBaixa() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        // Sequência do Mesmo Naipe (Straight Flush) - normal
        @Test
        void sequenciaDoMesmoNaipeNormal() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        // Quadra (Four of a Kind)
        @Test
        void quadra() {
            List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        // Trinca e Par (Full House)
        @Test
        void trincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.NOVE);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        // Cinco do Mesmo Naipe (Flush) sem sequência
        @Test
        void flushSemSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }

        // Sequência (Straight) com naipes mistos
        @Test
        void sequenciaComNaipesMistos() {
            List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        // Sequência alta com ás (Straight) sem mesmo naipe
        @Test
        void sequenciaAltaComAsSemMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        // Trinca (Three of a Kind) sem par
        @Test
        void trinca() {
            List<ValorCarta> valores = List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        // Dois Pares (Two Pair)
        @Test
        void doisPares() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.DOIS, ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        // Um Par (One Pair)
        @Test
        void umPar() {
            List<ValorCarta> valores = List.of(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.OITO, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        // Carta Alta (High Card)
        @Test
        void cartaAlta() {
            List<ValorCarta> valoresCorretos = List.of(ValorCarta.DOIS, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.VALETE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valoresCorretos, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }

        // Sequência baixa com ás (A-2-3-4-5) sem mesmo naipe
        @Test
        void sequenciaBaixaComAsSemMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        // Não sequência quando ás está no meio
        @Test
        void naoSequenciaComAsNoMeio() {
            List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }
    }
}