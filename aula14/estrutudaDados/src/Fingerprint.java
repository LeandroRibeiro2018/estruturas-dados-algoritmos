/**
 * Questao 9 (problema original proposto): conciliacao de lotes de liquidacao
 * entre dois data centers por impressao digital polinomial (Monte Carlo).
 *
 * F_A(r) = soma_{i=0}^{n-1} a_i * r^i  (mod p), calculado por Horner.
 * Se F_A(r) != F_B(r) os lotes SAO diferentes (certeza). Se forem iguais,
 * os lotes sao "provavelmente iguais": o polinomio diferenca D = A - B, se
 * nao nulo, tem no maximo n-1 raizes modulo p, logo P(erro) <= (n-1)/p.
 */
public final class Fingerprint {
    private Fingerprint() {
    }

    public static long impressao(long[] a, long r, long p) {
        long h = 0;
        for (int i = a.length - 1; i >= 0; i--) {
            h = (h * r + a[i]) % p;
        }
        return h;
    }

    /** Forca bruta: quantos r em [0, p-1] fazem lotes diferentes colidirem. */
    public static int sorteiosRuins(long[] a, long[] b, long p) {
        int c = 0;
        for (long r = 0; r < p; r++) {
            if (impressao(a, r, p) == impressao(b, r, p)) {
                c++;
            }
        }
        return c;
    }
}
