package edaa.portal.lab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Confere os laboratorios contra os resultados da lista da Aula 14. */
class LabsTest {

    @Test
    void bloomNuncaTemFalsoNegativo() {
        List<String> chaves = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            chaves.add("chave-" + i);
        }
        for (String c : chaves) {
            BloomLab.Resultado r = BloomLab.calcular(64, 3, chaves, c, false);
            assertTrue(r.talvez(), c);
            assertEquals("Verdadeiro positivo", r.classificacao());
        }
    }

    @Test
    void bloomCacaUmFalsoPositivoVerdadeiro() {
        BloomLab.Resultado r = BloomLab.calcular(16, 3, BloomLab.EXEMPLO, null, true);
        assertEquals("Falso positivo", r.classificacao());
        assertFalse(BloomLab.EXEMPLO.contains(r.consulta()));
    }

    @Test
    void bloomDimensionamentoDaQuestao6() {
        BloomLab.Dimensionamento d = BloomLab.dimensionar(10_000_000, 0.01);
        assertEquals(7, d.k());
        assertEquals("95.850.584", d.bits());
    }

    @Test
    void countMinNuncaSubestima() {
        List<String> fluxo = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            fluxo.add("k" + (i % 37) * (i % 5));
        }
        CountMinLab.Resultado r = CountMinLab.calcular(5, 3, fluxo, "nunca-apareceu");
        r.estimativas().forEach(e -> assertTrue(e.estimada() >= e.real(), e.chave()));
        assertEquals(0, r.consulta().real());
        assertEquals(300, r.total());
    }

    @Test
    void countMinReproduzAQuestao7() {
        List<String> fluxo = List.of("X X X X X X Y Y Y Z Z W".split(" "));
        CountMinLab.Resultado r = CountMinLab.calcular(5, 3, fluxo, "V");
        assertEquals(List.of(8, 0, 3, 0, 1), r.linhas().get(0).celulas().stream().map(CountMinLab.Celula::valor).toList());
        assertEquals(List.of(0, 3, 0, 9, 0), r.linhas().get(1).celulas().stream().map(CountMinLab.Celula::valor).toList());
        assertEquals(List.of(0, 0, 7, 0, 5), r.linhas().get(2).celulas().stream().map(CountMinLab.Celula::valor).toList());
        assertEquals(7, r.estimativas().get(0).estimada()); // X
        assertEquals(3, r.consulta().estimada()); // V nunca apareceu
    }

    @Test
    void popularComOsSorteiosDaQuestao2() {
        List<String> janela = List.of(PopularLab.JANELA_Q2.split(" "));
        PopularLab.Resultado r = PopularLab.calcular(janela, List.of(3, 11, 6, 2), 3, 1);
        assertEquals("C2", r.popular());
        assertEquals(3, r.lasVegas().size());
        assertEquals("C2", r.lvResultado());
    }

    @Test
    void popularSemContaPopularNaoTermina() {
        List<String> janela = List.of("A B C D E F G H I J".split(" "));
        PopularLab.Resultado r = PopularLab.calcular(janela, List.of(), 5, 1);
        assertNull(r.popular());
        assertTrue(r.lvInterrompido());
        assertNull(r.mcResultado());
    }

    @Test
    void kargerReproduzAsDuasSequenciasDaQuestao5() {
        KargerLab.Resultado a = KargerLab.calcular("laranja", List.of("A-B", "C-D", "A-C", "E-F", "G-H", "E-G"),
                false, false, false, 1);
        assertTrue(a.terminou());
        assertEquals(2, a.minimo());
        assertEquals(2, a.corte());
        assertEquals(List.of(13, 12, 8, 7, 6, 2), a.passos().stream().map(KargerLab.Passo::restantes).toList());

        KargerLab.Resultado b = KargerLab.calcular("laranja", List.of("A-B", "D-E", "C-F", "A-C", "E-G", "G-H"),
                false, false, false, 1);
        assertEquals(6, b.corte());
    }

    @Test
    void kargerAleatorioSempreDevolveUmCorteValido() {
        for (long s = 0; s < 50; s++) {
            KargerLab.Resultado r = KargerLab.calcular("tres", List.of(), false, true, false, s);
            assertTrue(r.terminou());
            assertTrue(r.corte() >= r.minimo());
        }
    }

    @Test
    void fermatNosCasosDaQuestao4() {
        assertEquals(BigInteger.valueOf(16), FermatLab.calcular(221, 2, 1, 1).valor());
        FermatLab.Resultado mentirosa = FermatLab.calcular(221, 21, 1, 1);
        assertTrue(mentirosa.passa());
        assertFalse(mentirosa.primo());
        assertEquals(BigInteger.valueOf(56), FermatLab.calcular(341, 3, 1, 1).valor());
        FermatLab.Resultado c = FermatLab.calcular(561, 5, 1, 1);
        assertTrue(c.carmichael());
        assertEquals(318L, c.mentirosas());
        assertTrue(FermatLab.calcular(7919, 2, 5, 1).primo());
    }

    @Test
    void quickSortPivoFixoNoPiorCasoComEntradaCrescente() {
        QuickSortLab.Resultado r = QuickSortLab.calcular(1000, "crescente", 1);
        assertEquals(r.pior(), r.fixo());
        assertTrue(r.aleatMedia() < r.pior() / 10);
    }

    @Test
    void hyperLogLogDentroDeQuatroErrosPadrao() {
        HyperLogLogLab.Resultado r = HyperLogLogLab.calcular(10, 50_000, 2, 7);
        r.ensaios().forEach(e -> assertTrue(Math.abs(e.erroRel()) < 4 * 1.04 / 32, e.erro()));
    }
}
