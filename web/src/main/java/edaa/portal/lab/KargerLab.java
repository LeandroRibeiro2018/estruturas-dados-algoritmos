package edaa.portal.lab;

import edaa.portal.lab.Util.Barra;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/** Algoritmo de Karger com contracoes escolhidas pela pessoa ou sorteadas. */
public final class KargerLab {
    private KargerLab() {
    }

    private static final String[] CORES = {"#2457d6", "#d9480f", "#2b8a3e", "#ae3ec9", "#e8590c", "#0c8599",
        "#c2255c", "#5f3dc4", "#868e96", "#a61e4d"};

    record Preset(String titulo, String[] nomes, int[][] xy, String[] arestas, String descricao) {
    }

    static final Map<String, Preset> PRESETS = new LinkedHashMap<>();

    static {
        PRESETS.put("laranja", new Preset("Contas-laranja x investigadas (Questão 5)",
                new String[]{"A", "B", "C", "D", "E", "F", "G", "H"},
                new int[][]{{70, 60}, {230, 60}, {70, 220}, {230, 220}, {400, 220}, {560, 220}, {400, 60}, {560, 60}},
                new String[]{"A-B", "A-C", "A-D", "B-C", "B-D", "C-D", "E-F", "E-G", "E-H", "F-G", "F-H", "G-H",
                    "D-E", "C-F"},
                "Dois grupos muito conectados (contas-laranja confirmadas A–D e investigadas E–H) ligados por "
                        + "apenas duas transferências: D–E e C–F."));
        PRESETS.put("legitima", new Preset("Quadrilha + uma conta legítima (Questão 5f)",
                new String[]{"A", "B", "C", "D", "L"},
                new int[][]{{110, 60}, {290, 60}, {110, 220}, {290, 220}, {500, 140}},
                new String[]{"A-B", "A-C", "A-D", "B-C", "B-D", "C-D", "B-L"},
                "A conta legítima L fez uma única transferência. O corte mínimo apenas a isola — e não diz nada "
                        + "sobre a quadrilha: é preciso pesos, rótulos e atributos."));
        PRESETS.put("tres", new Preset("Três comunidades",
                new String[]{"A", "B", "C", "D", "E", "F", "G", "H", "I"},
                new int[][]{{60, 60}, {200, 60}, {130, 170}, {330, 60}, {470, 60}, {400, 170}, {200, 280},
                    {330, 280}, {265, 210}},
                new String[]{"A-B", "A-C", "B-C", "D-E", "D-F", "E-F", "G-H", "G-I", "H-I", "C-I", "F-I", "B-D", "C-G",
                    "F-H"},
                "Três triângulos interligados: há vários cortes de tamanho próximo, e o acaso decide qual aparece."));
    }

    public record No(String nome, int x, int y, String cor) {
    }

    /** estado: viva | laco | corte; caminho: "d" do SVG (reta, ou curva se a reta passar por outro vertice). */
    public record Aresta(String nome, String caminho, String estado, String proximaSequencia) {
    }

    public record Passo(String aresta, String supervertices, int restantes, int lacos) {
    }

    public record Simulacao(int execucoes, int sucessos, String taxa, String limite, String repeticoes,
            List<Barra> histograma) {
    }

    public record Resultado(String grafo, String titulo, String descricao, Map<String, String> presets,
            List<No> nos, List<Aresta> arestas, List<Passo> passos, String sequencia, int restantes,
            int supervertices, boolean terminou, int corte, int minimo, int cortesMinimos, String arestasCorte,
            String supersTexto, Simulacao simulacao, int vertices, int totalArestas) {
    }

    public static Map<String, String> presets() {
        Map<String, String> m = new LinkedHashMap<>();
        PRESETS.forEach((k, v) -> m.put(k, v.titulo()));
        return m;
    }

