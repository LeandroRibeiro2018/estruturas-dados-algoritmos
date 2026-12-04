import java.util.Random;

/**
 * Quick Sort com particao de Lomuto (m-1 comparacoes para m elementos).
 * Pivo fixo (ultimo elemento) x particionaAleatorizado (pivo sorteado
 * uniformemente e trocado com o ultimo antes de particionar).
 * Questao 3.
 */
public class QuickSortAleatorizado {
    private final Random rnd;
    private long comparacoes;
    private boolean sempreExtremo;

    public QuickSortAleatorizado(Random rnd) {
        this.rnd = rnd;
    }

    public long comparacoes() {
        return comparacoes;
    }

    /** Verdadeiro se, em todo subvetor com 2+ elementos, o pivo foi o menor ou o maior. */
    public boolean sempreExtremo() {
        return sempreExtremo;
    }

    public void ordenarPivoFixo(int[] a) {
        comparacoes = 0;
        sempreExtremo = true;
        quick(a, 0, a.length - 1, false);
    }

    public void ordenarAleatorizado(int[] a) {
        comparacoes = 0;
        sempreExtremo = true;
        quick(a, 0, a.length - 1, true);
    }

    private void quick(int[] a, int p, int r, boolean aleatorio) {
        if (p < r) {
            int q = aleatorio ? particionaAleatorizado(a, p, r) : particiona(a, p, r);
            if (q != p && q != r) {
                sempreExtremo = false;
            }
            quick(a, p, q - 1, aleatorio);
            quick(a, q + 1, r, aleatorio);
        }
    }

    private int particionaAleatorizado(int[] a, int p, int r) {
        int i = p + rnd.nextInt(r - p + 1);
        troca(a, i, r);
        return particiona(a, p, r);
    }

    private int particiona(int[] a, int p, int r) {
        int x = a[r];
        int i = p - 1;
        for (int j = p; j < r; j++) {
            comparacoes++;
            if (a[j] <= x) {
                troca(a, ++i, j);
            }
        }
        troca(a, i + 1, r);
        return i + 1;
    }

    private static void troca(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    /**
     * Numero esperado EXATO de comparacoes:
     * C(0) = C(1) = 0;  C(n) = (n-1) + (2/n) * soma_{k=0}^{n-1} C(k).
     */
    public static Fracao[] esperado(int nMax) {
        Fracao[] c = new Fracao[nMax + 1];
        c[0] = Fracao.de(0);
        if (nMax >= 1) {
            c[1] = Fracao.de(0);
        }
        Fracao soma = Fracao.de(0);
        for (int n = 2; n <= nMax; n++) {
            soma = soma.mais(c[n - 1]);
            c[n] = Fracao.de(n - 1).mais(new Fracao(2, n).vezes(soma));
        }
        return c;
    }
}
