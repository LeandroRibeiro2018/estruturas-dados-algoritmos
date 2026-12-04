/**
 * Bloom filter didatico (Questao 6): as posicoes de cada chave ja vem dadas
 * pelas funcoes hash do enunciado. A variante com contadores (counting
 * Bloom filter) permite remocao.
 */
public class BloomFilter {
    private final int[] contadores;
    private final boolean contando;

    public BloomFilter(int m, boolean contando) {
        this.contadores = new int[m];
        this.contando = contando;
    }

    public void inserir(int... posicoes) {
        for (int p : posicoes) {
            contadores[p] = contando ? contadores[p] + 1 : 1;
        }
    }

    public void remover(int... posicoes) {
        if (!contando) {
            throw new UnsupportedOperationException("Bloom filter tradicional nao permite remocao");
        }
        for (int p : posicoes) {
            contadores[p]--;
        }
    }

    /** true = "talvez esteja"; false = "certamente nao esta". */
    public boolean consultar(int... posicoes) {
        for (int p : posicoes) {
            if (contadores[p] == 0) {
                return false;
            }
        }
        return true;
    }

    public int bitsLigados() {
        int c = 0;
        for (int x : contadores) {
            if (x > 0) {
                c++;
            }
        }
        return c;
    }

    public int tamanho() {
        return contadores.length;
    }

    public String vetor() {
        StringBuilder pos = new StringBuilder("posicao: ");
        StringBuilder val = new StringBuilder(contando ? "contador:" : "bit:     ");
        for (int i = 0; i < contadores.length; i++) {
            pos.append(String.format("%3d", i));
            val.append(String.format("%3d", contando ? contadores[i] : (contadores[i] > 0 ? 1 : 0)));
        }
        return pos + "\n" + val;
    }
}
