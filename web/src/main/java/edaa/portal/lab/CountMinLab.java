package edaa.portal.lab;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Count-Min Sketch d x w; coluna da linha r = SHA-256("cms" + r, chave) mod w. */
public final class CountMinLab {
    private CountMinLab() {
    }

    public record Celula(int valor, double intensidade, boolean destaque) {
    }

    public record Linha(int numero, List<Celula> celulas) {
    }

    public record Estimativa(String chave, int real, int estimada, List<Integer> colunas, List<Integer> valores) {
        public int erro() {
            return estimada - real;
        }
    }

    public record Resultado(int w, int d, int total, List<Linha> linhas, List<Estimativa> estimativas,
            Estimativa consulta, String eps, String delta, String erroMax, String confianca, String fluxo,
            int contadores, int distintas) {
    }

    /** Funcoes hash do enunciado da Questao 7 (valem quando w = 5 e d = 3). */
    static final Map<String, int[]> HASH_Q7 = Map.of(
            "X", new int[]{0, 3, 2}, "Y", new int[]{2, 3, 4}, "Z", new int[]{0, 1, 4},
            "W", new int[]{4, 1, 2}, "V", new int[]{2, 1, 4});

    static int coluna(int linha, String chave, int w) {
        int[] q7 = HASH_Q7.get(chave);
        if (q7 != null && w == 5 && linha < 3) {
            return q7[linha];
        }
        return (int) Math.floorMod(Util.hash64("cms" + linha, chave)[0], (long) w);
    }

    public static Resultado calcular(int w, int d, List<String> fluxo, String consulta) {
        int[][] c = new int[d][w];
        Map<String, Integer> reais = new LinkedHashMap<>();
        for (String chave : fluxo) {
            reais.merge(chave, 1, Integer::sum);
            for (int r = 0; r < d; r++) {
                c[r][coluna(r, chave, w)]++;
            }
        }
        List<Estimativa> estimativas = new ArrayList<>();
        reais.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> estimativas.add(estimar(c, e.getKey(), e.getValue(), w, d)));
        Estimativa q = consulta == null || consulta.isBlank() ? null
                : estimar(c, consulta.trim(), reais.getOrDefault(consulta.trim(), 0), w, d);
        int max = 1;
        for (int[] linha : c) {
            for (int v : linha) {
                max = Math.max(max, v);
            }
        }
        List<Linha> linhas = new ArrayList<>();
        for (int r = 0; r < d; r++) {
            List<Celula> cel = new ArrayList<>();
            for (int j = 0; j < w; j++) {
                boolean dest = q != null && q.colunas().get(r) == j;
                cel.add(new Celula(c[r][j], (double) c[r][j] / max, dest));
            }
            linhas.add(new Linha(r + 1, cel));
        }
        double eps = Math.E / w;
        double delta = Math.exp(-d);
        return new Resultado(w, d, fluxo.size(), linhas, estimativas, q, Util.num(eps, 4), Util.num(delta, 4),
                Util.num(eps * fluxo.size(), 2), Util.pct(1 - delta, 2), String.join(" ", fluxo), w * d, reais.size());
    }

    private static Estimativa estimar(int[][] c, String chave, int real, int w, int d) {
        int min = Integer.MAX_VALUE;
        List<Integer> cols = new ArrayList<>();
        List<Integer> vals = new ArrayList<>();
        for (int r = 0; r < d; r++) {
            int j = coluna(r, chave, w);
            cols.add(j);
            vals.add(c[r][j]);
            min = Math.min(min, c[r][j]);
        }
        return new Estimativa(chave, real, min, cols, vals);
    }
}
