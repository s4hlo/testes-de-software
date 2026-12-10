package br.com.poquer;

import br.com.poquer.Mao;
import br.com.poquer.ValorCarta;
import br.com.poquer.Naipe;
import br.com.poquer.ClassificacaoMao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemCodigo {

    /* ---------- Construtor - validações de parâmetros ---------- */

    @Test
    @DisplayName("Construtor lança NullPointerException quando lista de valores é nula")
    void construtorValoresNula() {
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    @DisplayName("Construtor lança NullPointerException quando lista de naipes é nula")
    void construtorNaipesNulo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    @DisplayName("Construtor lança NullPointerException quando algum elemento de valores é nulo")
    void construtorValorElementoNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("Construtor lança NullPointerException quando algum elemento de naipes é nulo")
    void construtorNaipeElementoNulo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("Construtor lança IllegalArgumentException quando tamanho das listas é diferente de 5")
    void construtorTamanhoInvalido() {
        List<ValorCarta> valores4 = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> naipes4 = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
        Executable exec1 = () -> new Mao(valores4, naipes4);
        assertThrows(IllegalArgumentException.class, exec1);

        List<ValorCarta> valores6 = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS);
        List<Naipe> naipes6 = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS, Naipe.OUROS);
        Executable exec2 = () -> new Mao(valores6, naipes6);
        assertThrows(IllegalArgumentException.class, exec2);
    }

    @Test
    @DisplayName("Construtor lança IllegalArgumentException quando há carta repetida")
    void construtorCartaRepetida() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    /* ---------- Classificações válidas ---------- */

    @Nested
    @DisplayName("Classificações de mãos válidas")
    class ClassificacoesValidas {

        @Test
        @DisplayName("Sequência real do mesmo naipe (10‑J‑Q‑K‑A)")
        void sequenciaRealMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência do mesmo naipe (A‑2‑3‑4‑5)")
        void sequenciaMesmoNaipeBaixa() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Quadra")
        void quadra() {
            List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        @Test
        @DisplayName("Trinca e par (Full House)")
        void trincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.SEIS, ValorCarta.SEIS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Cinco do mesmo naipe sem sequência")
        void cincoMesmoNaipeSemSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência misturada (9‑10‑J‑Q‑K)")
        void sequenciaMisturada() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        @DisplayName("Trinca sem par")
        void trinca() {
            List<ValorCarta> valores = List.of(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.DOIS, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        @Test
        @DisplayName("Dois pares")
        void doisPares() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.TRES);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        @Test
        @DisplayName("Um par")
        void umPar() {
            List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Carta alta")
        void cartaAlta() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = new Mao(valores, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }
    }

    /* ---------- Casos de sequência que NÃO são válidos ---------- */

    @Test
    @DisplayName("Sequência que inclui rei‑ás‑dois não é reconhecida como sequência")
    void sequenciaQuebradaReiAsDois() {
        List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        // Deve cair em CARTA_ALTA porque não há sequência válida
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    /* ---------- Testes de curto‑circuito nas decisões internas ---------- */

    @Test
    @DisplayName("Mesmo naipe true e sequência alta com ás true → SEQUENCIA_REAL_DO_MESMO_NAIPE")
    void curtoCircuitoSequenciaReal() {
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        // usando nomes curtos para evitar ambiguidade de importação
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    @DisplayName("Mesmo naipe true e sequência alta com ás false → verifica sequência normal")
    void curtoCircuitoSequenciaMesmoNaipe() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    @DisplayName("Maior frequência 4 → QUADRA, mesmo com pares contados")
    void curtoCircuitoQuadraComPares() {
        List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    @DisplayName("Maior frequência 3 sem par → TRINCA")
    void curtoCircuitoTrincaSemPar() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
    }

    @Test
    @DisplayName("Maior frequência 3 com um par → TRINCA_E_PAR")
    void curtoCircuitoTrincaEPar() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.DOIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
    }

    @Test
    @DisplayName("Dois pares detectados corretamente")
    void curtoCircuitoDoisPares() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.DAMA);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }

    @Test
    @DisplayName("Um par detectado corretamente")
    void curtoCircuitoUmPar() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.DAMA, ValorCarta.VALETE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = new Mao(valores, naipes);
        assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
    }
}