/** Fracao exata (para valores esperados sem arredondamento). */
public record Fracao(long num, long den) {

    public Fracao {
        if (den == 0) {
            throw new ArithmeticException("denominador zero");
        }
        if (den < 0) {
            num = -num;
            den = -den;
        }
        long g = mdc(Math.abs(num), den);
        if (g > 1) {
            num /= g;
            den /= g;
        }
    }

    public static Fracao de(long n) {
        return new Fracao(n, 1);
    }

    public Fracao mais(Fracao o) {
        return new Fracao(num * o.den + o.num * den, den * o.den);
    }

    public Fracao vezes(Fracao o) {
        return new Fracao(num * o.num, den * o.den);
    }

    public double valor() {
        return (double) num / den;
    }

    static long mdc(long a, long b) {
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        return a == 0 ? 1 : a;
    }

    @Override
    public String toString() {
        return den == 1 ? Long.toString(num) : num + "/" + den;
    }
}
