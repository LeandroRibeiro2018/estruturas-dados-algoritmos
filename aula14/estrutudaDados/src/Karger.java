import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

/**
 * Algoritmo de Karger para corte minimo (Questao 5). O multigrafo e mantido
 * como a lista original de arestas + um union-find com os supervertices:
 * uma aresta "resta" se suas pontas estao em supervertices diferentes
 * (arestas paralelas continuam contando; lacos somem).
 */
public class Karger {
    private final String[] nomes;
    private final List<int[]> arestas = new ArrayList<>();
    private final int[] pai;
    private int componentes;

    public Karger(String vertices, String... listaArestas) {
        nomes = vertices.split(",");
        pai = new int[nomes.length];
        for (String a : listaArestas) {
            String[] p = a.split("-");
            arestas.add(new int[]{indice(p[0]), indice(p[1])});
        }
        reiniciar();
    }

    public void reiniciar() {
        for (int i = 0; i < pai.length; i++) {
            pai[i] = i;
        }
        componentes = nomes.length;
    }

    public int numVertices() {
        return nomes.length;
    }

    public int numArestas() {
        return arestas.size();
    }

    private int indice(String nome) {
        for (int i = 0; i < nomes.length; i++) {
            if (nomes[i].equals(nome.trim())) {
                return i;
            }
        }
        throw new IllegalArgumentException("vertice desconhecido: " + nome);
    }

    private int achar(int v) {
        while (pai[v] != v) {
            pai[v] = pai[pai[v]];
            v = pai[v];
        }
        return v;
    }

    /** Contrai a aresta u-v; devolve quantas arestas viraram laco e foram removidas. */
    public int contrair(String u, String v) {
        int a = achar(indice(u));
        int b = achar(indice(v));
        if (a == b) {
            throw new IllegalStateException(u + " e " + v + " ja estao no mesmo supervertice");
        }
        int antes = arestasRestantes();
        pai[b] = a;
        componentes--;
        return antes - arestasRestantes();
    }

    public int arestasRestantes() {
        int c = 0;
        for (int[] e : arestas) {
            if (achar(e[0]) != achar(e[1])) {
                c++;
            }
        }
        return c;
    }

    public String supervertices() {
        Map<Integer, StringBuilder> grupos = new LinkedHashMap<>();
        for (int i = 0; i < nomes.length; i++) {
            grupos.computeIfAbsent(achar(i), k -> new StringBuilder()).append(nomes[i]);
        }
        StringJoiner sj = new StringJoiner(", ");
        grupos.values().forEach(g -> sj.add("{" + g + "}"));
        return sj.toString();
    }

    public String arestasDoCorte() {
        StringJoiner sj = new StringJoiner(", ");
        for (int[] e : arestas) {
            if (achar(e[0]) != achar(e[1])) {
                sj.add(nomes[e[0]] + "-" + nomes[e[1]]);
            }
        }
        return sj.toString();
    }

    /** Uma execucao: contrai arestas sorteadas uniformemente ate sobrarem 2 supervertices. */
    public int executarAleatorio(Random rnd) {
        reiniciar();
        while (componentes > 2) {
            List<int[]> vivas = new ArrayList<>();
            for (int[] e : arestas) {
                if (achar(e[0]) != achar(e[1])) {
                    vivas.add(e);
                }
            }
            int[] e = vivas.get(rnd.nextInt(vivas.size()));
            pai[achar(e[1])] = achar(e[0]);
            componentes--;
        }
        return arestasRestantes();
    }

    /** Forca bruta sobre os 2^(n-1) - 1 cortes: {tamanho minimo, quantos cortes minimos, 2o menor tamanho}. */
    public int[] cortesPorForcaBruta() {
        int n = nomes.length;
        int min = Integer.MAX_VALUE;
        int qtdMin = 0;
        int segundo = Integer.MAX_VALUE;
        for (int mask = 1; mask < (1 << (n - 1)); mask++) {
            int c = 0;
            for (int[] e : arestas) {
                if (((mask >> e[0]) & 1) != ((mask >> e[1]) & 1)) {
                    c++;
                }
            }
            if (c < min) {
                segundo = min;
                min = c;
                qtdMin = 1;
            } else if (c == min) {
                qtdMin++;
            } else if (c < segundo) {
                segundo = c;
            }
        }
        return new int[]{min, qtdMin, segundo};
    }
}
