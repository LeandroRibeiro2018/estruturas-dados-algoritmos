import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * Busca do elemento popular: aparece em MAIS de n/5 posicoes do vetor.
 * Questao 2 (conta recebedora dominante).
 *
 * Os sorteios sao fornecidos por um IntSupplier que devolve indices em BASE 0
 * (0..n-1). Assim a mesma rotina roda com a sequencia fixa do enunciado
 * (posicoes 1..n convertidas para base 0) ou com um gerador aleatorio.
 */
public class Popular {
    private long comparacoes;
    private int tentativas;

    public long comparacoes() {
        return comparacoes;
    }

    public int tentativas() {
        return tentativas;
    }

    public void zerar() {
        comparacoes = 0;
        tentativas = 0;
    }

    /** x e popular se aparece mais de n/5 vezes, isto e, 5*c > n (sem arredondar). */
    public static boolean ehPopular(int ocorrencias, int n) {
        return 5L * ocorrencias > n;
    }

    /** popular-Deterministico: conta tudo em uma tabela hash, O(n) esperado. */
    public static Map<String, Integer> contarTodos(String[] a) {
        Map<String, Integer> cont = new LinkedHashMap<>();
        for (String s : a) {
            cont.merge(s, 1, Integer::sum);
        }
        return cont;
    }

    public static String deterministico(String[] a) {
        for (Map.Entry<String, Integer> e : contarTodos(a).entrySet()) {
            if (ehPopular(e.getValue(), a.length)) {
                return e.getKey();
            }
        }
        return null;
    }

    /** Conta as ocorrencias de x varrendo o vetor inteiro: n comparacoes. */
    public int contar(String[] a, String x) {
        int c = 0;
        for (String s : a) {
            comparacoes++;
            if (s.equals(x)) {
                c++;
            }
        }
        return c;
    }

    /**
     * popular-LasVegas: sorteia, conta e repete ate acertar. O algoritmo da aula
     * nao tem limite; o parametro limiteSeguranca existe apenas para a
     * demonstracao de uma janela SEM popular (em que ele nunca pararia).
     */
    public String lasVegas(String[] a, IntSupplier sorteio, int limiteSeguranca, boolean detalhar) {
        while (tentativas < limiteSeguranca) {
            String x = tentar(a, sorteio, detalhar);
            if (x != null) {
                return x;
            }
        }
        return null;
    }

    /** popular-MonteCarlo: no maximo k tentativas; a resposta "nao ha" pode estar errada. */
    public String monteCarlo(String[] a, IntSupplier sorteio, int k, boolean detalhar) {
        for (int t = 0; t < k; t++) {
            String x = tentar(a, sorteio, detalhar);
            if (x != null) {
                return x;
            }
        }
        return null;
    }

    private String tentar(String[] a, IntSupplier sorteio, boolean detalhar) {
        int i = sorteio.getAsInt();
        tentativas++;
        String x = a[i];
        long antes = comparacoes;
        int c = contar(a, x);
        boolean ok = ehPopular(c, a.length);
        if (detalhar) {
            System.out.printf("  tentativa %d: posicao %2d -> %s aparece %d vezes (%d comparacoes)  %d > %d/5 ? %s%n",
                    tentativas, i + 1, x, c, comparacoes - antes, c, a.length, ok ? "SIM -> popular" : "nao");
        }
        return ok ? x : null;
    }

    /** Sequencia fixa de posicoes em base 1 (como no enunciado), entregue em base 0. */
    public static IntSupplier sequencia(int... posicoesBase1) {
        int[] idx = {0};
        return () -> {
            if (idx[0] >= posicoesBase1.length) {
                throw new IllegalStateException("A sequencia de sorteios acabou.");
            }
            return posicoesBase1[idx[0]++] - 1;
        };
    }
}
