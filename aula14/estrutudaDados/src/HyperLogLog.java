/**
 * HyperLogLog com m = 2^b registradores de 1 byte (Questao 7e).
 * Cada elemento e espalhado por um hash de 64 bits: os b primeiros bits
 * escolhem o registrador; o registrador guarda a maior posicao do primeiro
 * bit 1 vista no restante do hash.
 */
public class HyperLogLog {
    private final int b;
    private final int m;
    private final byte[] reg;

    public HyperLogLog(int b) {
        this.b = b;
        this.m = 1 << b;
        this.reg = new byte[m];
    }

    public int registradores() {
        return m;
    }

    public void adicionar(long elemento) {
        long h = espalhar(elemento);
        int j = (int) (h >>> (64 - b));
        long resto = h << b;
        int rho = Math.min(Long.numberOfLeadingZeros(resto) + 1, 64 - b + 1);
        if (rho > reg[j]) {
            reg[j] = (byte) rho;
        }
    }

    public double estimar() {
        double soma = 0;
        int vazios = 0;
        for (byte r : reg) {
            soma += Math.pow(2, -r);
            if (r == 0) {
                vazios++;
            }
        }
        double alfa = 0.7213 / (1 + 1.079 / m);
        double e = alfa * m * m / soma;
        if (e <= 2.5 * m && vazios > 0) {
            e = m * Math.log((double) m / vazios); // correcao para cardinalidades pequenas
        }
        return e;
    }

    /** SplitMix64: hash de 64 bits bem distribuido. */
    private static long espalhar(long x) {
        x += 0x9E3779B97F4A7C15L;
        x = (x ^ (x >>> 30)) * 0xBF58476D1CE4E5B9L;
        x = (x ^ (x >>> 27)) * 0x94D049BB133111EBL;
        return x ^ (x >>> 31);
    }
}
