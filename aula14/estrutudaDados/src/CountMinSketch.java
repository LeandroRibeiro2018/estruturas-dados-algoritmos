/**
 * Count-Min Sketch d x w (Questao 7). As colunas de cada chave (uma por
 * linha) sao dadas pelas funcoes hash do enunciado.
 */
public class CountMinSketch {
    private final int[][] c;

    public CountMinSketch(int d, int w) {
        c = new int[d][w];
    }

    public void adicionar(int[] colunas, int quantidade) {
        for (int linha = 0; linha < c.length; linha++) {
            c[linha][colunas[linha]] += quantidade;
        }
    }

    /** Estimativa = minimo entre as linhas; nunca subestima. */
    public int estimar(int[] colunas) {
        int min = Integer.MAX_VALUE;
        for (int linha = 0; linha < c.length; linha++) {
            min = Math.min(min, c[linha][colunas[linha]]);
        }
        return min;
    }

    public String valoresPorLinha(int[] colunas) {
        StringBuilder sb = new StringBuilder();
        for (int linha = 0; linha < c.length; linha++) {
            sb.append(linha == 0 ? "" : ", ").append(c[linha][colunas[linha]]);
        }
        return sb.toString();
    }

    public String matriz() {
        StringBuilder sb = new StringBuilder("        ");
        for (int j = 0; j < c[0].length; j++) {
            sb.append(String.format("col%-3d", j));
        }
        for (int i = 0; i < c.length; i++) {
            sb.append(String.format("%nlinha %d", i + 1));
            for (int x : c[i]) {
                sb.append(String.format("%4d  ", x));
            }
        }
        return sb.toString();
    }
}
