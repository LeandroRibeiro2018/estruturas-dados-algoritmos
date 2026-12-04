package edaa.portal.lab;

import edaa.portal.lab.Util.Barra;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Elemento popular (mais de n/5 ocorrencias): Las Vegas x Monte Carlo. */
public final class PopularLab {
    private PopularLab() {
    }

    public static final String JANELA_Q2 = "C7 C2 C9 C2 C4 C2 C1 C2 C3 C5 C8 C6 C2 C9 C0";
    private static final int LIMITE_LV = 60;

    public record Tentativa(int numero, int posicao, String conta, int ocorrencias, boolean sucesso, boolean sorteada) {
    }

    public record Simulacao(int execucoes, String mediaLv, String esperadoLv, List<Barra> histograma,
            String erroMc, String erroMcTeorico) {
    }

    public record Resultado(List<String> janela, int n, String limiar, String popular, int ocorrencias, String p,
            List<Tentativa> lasVegas, String lvResultado, boolean lvInterrompido, List<Tentativa> monteCarlo,
            String mcResultado, int k, Simulacao simulacao, String sequencia, Map<String, Integer> contagem) {
    }

    public static Resultado calcular(List<String> janela, List<Integer> sequencia, int k, long semente) {
        int n = janela.size();
        Map<String, Integer> cont = new LinkedHashMap<>();
        janela.forEach(c -> cont.merge(c, 1, Integer::sum));
        String popular = cont.entrySet().stream().filter(e -> 5L * e.getValue() > n).map(Map.Entry::getKey)
                .findFirst().orElse(null);
        int occ = popular == null ? 0 : cont.get(popular);
        Random rnd = new Random(semente);

        // Las Vegas: usa a sequencia informada e, se acabar, continua sorteando.
        List<Tentativa> lv = new ArrayList<>();
        String lvRes = null;
        int idx = 0;
        while (lv.size() < LIMITE_LV && lvRes == null) {
            boolean daSeq = idx < sequencia.size();
            int pos = daSeq ? sequencia.get(idx++) : 1 + rnd.nextInt(n);
            Tentativa t = tentar(janela, cont, pos, lv.size() + 1, !daSeq);
            lv.add(t);
            if (t.sucesso()) {
                lvRes = t.conta();
            }
        }
        // Monte Carlo: no maximo k tentativas, sorteios independentes.
        List<Tentativa> mc = new ArrayList<>();
        String mcRes = null;
        for (int t = 0; t < k && mcRes == null; t++) {
            Tentativa tt = tentar(janela, cont, 1 + rnd.nextInt(n), t + 1, true);
            mc.add(tt);
            if (tt.sucesso()) {
                mcRes = tt.conta();
            }
        }
        return new Resultado(janela, n, Util.num(n / 5.0, 1), popular, occ,
                popular == null ? "0" : occ + "/" + n + " = " + Util.num((double) occ / n, 4),
                lv, lvRes, lvRes == null, mc, mcRes, k, simular(janela, cont, popular, occ, k, rnd),
                sequencia.isEmpty() ? "" : sequencia.toString().replaceAll("[\\[\\]]", ""), cont);
    }

    private static Tentativa tentar(List<String> janela, Map<String, Integer> cont, int pos, int numero, boolean sorteada) {
        String conta = janela.get(pos - 1);
        int c = cont.get(conta);
        return new Tentativa(numero, pos, conta, c, 5L * c > janela.size(), sorteada);
    }

    private static Simulacao simular(List<String> janela, Map<String, Integer> cont, String popular, int occ, int k,
            Random rnd) {
        int execucoes = 10_000;
        int n = janela.size();
        int[] hist = new int[12]; // 1..10, 11 = "11+"
        long soma = 0;
        int erros = 0;
        for (int e = 0; e < execucoes; e++) {
            if (popular != null) {
                int t = 0;
                boolean ok = false;
                while (!ok) {
                    t++;
                    ok = 5L * cont.get(janela.get(rnd.nextInt(n))) > n;
                }
                soma += t;
                hist[Math.min(t, 11)]++;
            }
            boolean achou = false;
            for (int t = 0; t < k && !achou; t++) {
                achou = 5L * cont.get(janela.get(rnd.nextInt(n))) > n;
            }
            if (popular != null && !achou) {
                erros++;
            }
        }
        List<Barra> barras = new ArrayList<>();
        if (popular != null) {
            int max = 1;
            for (int h : hist) {
                max = Math.max(max, h);
            }
            for (int t = 1; t <= 11; t++) {
                barras.add(new Barra(t == 11 ? "11+" : Integer.toString(t), Util.num(100.0 * hist[t] / execucoes, 1) + "%",
                        100.0 * hist[t] / max, ""));
            }
        }
        double p = (double) occ / n;
        return new Simulacao(execucoes, popular == null ? "—" : Util.num((double) soma / execucoes, 3),
                popular == null ? "não termina" : Util.num(1 / p, 3), barras,
                Util.pct((double) erros / execucoes, 2),
                popular == null ? "0% (\"não há\" está certo)" : Util.pct(Math.pow(1 - p, k), 2));
    }
}
