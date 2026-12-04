package edaa.portal.lab;

import edaa.portal.lab.Util.Barra;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** HyperLogLog com m = 2^b registradores. */
public final class HyperLogLogLab {
    private HyperLogLogLab() {
    }

    public record Ensaio(int numero, String estimativa, String erro, double erroRel) {
    }

    public record Resultado(int b, int m, long n, int repeticoes, String estimativa, String erroRel,
            String erroPadrao, String memoriaHll, String memoriaExata, List<Ensaio> ensaios, String erroMedio,
            String dentro1sigma, List<Barra> registradores) {
    }

    static final class Hll {
        final int b;
        final byte[] reg;

        Hll(int b) {
            this.b = b;
            this.reg = new byte[1 << b];
        }

        void adicionar(long x) {
            long h = espalhar(x);
            int j = (int) (h >>> (64 - b));
            int rho = Math.min(Long.numberOfLeadingZeros(h << b) + 1, 64 - b + 1);
            if (rho > reg[j]) {
                reg[j] = (byte) rho;
            }
        }

        double estimar() {
            int m = reg.length;
            double soma = 0;
            int vazios = 0;
            for (byte r : reg) {
                soma += Math.pow(2, -r);
                if (r == 0) {
                    vazios++;
                }
            }
            double alfa = m >= 128 ? 0.7213 / (1 + 1.079 / m) : m == 64 ? 0.709 : m == 32 ? 0.697 : 0.673;
            double e = alfa * m * m / soma;
            if (e <= 2.5 * m && vazios > 0) {
                e = m * Math.log((double) m / vazios);
            }
            return e;
        }
    }

    static long espalhar(long x) {
        x += 0x9E3779B97F4A7C15L;
        x = (x ^ (x >>> 30)) * 0xBF58476D1CE4E5B9L;
        x = (x ^ (x >>> 27)) * 0x94D049BB133111EBL;
        return x ^ (x >>> 31);
    }

    public static Resultado calcular(int b, long n, int repeticoes, long semente) {
        Random rnd = new Random(semente);
        int m = 1 << b;
        Hll principal = null;
        List<Ensaio> ensaios = new ArrayList<>();
        double somaAbs = 0;
        int dentro = 0;
        double sigma = 1.04 / Math.sqrt(m);
        int qtd = n <= 200_000 ? 20 : 8;
        for (int t = 0; t < qtd; t++) {
            Hll h = new Hll(b);
            long base = rnd.nextLong();
            for (long i = 0; i < n; i++) {
                for (int r = 0; r < (t == 0 ? repeticoes : 1); r++) {
                    h.adicionar(base + i); // repetir o mesmo dispositivo nao muda o registrador
                }
            }
            double est = h.estimar();
            double erro = (est - n) / n;
            somaAbs += Math.abs(erro);
            if (Math.abs(erro) <= sigma) {
                dentro++;
            }
            ensaios.add(new Ensaio(t + 1, Util.num(est, 0), (erro >= 0 ? "+" : "") + Util.pct(erro, 2), erro));
            if (t == 0) {
                principal = h;
            }
        }
        int[] hist = new int[66];
        int maxRho = 0;
        for (byte r : principal.reg) {
            hist[r]++;
            maxRho = Math.max(maxRho, r);
        }
        int maior = 1;
        for (int x : hist) {
            maior = Math.max(maior, x);
        }
        List<Barra> barras = new ArrayList<>();
        for (int r = 0; r <= maxRho; r++) {
            barras.add(new Barra("ρ = " + r, Integer.toString(hist[r]), 100.0 * hist[r] / maior, ""));
        }
        double est = principal.estimar();
        long bytesHll = (long) Math.ceil(m * 6 / 8.0);
        return new Resultado(b, m, n, repeticoes, Util.num(est, 0), Util.pct((est - n) / n, 2), Util.pct(sigma, 2),
                Util.num(bytesHll, 0) + " bytes", Util.num(n * 16.0 / 1e6, 2) + " MB", ensaios,
                Util.pct(somaAbs / qtd, 2), dentro + " de " + qtd, barras);
    }
}
