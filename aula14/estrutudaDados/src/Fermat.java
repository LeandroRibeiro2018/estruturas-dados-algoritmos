import java.util.List;
import java.util.Random;

/**
 * Teste de primalidade de Fermat (Questao 4): se a^(n-1) mod n != 1, n e
 * COMPOSTO com certeza; senao, n e "provavelmente primo".
 */
public final class Fermat {
    private Fermat() {
    }

    /**
     * Exponenciacao modular rapida (quadrados sucessivos), registrando as
     * potencias intermediarias a^(2^i) mod n e o acumulado nos bits 1.
     */
    public static long potencia(long a, long e, long n, List<String> passos) {
        long resultado = 1;
        long base = a % n;
        long expBase = 1;
        long expAcumulado = 0;
        while (e > 0) {
            if ((e & 1) == 1) {
                resultado = resultado * base % n;
                expAcumulado += expBase;
                if (passos != null) {
                    passos.add(String.format("  %d^%-3d = %3d  (bit 1) -> acumulado %d^%-3d = %d", a, expBase, base, a,
                            expAcumulado, resultado));
                }
            } else if (passos != null) {
                passos.add(String.format("  %d^%-3d = %3d  (bit 0)", a, expBase, base));
            }
            base = base * base % n;
            expBase *= 2;
            e >>= 1;
        }
        return resultado;
    }

    public static boolean passa(long a, long n) {
        return potencia(a, n - 1, n, null) == 1;
    }

    /** k repeticoes com bases sorteadas em [2, n-2]. */
    public static boolean provavelmentePrimo(long n, int k, Random rnd) {
        for (int i = 0; i < k; i++) {
            long a = 2 + (long) (rnd.nextDouble() * (n - 3));
            if (!passa(a, n)) {
                return false;
            }
        }
        return true;
    }

    /** Quantas bases a em [2, n-2] "mentem" (n composto, mas a^(n-1) = 1 mod n). */
    public static int mentirosas(long n) {
        int c = 0;
        for (long a = 2; a <= n - 2; a++) {
            if (passa(a, n)) {
                c++;
            }
        }
        return c;
    }

    public static long mdc(long a, long b) {
        return b == 0 ? a : mdc(b, a % b);
    }
}
