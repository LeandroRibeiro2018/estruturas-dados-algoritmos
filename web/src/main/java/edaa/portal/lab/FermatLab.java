package edaa.portal.lab;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Teste de Fermat com exponenciacao modular passo a passo. */
public final class FermatLab {
    private FermatLab() {
    }

    public static final long N_MAX = 1_000_000_000_000L;
    private static final long LIMITE_MENTIROSAS = 200_000;

    public record Passo(String potencia, BigInteger valor, int bit, String acumuladoExp, BigInteger acumulado) {
    }

    public record Base(long a, BigInteger resultado, boolean passa) {
    }

    public record Resultado(long n, long a, String binario, List<Passo> passos, BigInteger valor, boolean passa,
            String veredito, boolean primo, String fatoracao, boolean carmichael, String papelBase,
            Long mentirosas, Long bases, String fracaoMentirosas, List<Base> aleatorias, boolean aleatoriasDetectam,
            int k) {
    }

    public static Resultado calcular(long n, long a, int k, long semente) {
        BigInteger bn = BigInteger.valueOf(n);
        long e = n - 1;
        List<Passo> passos = new ArrayList<>();
        BigInteger base = BigInteger.valueOf(a).mod(bn);
        BigInteger acc = BigInteger.ONE;
        long expBase = 1;
        long expAcc = 0;
        long resto = e;
        while (resto > 0) {
            int bit = (int) (resto & 1);
            if (bit == 1) {
                acc = acc.multiply(base).mod(bn);
                expAcc += expBase;
            }
            passos.add(new Passo(a + "^" + expBase, base, bit, bit == 1 ? a + "^" + expAcc : "", bit == 1 ? acc : null));
            base = base.multiply(base).mod(bn);
            expBase *= 2;
            resto >>= 1;
        }
        boolean passa = acc.equals(BigInteger.ONE);
        List<Long> fatores = fatorar(n);
        boolean primo = fatores.size() == 1;
        boolean carmichael = !primo && carmichael(n, fatores);
        String papel;
        if (primo) {
            papel = passa ? "n é primo: toda base passa (Pequeno Teorema de Fermat)." : "?";
        } else if (passa) {
            papel = "MENTIROSA: n é composto, mas " + a + " diz \"provavelmente primo\".";
        } else {
            papel = "TESTEMUNHA: prova que n é composto.";
        }
        Long ment = null;
        Long bases = null;
        String fracao = null;
        if (n <= LIMITE_MENTIROSAS && n > 4) {
            long c = 0;
            for (long x = 2; x <= n - 2; x++) {
                if (BigInteger.valueOf(x).modPow(BigInteger.valueOf(n - 1), bn).equals(BigInteger.ONE)) {
                    c++;
                }
            }
            ment = c;
            bases = n - 3;
            fracao = Util.pct((double) c / (n - 3), 1);
        }
        Random rnd = new Random(semente);
        List<Base> aleat = new ArrayList<>();
        boolean detectou = false;
        for (int i = 0; i < k && n > 4; i++) {
            long x = 2 + (long) (rnd.nextDouble() * (n - 3));
            BigInteger r = BigInteger.valueOf(x).modPow(BigInteger.valueOf(n - 1), bn);
            boolean p = r.equals(BigInteger.ONE);
            aleat.add(new Base(x, r, p));
            if (!p) {
                detectou = true;
                break;
            }
        }
        return new Resultado(n, a, Long.toBinaryString(e), passos, acc, passa,
                passa ? "provavelmente primo" : "COMPOSTO (certeza)", primo, formatar(n, fatores), carmichael, papel,
                ment, bases, fracao, aleat, detectou, k);
    }

    static List<Long> fatorar(long n) {
        List<Long> f = new ArrayList<>();
        long m = n;
        for (long p = 2; p * p <= m; p++) {
            while (m % p == 0) {
                f.add(p);
                m /= p;
            }
        }
        if (m > 1) {
            f.add(m);
        }
        return f;
    }

    /** Criterio de Korselt: livre de quadrados e (p-1) | (n-1) para todo primo p | n. */
    static boolean carmichael(long n, List<Long> fatores) {
        if (fatores.size() < 2) {
            return false;
        }
        for (int i = 0; i < fatores.size(); i++) {
            long p = fatores.get(i);
            if (i > 0 && fatores.get(i - 1) == p) {
                return false;
            }
            if ((n - 1) % (p - 1) != 0) {
                return false;
            }
        }
        return true;
    }

    private static String formatar(long n, List<Long> f) {
        if (f.size() == 1) {
            return n + " é primo";
        }
        return n + " = " + String.join(" × ", f.stream().map(String::valueOf).toList());
    }
}
