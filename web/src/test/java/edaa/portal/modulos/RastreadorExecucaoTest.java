package edaa.portal.modulos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Rastreia exercicios reais numa JVM filha (JDI). */
class RastreadorExecucaoTest {
    private static ExecutorModulos executor;
    private static RastreadorExecucao rastreador;
    private static Catalogo catalogo;

    @BeforeAll
    static void preparar() throws Exception {
        executor = new ExecutorModulos("");
        rastreador = new RastreadorExecucao(executor);
        catalogo = new Catalogo();
    }

    @Test
    void gravaLinhasVariaveisESaidaDoBloomFilter() {
        Rastro r = rastreador.rastrear(catalogo.porChave("aula14").orElseThrow(), 6, List.of());
        assertNull(r.erro(), r.erro());
        assertFalse(r.tempoEsgotado());
        assertTrue(r.passos().size() > 50, "passos: " + r.passos().size());
        assertTrue(r.fontes().containsKey("Main.java"));
        assertTrue(r.fontes().containsKey("BloomFilter.java"), r.fontes().keySet().toString());
        assertTrue(r.passos().stream().anyMatch(p -> p.arquivo().equals("BloomFilter.java")
                && !p.variaveis().isEmpty()), "variaveis no BloomFilter");
        assertTrue(r.passos().stream().anyMatch(p -> p.pilha().size() >= 2), "pilha de chamadas");
        assertNotNull(r.tituloExplicacao());
        // a saida cresce ao longo dos passos e termina igual a execucao normal
        Rastro.Passo ultimo = r.passos().get(r.passos().size() - 1);
        assertTrue(ultimo.saida() > 0 && ultimo.saida() <= r.saida().length(), ultimo.toString());
        String normal = executor.executar(catalogo.porChave("aula14").orElseThrow(), 6, List.of()).saida();
        assertEquals(normal.replace("\r", "").strip(), r.saida().strip());
        // Javadoc dos metodos vira explicacao
        assertTrue(r.docs().values().stream().anyMatch(d -> d != null && !d.isBlank()));
    }

    @Test
    void entradasDoTecladoChegamAoPrograma() {
        Modulo aula2 = catalogo.porChave("aula2").orElseThrow();
        Rastro r = rastreador.rastrear(aula2, 1, List.of("SKU-1004"));
        assertNull(r.erro(), r.erro());
        assertTrue(r.saida().contains("SKU-1004"), r.saida());
    }

    @Test
    void extraiJavadoc() {
        List<String> fonte = List.of(
                "/** Uma pilha. */",
                "class Pilha {",
                "    /**",
                "     * Empilha {@code x} no topo.",
                "     * @param x valor",
                "     */",
                "    @Deprecated",
                "    void push(int x) {",
                "        dados[n++] = x;",
                "    }",
                "}");
        assertEquals("Empilha x no topo.\n• x: valor", RastreadorExecucao.Javadoc.doMetodo(fonte, 9, "push"));
        assertEquals("Uma pilha.", RastreadorExecucao.Javadoc.daClasse(fonte, "Pilha"));
    }
}
