package edaa.portal.lab;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Utilidades compartilhadas pelos laboratorios. */
public final class Util {
    private Util() {
    }

    /** Barra de um grafico horizontal: largura em % do maior valor. */
    public record Barra(String rotulo, String valor, double largura, String classe) {
    }

    /** Dois hashes de 64 bits independentes da chave (SHA-256), para "double hashing". */
    static long[] hash64(String semente, String chave) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest((semente + "\u0000" + chave).getBytes(StandardCharsets.UTF_8));
            ByteBuffer bb = ByteBuffer.wrap(d);
            return new long[]{bb.getLong(), bb.getLong()};
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static int limitar(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    static long limitar(long v, long min, long max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Separa por espaco, virgula ou ponto e virgula, ignorando vazios. */
    static List<String> tokens(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return new ArrayList<>(Arrays.stream(texto.trim().split("[\\s,;]+")).filter(s -> !s.isEmpty()).toList());
    }

    /** Percentual no formato brasileiro (14,69%), independente do locale da maquina. */
    static String pct(double x, int casas) {
        return String.format(Locale.US, "%." + casas + "f%%", 100 * x).replace('.', ',');
    }

    /** Numero no formato brasileiro (95.850.584,25), independente do locale da maquina. */
    static String num(double x, int casas) {
        return String.format(Locale.US, "%,." + casas + "f", x).replace(',', '#').replace('.', ',').replace('#', '.');
    }
}
