package edaa.portal.modulos;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * System.in simulado: entrega UMA linha por leitura e, no momento em que o
 * programa a consome, escreve a linha na saida — assim a pagina mostra
 * "Quantidade: 120" como se a pessoa tivesse digitado.
 *
 * Funciona porque o Scanner (via InputStreamReader) so le de novo quando
 * precisa de mais texto e available() devolve 0.
 */
final class EntradaEcoada extends InputStream {
    private final Deque<String> linhas;
    private final PrintStream eco;
    private byte[] atual;
    private int pos;

    EntradaEcoada(List<String> linhas, PrintStream eco) {
        this.linhas = new ArrayDeque<>(linhas);
        this.eco = eco;
    }

    @Override
    public int read() {
        if (!temBytes()) {
            return -1;
        }
        return atual[pos++] & 0xff;
    }

    @Override
    public int read(byte[] b, int off, int len) {
        if (len == 0) {
            return 0;
        }
        if (!temBytes()) {
            return -1;
        }
        int n = Math.min(len, atual.length - pos);
        System.arraycopy(atual, pos, b, off, n);
        pos += n;
        return n;
    }

    private boolean temBytes() {
        if (atual != null && pos < atual.length) {
            return true;
        }
        String linha = linhas.poll();
        if (linha == null) {
            return false;
        }
        eco.println(linha);
        atual = (linha + "\n").getBytes(StandardCharsets.UTF_8);
        pos = 0;
        return true;
    }
}
