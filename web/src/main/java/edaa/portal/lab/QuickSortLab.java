package edaa.portal.lab;

import edaa.portal.lab.Util.Barra;
import java.util.List;
import java.util.Random;

/** Quick Sort (particao de Lomuto, m-1 comparacoes) com pivo fixo x aleatorizado. */
public final class QuickSortLab {
    private QuickSortLab() {
    }

    public record Resultado(int n, String entrada, long fixo, long aleatMedia, long aleatMin, long aleatMax,
            int repeticoes, long pior, String esperado, String msFixo, String msAleat, List<Barra> barras,
            String probPior, String leitura) {
    }

    private static final class Ordenador {
        private final Random rnd;
        private long comparacoes;

        Ordenador(Random rnd) {
            this.rnd = rnd;
        }

        void ordenar(int[] a, boolean aleatorio) {
            comparacoes = 0;
            quick(a, 0, a.length - 1, aleatorio);
        }

        private void quick(int[] a, int p, int r, boolean aleatorio) {
            while (p < r) {
                if (aleatorio) {
                    troca(a, p + rnd.nextInt(r - p + 1), r);
                }
                int q = particiona(a, p, r);
                // recursao no lado menor, laco no maior: pilha O(log n) mesmo no pior caso
                if (q - p < r - q) {
                    quick(a, p, q - 1, aleatorio);
                    p = q + 1;
                } else {
                    quick(a, q + 1, r, aleatorio);
                    r = q - 1;
                }
            }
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
    }

    static int[] gerar(int n, String entrada, Random rnd) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = switch (entrada) {
                case "decrescente" -> n - i;
                case "aleatoria" -> rnd.nextInt(n * 10);
                case "iguais" -> 42;
                default -> i + 1;
            };
        }
        return v;
    }

    public static Resultado calcular(int n, String entrada, long semente) {
        Random rnd = new Random(semente);
        int[] base = gerar(n, entrada, rnd);
        Ordenador o = new Ordenador(rnd);
        long t0 = System.nanoTime();
        o.ordenar(base.clone(), false);
        double msFixo = (System.nanoTime() - t0) / 1e6;
        long fixo = o.comparacoes;
        int rep = 20;
        long soma = 0;
        long min = Long.MAX_VALUE;
        long max = 0;
        long t1 = System.nanoTime();
        for (int i = 0; i < rep; i++) {
            o.ordenar(base.clone(), true);
            soma += o.comparacoes;
            min = Math.min(min, o.comparacoes);
            max = Math.max(max, o.comparacoes);
        }
        double msAleat = (System.nanoTime() - t1) / 1e6 / rep;
        long pior = (long) n * (n - 1) / 2;
        double hn = 0;
        for (int i = 1; i <= n; i++) {
            hn += 1.0 / i;
        }
        double esperado = 2 * (n + 1) * hn - 4 * n;
        List<Barra> barras = List.of(
                new Barra("Pior caso n(n−1)/2", Util.num(pior, 0), 100, "ruim"),
                new Barra("Pivô fixo (último)", Util.num(fixo, 0), 100.0 * fixo / pior, fixo == pior ? "ruim" : ""),
                new Barra("Pivô aleatório (média de " + rep + ")", Util.num((double) soma / rep, 0),
                        100.0 * soma / rep / pior, "ok"),
                new Barra("Esperado 2(n+1)Hₙ − 4n", Util.num(esperado, 0), 100.0 * esperado / pior, "ok"));
        double log10 = (n - 1) * Math.log10(2);
        for (int i = 2; i <= n; i++) {
            log10 -= Math.log10(i);
        }
        String prob = n <= 15 ? Util.pct(Math.pow(10, log10), 6) : "≈ 10^" + Util.num(log10, 1);
        String leitura = switch (entrada) {
            case "crescente", "decrescente" -> "O adversário venceu o pivô fixo: cada partição separa só um "
                    + "elemento. Com o pivô sorteado, a mesma entrada se comporta como uma entrada qualquer.";
            case "iguais" -> "Valores todos iguais: com a partição de Lomuto (a[j] ≤ x) até o pivô aleatório cai "
                    + "no pior caso, porque qualquer pivô é o \"maior\". A aleatorização não resolve tudo: aqui é "
                    + "preciso particionar em três partes (<, =, >).";
            default -> "Entrada aleatória: os dois se comportam bem. O ganho do pivô aleatório é não depender "
                    + "de a entrada ser \"boazinha\".";
        };
        return new Resultado(n, entrada, fixo, soma / rep, min, max, rep, pior, Util.num(esperado, 0),
                Util.num(msFixo, 2), Util.num(msAleat, 2), barras, prob, leitura);
    }
}
