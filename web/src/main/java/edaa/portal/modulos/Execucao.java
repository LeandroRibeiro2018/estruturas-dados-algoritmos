package edaa.portal.modulos;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resultado de uma execucao, ja separado para exibicao: a explicacao que o
 * Main imprime entre linhas tracejadas e os blocos "--- titulo ---".
 */
public record Execucao(
        String saida,
        long milissegundos,
        boolean faltouEntrada,
        boolean tempoEsgotado,
        String erro,
        String tituloExplicacao,
        String explicacao,
        List<Bloco> blocos) {

    public record Bloco(String titulo, String texto) {
    }

    private static final Pattern TRACEJADO = Pattern.compile("^-{20,}\\s*$");
    private static final Pattern SECAO = Pattern.compile("^---\\s+(.+?)\\s+---\\s*$");

    public static Execucao de(String saida, long ms, boolean faltouEntrada, boolean tempoEsgotado, String erro) {
        String[] linhas = saida.replace("\r", "").split("\n", -1);
        int inicio = 0;
        while (inicio < linhas.length && linhas[inicio].isBlank()) {
            inicio++;
        }
        String titulo = null;
        String explicacao = null;
        int resto = inicio;
        if (inicio + 3 < linhas.length && TRACEJADO.matcher(linhas[inicio]).matches()
                && TRACEJADO.matcher(linhas[inicio + 2]).matches()) {
            int fim = inicio + 3;
            while (fim < linhas.length && !TRACEJADO.matcher(linhas[fim]).matches()) {
                fim++;
            }
            if (fim < linhas.length) {
                titulo = linhas[inicio + 1].trim();
                explicacao = juntar(linhas, inicio + 3, fim);
                resto = fim + 1;
            }
        }
        List<Bloco> blocos = new ArrayList<>();
        String tituloAtual = null;
        int ini = resto;
        for (int i = resto; i <= linhas.length; i++) {
            Matcher m = i < linhas.length ? SECAO.matcher(linhas[i]) : null;
            if (i == linhas.length || m.matches()) {
                String texto = juntar(linhas, ini, i);
                if (!texto.isBlank() || tituloAtual != null) {
                    blocos.add(new Bloco(tituloAtual, texto));
                }
                if (i < linhas.length) {
                    tituloAtual = m.group(1);
                    ini = i + 1;
                }
            }
        }
        return new Execucao(saida, ms, faltouEntrada, tempoEsgotado, erro, titulo, explicacao, blocos);
    }

    private static String juntar(String[] linhas, int de, int ate) {
        int a = de;
        int b = ate;
        while (a < b && linhas[a].isBlank()) {
            a++;
        }
        while (b > a && linhas[b - 1].isBlank()) {
            b--;
        }
        return String.join("\n", java.util.Arrays.copyOfRange(linhas, a, b));
    }
}
