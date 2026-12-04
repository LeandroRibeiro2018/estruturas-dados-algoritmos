package edaa.portal.modulos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Roda os modulos reais do repositorio (precisa de JDK, como o portal). */
class ExecutorModulosTest {
    private static ExecutorModulos executor;
    private static Catalogo catalogo;

    @BeforeAll
    static void preparar() throws Exception {
        executor = new ExecutorModulos("");
        catalogo = new Catalogo();
    }

    private static Modulo modulo(String chave) {
        return catalogo.porChave(chave).orElseThrow();
    }

    @Test
    void todosOsModulosCompilamETemMenu() {
        for (Modulo m : catalogo.todos()) {
            ExecutorModulos.Menu menu = executor.menu(m);
            assertNotNull(menu.titulo(), m.chave());
            assertFalse(menu.itens().isEmpty(), m.chave());
        }
        assertEquals(9, executor.menu(modulo("aula14")).itens().size());
    }

    @Test
    void separaExplicacaoEBlocos() {
        Execucao e = executor.executar(modulo("aula14"), 6, List.of());
        assertNull(e.erro());
        assertTrue(e.tituloExplicacao().startsWith("6) Bloom filter"), e.tituloExplicacao());
        assertTrue(e.blocos().stream().anyMatch(b -> b.texto().contains("-> 9 de 16")));
        assertTrue(e.blocos().stream().anyMatch(b -> "b) Consultas".equals(b.titulo())));
    }

    @Test
    void entradasAparecemNaSaidaComoSeFossemDigitadas() {
        Execucao e = executor.executar(modulo("aula1"), 2, List.of("95", "10"));
        assertTrue(e.saida().contains("Quantidade de registros: 95"), e.saida());
        assertTrue(e.saida().contains("Paginas necessarias: 10"), e.saida());
        assertFalse(e.faltouEntrada());
    }

    @Test
    void entradasPadraoDoCatalogoFuncionam() {
        for (Modulo m : catalogo.todos()) {
            m.entradasPadrao().forEach((opcao, texto) -> {
                Execucao e = executor.executar(m, opcao, List.of(texto.split("\n")));
                assertFalse(e.faltouEntrada(), m.chave() + " opcao " + opcao + ":\n" + e.saida());
                assertNull(e.erro(), m.chave() + " opcao " + opcao);
            });
        }
    }

    @Test
    void avisaQuandoFaltaEntrada() {
        Execucao e = executor.executar(modulo("aula1"), 2, List.of("95"));
        assertTrue(e.faltouEntrada());
    }
}