    public static Resultado calcular(String grafo, List<String> sequencia, boolean aleatoria, boolean ate2,
            boolean simular, long semente) {
        Preset p = PRESETS.getOrDefault(grafo, PRESETS.get("laranja"));
        int n = p.nomes().length;
        int[][] e = new int[p.arestas().length][];
        for (int i = 0; i < e.length; i++) {
            String[] uv = p.arestas()[i].split("-");
            e[i] = new int[]{indice(p, uv[0]), indice(p, uv[1])};
        }
        int[] pai = new int[n];
        for (int i = 0; i < n; i++) {
            pai[i] = i;
        }
        int comp = n;
        List<Passo> passos = new ArrayList<>();
        List<String> seqValida = new ArrayList<>();
        Random rnd = new Random(semente);
        List<String> fila = new ArrayList<>(sequencia);
        while (comp > 2) {
            String prox;
            if (!fila.isEmpty()) {
                prox = fila.remove(0);
            } else if (aleatoria || ate2) {
                List<Integer> vivas = vivas(e, pai);
                int[] sorteada = e[vivas.get(rnd.nextInt(vivas.size()))];
                prox = p.nomes()[sorteada[0]] + "-" + p.nomes()[sorteada[1]];
                aleatoria = false;
            } else {
                break;
            }
            String[] uv = prox.split("-");
            if (uv.length != 2) {
                continue;
            }
            int a;
            int b;
            try {
                a = achar(pai, indice(p, uv[0]));
                b = achar(pai, indice(p, uv[1]));
            } catch (IllegalArgumentException ex) {
                continue;
            }
            if (a == b) {
                continue;
            }
            int antes = vivas(e, pai).size();
            pai[b] = a;
            comp--;
            int depois = vivas(e, pai).size();
            seqValida.add(prox);
            passos.add(new Passo(prox, supers(p, pai), depois, antes - depois));
        }
        String seqTexto = String.join(",", seqValida);
        Map<Integer, String> cor = new TreeMap<>();
        List<No> nos = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int r = achar(pai, i);
            cor.computeIfAbsent(r, x -> CORES[cor.size() % CORES.length]);
            nos.add(new No(p.nomes()[i], p.xy()[i][0], p.xy()[i][1], cor.get(r)));
        }
        boolean terminou = comp == 2;
        List<Aresta> arestas = new ArrayList<>();
        List<String> corteNomes = new ArrayList<>();
        for (int[] ed : e) {
            boolean viva = achar(pai, ed[0]) != achar(pai, ed[1]);
            String nome = p.nomes()[ed[0]] + "-" + p.nomes()[ed[1]];
            String estado = !viva ? "laco" : terminou ? "corte" : "viva";
            if (terminou && viva) {
                corteNomes.add(nome);
            }
            arestas.add(new Aresta(nome, caminho(p, ed[0], ed[1]), estado,
                    seqTexto.isEmpty() ? nome : seqTexto + "," + nome));
        }
        int[] fb = forcaBruta(n, e);
        Simulacao sim = simular ? simular(n, e, fb[0], rnd) : null;
        return new Resultado(grafo, p.titulo(), p.descricao(), presets(), nos, arestas, passos, seqTexto,
                vivas(e, pai).size(), comp, terminou, terminou ? corteNomes.size() : -1, fb[0], fb[1],
                String.join(", ", corteNomes), supers(p, pai), sim, n, e.length);
    }

    private static Simulacao simular(int n, int[][] e, int minimo, Random rnd) {
        int execucoes = 5_000;
        Map<Integer, Integer> hist = new TreeMap<>();
        int sucesso = 0;
        for (int x = 0; x < execucoes; x++) {
            int[] pai = new int[n];
            for (int i = 0; i < n; i++) {
                pai[i] = i;
            }
            int comp = n;
            while (comp > 2) {
                List<Integer> v = vivas(e, pai);
                int[] ed = e[v.get(rnd.nextInt(v.size()))];
                pai[achar(pai, ed[1])] = achar(pai, ed[0]);
                comp--;
            }
            int c = vivas(e, pai).size();
            hist.merge(c, 1, Integer::sum);
            if (c == minimo) {
                sucesso++;
            }
        }
        int max = hist.values().stream().max(Integer::compare).orElse(1);
        List<Barra> barras = new ArrayList<>();
        hist.forEach((c, q) -> barras.add(new Barra("corte " + c, Util.num(100.0 * q / execucoes, 1) + "%",
                100.0 * q / max, c == minimo ? "ok" : "")));
        double lim = 2.0 / (n * (n - 1.0));
        int rep = (int) Math.ceil(Math.log(0.01) / Math.log(1 - lim));
        return new Simulacao(execucoes, sucesso, Util.pct((double) sucesso / execucoes, 1),
                "2/(n(n−1)) = 2/" + (n * (n - 1)) + " ≈ " + Util.pct(lim, 2), Integer.toString(rep), barras);
    }

    /** Reta entre u e v; se ela passar perto de outro vertice, uma curva que o contorna por baixo. */
    static String caminho(Preset p, int u, int v) {
        double x1 = p.xy()[u][0];
        double y1 = p.xy()[u][1];
        double x2 = p.xy()[v][0];
        double y2 = p.xy()[v][1];
        double dx = x2 - x1;
        double dy = y2 - y1;
        double len2 = dx * dx + dy * dy;
        boolean bloqueada = false;
        for (int w = 0; w < p.nomes().length && !bloqueada; w++) {
            if (w == u || w == v) {
                continue;
            }
            double t = ((p.xy()[w][0] - x1) * dx + (p.xy()[w][1] - y1) * dy) / len2;
            if (t > 0 && t < 1) {
                double px = x1 + t * dx - p.xy()[w][0];
                double py = y1 + t * dy - p.xy()[w][1];
                bloqueada = px * px + py * py < 30 * 30;
            }
        }
        if (!bloqueada) {
            return String.format(java.util.Locale.US, "M%.0f %.0f L%.0f %.0f", x1, y1, x2, y2);
        }
        double len = Math.sqrt(len2);
        double nx = dy / len;
        double ny = -dx / len;
        if (ny < 0 || (ny == 0 && nx < 0)) {
            nx = -nx;
            ny = -ny;
        }
        double cx = (x1 + x2) / 2 + nx * 130;
        double cy = (y1 + y2) / 2 + ny * 130;
        return String.format(java.util.Locale.US, "M%.0f %.0f Q%.0f %.0f %.0f %.0f", x1, y1, cx, cy, x2, y2);
    }

    private static int indice(Preset p, String nome) {
        for (int i = 0; i < p.nomes().length; i++) {
            if (p.nomes()[i].equalsIgnoreCase(nome.trim())) {
                return i;
            }
        }
        throw new IllegalArgumentException(nome);
    }

    private static int achar(int[] pai, int v) {
        while (pai[v] != v) {
            v = pai[v];
        }
        return v;
    }

    private static List<Integer> vivas(int[][] e, int[] pai) {
        List<Integer> v = new ArrayList<>();
        for (int i = 0; i < e.length; i++) {
            if (achar(pai, e[i][0]) != achar(pai, e[i][1])) {
                v.add(i);
            }
        }
        return v;
    }

    private static String supers(Preset p, int[] pai) {
        Map<Integer, StringBuilder> g = new LinkedHashMap<>();
        for (int i = 0; i < p.nomes().length; i++) {
            g.computeIfAbsent(achar(pai, i), k -> new StringBuilder()).append(p.nomes()[i]);
        }
        return String.join("  ", g.values().stream().map(s -> "{" + s + "}").toList());
    }

    /** {tamanho do corte minimo, quantos cortes tem esse tamanho}. */
    private static int[] forcaBruta(int n, int[][] e) {
        int min = Integer.MAX_VALUE;
        int qtd = 0;
        for (int mask = 1; mask < (1 << (n - 1)); mask++) {
            int c = 0;
            for (int[] ed : e) {
                if (((mask >> ed[0]) & 1) != ((mask >> ed[1]) & 1)) {
                    c++;
                }
            }
            if (c < min) {
                min = c;
                qtd = 1;
            } else if (c == min) {
                qtd++;
            }
        }
        return new int[]{min, qtd};
    }
}
