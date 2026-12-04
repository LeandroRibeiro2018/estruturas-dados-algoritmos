package edaa.portal.lab;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Bloom filter com m bits e k hashes: posicao_i = (h1 + i.h2) mod m
 * (double hashing sobre SHA-256). Erro unilateral: so falso positivo.
 */
public final class BloomLab {
    private BloomLab() {
    }

    public record Chave(String texto, List<Integer> posicoes) {
    }

    /** marca: "" | "ok" (bit da consulta ligado) | "zero" (bit da consulta desligado). */
    public record Bit(int indice, boolean ligado, int chaves, String marca) {
    }

    public record Resultado(int m, int k, List<Chave> chaves, List<Bit> bits, int ligados, String consulta,
            List<Integer> posicoesConsulta, boolean talvez, String classificacao, String classe,
            String explicacao, String fpFormula, String fpEmpirica, String aviso) {
    }

    public record Dimensionamento(long n, double p, String bits, String bitsPorChave, String megabytes, int k,
            String megabytesHash, String vezesMenor) {
    }

    public static final List<String> EXEMPLO = List.of(
            "golpe.premio@example.com", "+55 11 99999-0101", "+55 21 98888-0202",
            "3f2a9c1e-7b44-4d0a-9e61-0c5d2b8a1f77", "falsa.central@example.com", "+55 31 97777-0303");

    static int[] posicoes(String chave, int m, int k) {
        long[] h = Util.hash64("bloom", chave);
        long h2 = h[1] | 1;
        int[] p = new int[k];
        for (int i = 0; i < k; i++) {
            p[i] = (int) Math.floorMod(h[0] + i * h2, (long) m);
        }
        return p;
    }

    public static Resultado calcular(int m, int k, List<String> chavesTexto, String consulta, boolean cacarFalsoPositivo) {
        Set<String> conjunto = new LinkedHashSet<>(chavesTexto);
        int[] contagem = new int[m];
        List<Chave> chaves = new ArrayList<>();
        for (String c : conjunto) {
            int[] p = posicoes(c, m, k);
            Set<Integer> distintas = new LinkedHashSet<>();
            for (int x : p) {
                distintas.add(x);
            }
            distintas.forEach(x -> contagem[x]++);
            chaves.add(new Chave(c, List.copyOf(distintas)));
        }
        String aviso = null;
        if (cacarFalsoPositivo) {
            consulta = null;
            for (int i = 1; i <= 200_000 && consulta == null; i++) {
                String candidata = "chave-legitima-" + i;
                if (!conjunto.contains(candidata) && todosLigados(posicoes(candidata, m, k), contagem)) {
                    consulta = candidata;
                    aviso = "Testei " + i + " chaves legítimas até a primeira que o filtro confunde.";
                }
            }
            if (consulta == null) {
                aviso = "Nenhum falso positivo em 200.000 tentativas: o filtro está bem dimensionado.";
            }
        }
        List<Integer> posConsulta = List.of();
        boolean talvez = false;
        String classificacao = null;
        String classe = "";
        String explicacao = null;
        if (consulta != null && !consulta.isBlank()) {
            int[] p = posicoes(consulta, m, k);
            posConsulta = java.util.Arrays.stream(p).boxed().toList();
            talvez = todosLigados(p, contagem);
            if (!talvez) {
                classificacao = "Negativo garantido";
                classe = "neg";
                explicacao = "Algum bit da consulta é 0. Se a chave tivesse sido inserida, ele estaria ligado: "
                        + "a transação segue sem consultar o banco remoto.";
            } else if (conjunto.contains(consulta)) {
                classificacao = "Verdadeiro positivo";
                classe = "vp";
                explicacao = "Todos os bits estão ligados e a chave está mesmo na lista: o banco remoto confirma "
                        + "e a transação é bloqueada ou vai para análise.";
            } else {
                classificacao = "Falso positivo";
                classe = "fp";
                explicacao = "Todos os bits foram ligados por OUTRAS chaves. O filtro diz \"talvez\"; a consulta "
                        + "remota desfaz o engano e o cliente não é prejudicado — só esperou alguns milissegundos a mais.";
            }
        }
        List<Bit> bits = new ArrayList<>();
        int ligados = 0;
        for (int i = 0; i < m; i++) {
            if (contagem[i] > 0) {
                ligados++;
            }
            String marca = posConsulta.contains(i) ? (contagem[i] > 0 ? "ok" : "zero") : "";
            bits.add(new Bit(i, contagem[i] > 0, contagem[i], marca));
        }
        int n = conjunto.size();
        double formula = Math.pow(1 - Math.exp(-(double) k * n / m), k);
        double empirica = Math.pow((double) ligados / m, k);
        return new Resultado(m, k, chaves, bits, ligados, consulta, posConsulta, talvez, classificacao, classe,
                explicacao, Util.pct(formula, 2), Util.pct(empirica, 2), aviso);
    }

    private static boolean todosLigados(int[] p, int[] contagem) {
        for (int x : p) {
            if (contagem[x] == 0) {
                return false;
            }
        }
        return true;
    }

    public static Dimensionamento dimensionar(long n, double p) {
        double m = -n * Math.log(p) / (Math.log(2) * Math.log(2));
        int k = (int) Math.max(1, Math.round(m / n * Math.log(2)));
        double mb = m / 8 / 1e6;
        double hash = n * 32.0 / 1e6;
        return new Dimensionamento(n, p, Util.num(m, 0), Util.num(m / n, 2), Util.num(mb, 2), k,
                Util.num(hash, 0), Util.num(hash / mb, 1));
    }
}
