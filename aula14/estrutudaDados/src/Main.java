import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final long SEMENTE = 14;

    public static void main(String[] args) {
        Ritmo.instalar();
        if (args.length > 0) {
            executarOpcaoUnica(args[0]);
            return;
        }
        int opcao;
        do {
            exibirMenu();
            opcao = lerInteiro("Escolha uma questao: ");
            try {
                executar(opcao);
                if (opcao != 0) {
                    pausar("\n[ENTER] para voltar ao menu...");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Entrada invalida: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void executarOpcaoUnica(String argumento) {
        try {
            executar(Integer.parseInt(argumento.trim()));
        } catch (NumberFormatException e) {
            System.out.println("Opcao invalida: '" + argumento + "'. Informe um numero de 0 a 9.");
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada invalida: " + e.getMessage());
        }
    }

    private static void exibirMenu() {
        System.out.println("\n=== Aula 14 — Algoritmos Probabilísticos (Centro Antifraude Pix) ===");
        System.out.println("1 - Modelando o risco: variaveis aleatorias e valor esperado");
        System.out.println("2 - Conta recebedora dominante: elemento popular (det. x Las Vegas x Monte Carlo)");
        System.out.println("3 - Ataque ao tempo de resposta: Quick Sort aleatorizado");
        System.out.println("4 - Assinatura das mensagens: teste de primalidade de Fermat");
        System.out.println("5 - Rede de contas-laranja: corte minimo com Karger");
        System.out.println("6 - Lista de chaves comprometidas: Bloom filter");
        System.out.println("7 - Monitoramento do fluxo: Count-Min Sketch e HyperLogLog");
        System.out.println("8 - Las Vegas, Monte Carlo ou aprendizado de maquina? (quadro-resumo)");
        System.out.println("9 - Projeto: conciliacao de lotes por impressao digital (problema original)");
        System.out.println("0 - Sair");
    }

    private static void executar(int opcao) {
        if (opcao != 0) {
            exibirDescricao(opcao);
            pausar("\n[ENTER] para executar o exercicio...");
        }
        switch (opcao) {
            case 1 -> questao1();
            case 2 -> questao2();
            case 3 -> questao3();
            case 4 -> questao4();
            case 5 -> questao5();
            case 6 -> questao6();
            case 7 -> questao7();
            case 8 -> questao8();
            case 9 -> questao9();
            case 0 -> System.out.println("Programa encerrado.");
            default -> System.out.println("Opcao inexistente.");
        }
    }

    private static void exibirDescricao(int opcao) {
        switch (opcao) {
            case 1 -> System.out.println("""

                    ---------------------------------------------------------
                    1) Modelando o risco
                    ---------------------------------------------------------
                    O que e: cada transacao e fraude com p = 0,002 (independente).
                    Indicadora Xi ~ Bernoulli(p); X = soma de 5.000 Xi; Y = numero
                    de inspecoes ate a 1a fraude ~ Geometrica(p); sorteio de 1 em
                    10.000 ~ Uniforme discreta; custo C de uma regra de bloqueio.
                    O que observar: E[X] = 10, E[Y] = 500, P(Y <= 100) ~ 18,1%,
                    E[C] = R$ 0,51 -> R$ 0,33 com a nova regra. A simulacao
                    confere os valores teoricos.
                    ---------------------------------------------------------""");
            case 2 -> System.out.println("""

                    ---------------------------------------------------------
                    2) Elemento popular (mais de n/5 ocorrencias)
                    ---------------------------------------------------------
                    O que e: janela com n = 15 contas recebedoras; popular se
                    aparece mais de 3 vezes. Tres versoes: deterministica (hash),
                    Las Vegas (sorteia ate acertar) e Monte Carlo (k tentativas).
                    Fonte de aleatoriedade: a posicao sorteada. Variavel aleatoria:
                    numero de tentativas (LV) / ocorrencia de erro (MC).
                    O que observar: C2 e popular (5 vezes); com os sorteios 3, 11,
                    6 o LV acha na 3a tentativa (45 comparacoes). E[tent.] = 3.
                    ---------------------------------------------------------""");
            case 3 -> System.out.println("""

                    ---------------------------------------------------------
                    3) Quick Sort aleatorizado (Las Vegas)
                    ---------------------------------------------------------
                    O que e: pivo fixo (ultimo) x pivo sorteado. Entrada crescente
                    e o pior caso do pivo fixo: n(n-1)/2 comparacoes.
                    Fonte de aleatoriedade: o indice do pivo. Variavel aleatoria:
                    numero de comparacoes (tempo); a saida e sempre ordenada.
                    O que observar: E[C(2)] = 1, E[C(3)] = 8/3, E[C(4)] = 29/6;
                    P(pior caso, n = 10) = 2^9/10! ~ 0,0141%.
                    ---------------------------------------------------------""");
            case 4 -> System.out.println("""

                    ---------------------------------------------------------
                    4) Teste de primalidade de Fermat (Monte Carlo)
                    ---------------------------------------------------------
                    O que e: se a^(n-1) mod n != 1, n e composto (certeza);
                    se = 1, "provavelmente primo". Fonte de aleatoriedade: a base
                    a. Variavel aleatoria: a base ser testemunha ou mentirosa.
                    O que observar: 221 com a = 2 (testemunha) e a = 21 (mentirosa);
                    341 pseudoprimo na base 2; 561 (Carmichael) passa para toda
                    base coprima. Para nao-Carmichael, k = 80 -> erro <= 2^-80.
                    ---------------------------------------------------------""");
            case 5 -> System.out.println("""

                    ---------------------------------------------------------
                    5) Corte minimo com o algoritmo de Karger (Monte Carlo)
                    ---------------------------------------------------------
                    O que e: dois K4 (A,B,C,D e E,F,G,H) ligados por D-E e C-F.
                    Contrai arestas ate sobrarem 2 supervertices.
                    Fonte de aleatoriedade: a aresta contraida. Variavel
                    aleatoria: tamanho do corte devolvido (pode ser > minimo).
                    O que observar: corte minimo = 2; a 1a sequencia o encontra,
                    a 2a o perde ao contrair D-E e devolve um corte de 6.
                    P(sucesso) >= 1/28; 127 repeticoes -> falha <= 1%.
                    ---------------------------------------------------------""");
            case 6 -> System.out.println("""

                    ---------------------------------------------------------
                    6) Bloom filter (m = 16, k = 3)
                    ---------------------------------------------------------
                    O que e: K1..K4 inseridos; consultas K2, Q1, Q2.
                    Erro unilateral: "nao esta" e garantido; "esta" pode ser
                    falso positivo.
                    O que observar: 9 bits ligados; K2 verdadeiro positivo, Q1
                    negativo garantido, Q2 falso positivo. Dimensionamento para
                    10 milhoes de chaves a 1%: ~ 95,9 Mbit (~ 12 MB) e k = 7.
                    ---------------------------------------------------------""");
            case 7 -> System.out.println("""

                    ---------------------------------------------------------
                    7) Count-Min Sketch (d = 3, w = 5) e HyperLogLog
                    ---------------------------------------------------------
                    O que e: 12 transferencias (X:6, Y:3, Z:2, W:1) no sketch;
                    estimativa = minimo das linhas (nunca subestima).
                    HyperLogLog: numero de dispositivos distintos por conta.
                    O que observar: X estimado 7, Z 3, V (ausente) 3; Y e W
                    exatos. Erro padrao do HLL com m = 1.024: 3,25%.
                    ---------------------------------------------------------""");
            case 8 -> System.out.println("""

                    ---------------------------------------------------------
                    8) Quadro-resumo para a diretoria
                    ---------------------------------------------------------
                    O que e: tabela tipo x aleatoriedade x falha x erro x custo;
                    conversao Las Vegas -> Monte Carlo (Markov) e o caminho
                    inverso; ML x algoritmo probabilistico; NP-dificil; criterios
                    para aceitar erro em sistema financeiro.
                    ---------------------------------------------------------""");
            case 9 -> System.out.println("""

                    ---------------------------------------------------------
                    9) Projeto: conciliacao de lotes entre data centers
                    ---------------------------------------------------------
                    O que e: problema original. Dois data centers precisam
                    confirmar que o lote de liquidacao e identico sem trafegar
                    o lote inteiro: comparam F(r) = soma a_i r^i mod p com r
                    sorteado (Monte Carlo, erro unilateral <= (n-1)/p).
                    O que observar: a soma simples nao detecta a troca de ordem;
                    a impressao digital detecta. Apenas 2 dos 10.007 valores de r
                    colidem (limite teorico: 7).
                    ---------------------------------------------------------""");
            default -> { }
        }
    }

    // ------------------------------------------------------------------ Q1
    private static void questao1() {
        double p = 0.002;
        int n = 5000;

        secao("a) Espaco amostral e variavel indicadora");
        System.out.println("Omega = {legitima, fraudulenta}; evento F = {fraudulenta}, P(F) = p = 0,002.");
        System.out.println("Xi = 1 se a i-esima transacao e fraudulenta, 0 caso contrario.");
        System.out.println("Xi ~ Bernoulli(0,002): P(Xi=1) = 0,002 e P(Xi=0) = 0,998; E[Xi] = p = 0,002.");

        secao("b) E[X] pela linearidade");
        System.out.printf("E[X] = soma E[Xi] = %d x %.3f = %.0f fraudes esperadas no lote.%n", n, p, n * p);
        System.out.println("A independencia NAO e necessaria: E[soma] = soma E vale para quaisquer variaveis.");
        System.out.println("(Ela seria necessaria para Var[X] = n.p.(1-p) e para dizer que X ~ Binomial(5000; 0,002).)");

        secao("c) Primeira fraude: Y ~ Geometrica(p)");
        double ate100 = 1 - Math.pow(1 - p, 100);
        System.out.println("P(Y = k) = (1 - p)^(k-1) . p = 0,998^(k-1) . 0,002,  k = 1, 2, 3, ...");
        System.out.printf("E[Y] = 1/p = 1/0,002 = %.0f inspecoes%n", 1 / p);
        System.out.printf("P(Y <= 100) = 1 - 0,998^100 = 1 - %.6f = %.6f ~ %.2f%% (4 casas)%n",
                Math.pow(1 - p, 100), ate100, 100 * ate100);

        secao("d) Sorteio de auditoria: Uniforme discreta em {1, ..., 10.000}");
        System.out.println("P(transacao especifica) = 1/10.000 = 0,0001 = 0,01%");

        secao("e) Custo C da regra atual");
        double[] prob = {0.0100, 0.0004, 0.9896};
        double[] custo = {3, 1200, 0};
        double soma = prob[0] + prob[1] + prob[2];
        double ec = prob[0] * custo[0] + prob[1] * custo[1];
        System.out.printf("Probabilidades nao negativas e soma = 0,0100 + 0,0004 + 0,9896 = %.4f -> distribuicao valida%n", soma);
        System.out.printf("E[C] = 0,0100 x 3 + 0,0004 x 1.200 + 0,9896 x 0 = 0,03 + 0,48 = R$ %.2f por transacao%n", ec);
        System.out.printf("Custo diario esperado (10^6 transacoes): R$ %,.2f%n", ec * 1_000_000);

        secao("f) Nova regra: FN pela metade, FP triplicado");
        double fp = 0.03;
        double fn = 0.0002;
        double ec2 = fp * 3 + fn * 1200;
        System.out.printf("FP = 0,0300 (custo 3), FN = 0,0002 (custo 1.200), corretas = %.4f%n", 1 - fp - fn);
        System.out.printf("E[C] = 0,09 + 0,24 = R$ %.2f por transacao -> R$ %,.2f por dia (economia de R$ %,.2f)%n",
                ec2, ec2 * 1_000_000, (ec - ec2) * 1_000_000);
        System.out.println("O valor esperado favorece a regra, mas nao basta: clientes legitimos bloqueados sobem de");
        System.out.println("10.000 para 30.000 por dia (atrito, reclamacoes, abandono, risco regulatorio), o custo de");
        System.out.println("R$ 3 por FP e uma estimativa, e E[C] ignora a variancia/cauda (uma fraude grande isolada).");
        System.out.println("Decisao deve considerar tambem capacidade de atendimento, experiencia do cliente e risco.");

        secao("Conferencia por simulacao (semente fixa)");
        Random rnd = new Random(SEMENTE);
        int lotes = 2000;
        long total = 0;
        for (int l = 0; l < lotes; l++) {
            for (int i = 0; i < n; i++) {
                if (rnd.nextDouble() < p) {
                    total++;
                }
            }
        }
        int ensaios = 20000;
        long somaY = 0;
        int ateCem = 0;
        for (int e = 0; e < ensaios; e++) {
            int y = 1;
            while (rnd.nextDouble() >= p) {
                y++;
            }
            somaY += y;
            if (y <= 100) {
                ateCem++;
            }
        }
        System.out.printf("Media de fraudes em %d lotes: %.3f (teorico 10)%n", lotes, (double) total / lotes);
        System.out.printf("Media de Y em %d ensaios: %.1f (teorico 500) | P(Y <= 100) empirica: %.4f (teorico %.4f)%n",
                ensaios, (double) somaY / ensaios, (double) ateCem / ensaios, ate100);
    }

    // ------------------------------------------------------------------ Q2
    private static final String[] JANELA = {
        "C7", "C2", "C9", "C2", "C4", "C2", "C1", "C2", "C3", "C5", "C8", "C6", "C2", "C9", "C0"
    };

    private static void questao2() {
        String[] a = JANELA;
        int n = a.length;
        System.out.println("Janela (n = 15): " + String.join(" ", a));
        System.out.println("Popular: mais de n/5 = 15/5 = 3 ocorrencias, ou seja, pelo menos 4.");

        secao("a) popular-Deterministico (tabela hash)");
        Map<String, Integer> cont = Popular.contarTodos(a);
        cont.forEach((k, v) -> System.out.printf("  %s: %d%s%n", k, v, Popular.ehPopular(v, n) ? "  <- popular" : ""));
        System.out.println("Conta popular: " + Popular.deterministico(a));
        System.out.println("Tempo O(n) esperado (n insercoes/atualizacoes O(1) esperado na hash + 1 varredura).");
        System.out.println("Espaco adicional O(k), k = contas distintas (aqui 10), no pior caso O(n).");

        secao("b) popular-LasVegas com os sorteios 3, 11, 6, 2, ...");
        Popular lv = new Popular();
        String achou = lv.lasVegas(a, Popular.sequencia(3, 11, 6, 2), Integer.MAX_VALUE, true);
        System.out.printf("Encontrada %s na tentativa %d; total de %d comparacoes de elementos (%d x n = %d x 15)%n",
                achou, lv.tentativas(), lv.comparacoes(), lv.tentativas(), lv.tentativas());
        System.out.println("(mais 3 comparacoes do contador com n/5, uma por tentativa)");

        secao("c) Probabilidade de sucesso e numero esperado de tentativas");
        int c2 = cont.get("C2");
        System.out.printf("P(sucesso) = %d/15 = 1/3 ~ 0,3333 (33,33%%)%n", c2);
        System.out.println("Tentativas T ~ Geometrica(1/3): E[T] = 1/(1/3) = 3 tentativas -> 3n = 45 comparacoes esperadas.");
        System.out.println("O limite da aula (5 tentativas) usa o PIOR caso: o popular aparece pouco mais de n/5,");
        System.out.println("entao p > 1/5 e E[T] < 5. Aqui C2 aparece 5 vezes (1/3 > 1/5), por isso E[T] = 3 < 5.");

        secao("d) popular-MonteCarlo no pior caso (p = 1/5)");
        System.out.printf("k = 10: P(erro) = (4/5)^10 = %.6f ~ %.2f%%%n", Math.pow(0.8, 10), 100 * Math.pow(0.8, 10));
        int k1 = (int) Math.ceil(Math.log(0.01) / Math.log(0.8));
        int k2 = (int) Math.ceil(Math.log(0.001) / Math.log(0.8));
        System.out.printf("Erro <= 1%%:   k >= ln(0,01)/ln(0,8)  = %.3f -> k = %d  (0,8^%d = %.5f)%n",
                Math.log(0.01) / Math.log(0.8), k1, k1, Math.pow(0.8, k1));
        System.out.printf("Erro <= 0,1%%: k >= ln(0,001)/ln(0,8) = %.3f -> k = %d  (0,8^%d = %.6f)%n",
                Math.log(0.001) / Math.log(0.8), k2, k2, Math.pow(0.8, k2));
        double e20 = Math.pow(0.8, 20);
        System.out.printf("k = 20: P(erro) = 0,8^20 = %.6f -> acerto = %.4f%% : \"99%%\" e APROXIMADO (fica abaixo de 99%%;%n",
                e20, 100 * (1 - e20));
        System.out.println("e um limite de pior caso — numa janela como esta, com p = 1/3, o acerto seria bem maior).");

        secao("e) Janela SEM conta popular");
        String[] semPopular = {"C1", "C2", "C3", "C4", "C5", "C6", "C7", "C8", "C9", "C0", "C1", "C2", "C3", "C4", "C5"};
        System.out.println("Exemplo: " + String.join(" ", semPopular) + " (cada conta no maximo 2 vezes)");
        System.out.println("Deterministico: " + Popular.deterministico(semPopular) + " -> responde corretamente \"nao ha\".");
        Popular lv2 = new Popular();
        Random r = new Random(SEMENTE);
        String x = lv2.lasVegas(semPopular, () -> r.nextInt(semPopular.length), 1000, false);
        System.out.println("Las Vegas: " + x + " apos " + lv2.tentativas()
                + " tentativas (interrompido pelo limite de seguranca) -> sem limite, NAO TERMINA.");
        Popular mc = new Popular();
        System.out.println("Monte Carlo (k = 10): " + mc.monteCarlo(semPopular, () -> r.nextInt(semPopular.length), 10, false)
                + " -> \"nao ha\", que aqui esta certo.");
        System.out.println("Modificacao (erro unilateral): antes de responder \"X e popular\", CONTAR as ocorrencias");
        System.out.println("de X em O(n) e so declarar se c > n/5 (e o que contar() faz). Assim \"X e popular\" e sempre");
        System.out.println("correta; continua sujeita a erro apenas a resposta \"nao ha popular\" (prob. <= (4/5)^k).");

        secao("f) [IAG + curadoria] simulacao de 10.000 execucoes (codigo Java de referencia)");
        Random rnd = new Random(SEMENTE);
        int execucoes = 10_000;
        int menor = Integer.MAX_VALUE;
        int maior = Integer.MIN_VALUE;
        int[] freq = new int[n];
        long somaTent = 0;
        for (int e = 0; e < execucoes; e++) {
            Popular p = new Popular();
            p.lasVegas(a, () -> rnd.nextInt(n), Integer.MAX_VALUE, false);
            somaTent += p.tentativas();
        }
        int erros = 0;
        for (int e = 0; e < execucoes; e++) {
            Popular p = new Popular();
            String res = p.monteCarlo(a, () -> {
                int i = rnd.nextInt(n);
                freq[i]++;
                return i;
            }, 3, false);
            if (res == null) {
                erros++;
            }
        }
        for (int i = 0; i < n; i++) {
            if (freq[i] > 0) {
                menor = Math.min(menor, i);
                maior = Math.max(maior, i);
            }
        }
        System.out.printf("Las Vegas: media empirica de tentativas = %.4f (teorico 3)%n", (double) somaTent / execucoes);
        System.out.printf("Monte Carlo k=3: taxa de erro empirica = %.4f (teorico (2/3)^3 = 8/27 = %.4f)%n",
                (double) erros / execucoes, 8.0 / 27);
        System.out.printf("Indices sorteados: de %d a %d (base 0, rnd.nextInt(n) cobre 0..n-1 sem excluir ninguem)%n",
                menor, maior);
        System.out.println("Na curadoria do codigo Python, verificar: random.randrange(n) ou randint(0, n-1) (base 0);");
        System.out.println("randint(0, n) gera IndexError ocasional; randint(1, n) sem \"- 1\" nunca sorteia a 1a posicao");
        System.out.println("e estoura na ultima. Registrar prompt, resposta e esta validacao no relatorio.");
    }

    // ------------------------------------------------------------------ Q3
    private static void questao3() {
        Random rnd = new Random(SEMENTE);
        QuickSortAleatorizado qs = new QuickSortAleatorizado(rnd);

        secao("a) Entrada crescente com pivo fixo (ultimo elemento)");
        int n = 2000;
        int[] ordenado = new int[n];
        for (int i = 0; i < n; i++) {
            ordenado[i] = i + 1;
        }
        qs.ordenarPivoFixo(ordenado.clone());
        System.out.printf("n = %d em ordem crescente: %,d comparacoes = n(n-1)/2 = %,d%n", n, qs.comparacoes(),
                (long) n * (n - 1) / 2);
        System.out.println("O ultimo elemento e sempre o MAIOR: a particao fica (n-1, 0), T(n) = T(n-1) + Theta(n) = Theta(n^2).");
        System.out.println("Ataque de complexidade algoritmica: o caso medio e Theta(n log n), mas o adversario conhece a");
        System.out.println("regra deterministica do pivo e escolhe a entrada que provoca o pior caso, sobrecarregando o");
        System.out.println("motor e abrindo a janela em que transacoes passam sem analise completa.");

        secao("b) particionaAleatorizado");
        System.out.println("Sorteia i uniforme em [p, r], troca A[i] com A[r] e chama o particiona normal.");
        System.out.println("Las Vegas: a saida e SEMPRE o vetor ordenado; so o tempo varia. Variavel aleatoria: o numero");
        System.out.println("de comparacoes (tempo) T(n), que depende dos pivos sorteados, nao da ordem da entrada.");
        long soma = 0;
        int rep = 20;
        for (int k = 0; k < rep; k++) {
            qs.ordenarAleatorizado(ordenado.clone());
            soma += qs.comparacoes();
        }
        double hn = 0;
        for (int i = 1; i <= n; i++) {
            hn += 1.0 / i;
        }
        System.out.printf("Mesma entrada crescente, aleatorizado (media de %d execucoes): %,d comparacoes%n", rep, soma / rep);
        System.out.printf("Teorico: E[C(n)] = 2(n+1)H_n - 4n = %,.0f  (~ 1,39 n log2 n)%n", 2 * (n + 1) * hn - 4 * n);

        secao("c) Deducao de E[T(n)]");
        System.out.println("T(n) = T(k) + T(n-k) + Theta(n), com k uniforme: P(k) = 1/n.");
        System.out.println("E[T(n)] = E[T(k) + T(n-k)] + Theta(n)                 <- LINEARIDADE do valor esperado");
        System.out.println("        = soma_k (1/n) (E[T(k)] + E[T(n-k)]) + Theta(n)  (esperanca condicionada em k)");
        System.out.println("        = (1/n) soma E[T(k)] + (1/n) soma E[T(n-k)] + Theta(n)");
        System.out.println("        = (2/n) soma_k E[T(k)] + Theta(n)            (as duas somas tem os mesmos termos)");
        System.out.println("Solucao: E[T(n)] = O(n log n).");

        secao("d) Numero esperado EXATO de comparacoes (particao com m-1 comparacoes)");
        System.out.println("C(0) = C(1) = 0;  C(n) = (n-1) + (2/n) soma_{k=0}^{n-1} C(k)");
        Fracao[] c = QuickSortAleatorizado.esperado(10);
        for (int m = 2; m <= 4; m++) {
            System.out.printf("  n = %d: E[C] = %-5s ~ %.4f   pior caso n(n-1)/2 = %d%n", m, c[m], c[m].valor(), m * (m - 1) / 2);
        }
        System.out.println("  n=3: 2 + (2/3)(0+0+1) = 8/3;  n=4: 3 + (2/4)(0+0+1+8/3) = 3 + 11/6 = 29/6");
        conferirEsperado(rnd, 4, c[4]);

        secao("e) Probabilidade do pior caso para n = 10");
        System.out.println("Em cada subvetor de tamanho m o pivo precisa ser o menor ou o maior: 2/m.");
        System.out.println("P = (2/10)(2/9)(2/8)...(2/2) = 2^9 / 10! = 512/3.628.800 = 2/14.175");
        double pior = 512.0 / 3628800;
        System.out.printf("  = %.7f ~ %.4f%% (cerca de 1 em %,.0f)%n", pior, 100 * pior, 1 / pior);
        int ensaios = 1_000_000;
        int piores = 0;
        for (int e = 0; e < ensaios; e++) {
            int[] v = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
            qs.ordenarAleatorizado(v);
            if (qs.sempreExtremo()) {
                piores++;
            }
        }
        System.out.printf("Simulacao: %d piores casos em %,d execucoes -> %.7f%n", piores, ensaios, (double) piores / ensaios);
        System.out.println("O ataque deixa de funcionar: mesmo enviando a entrada crescente, o fraudador so provoca o pior");
        System.out.println("caso se os sorteios do servidor cooperarem, o que acontece ~1 vez em 7.000 (e cai muito com n).");

        secao("f) A aleatorizacao eliminou o pior caso?");
        System.out.println("Nao: o pior caso Theta(n^2) continua possivel, mas deixou de pertencer a uma ENTRADA. Pior caso");
        System.out.println("de uma entrada = entrada que sempre gera Theta(n^2) (pivo fixo + vetor ordenado). Pior caso sobre");
        System.out.println("as escolhas aleatorias = sequencia azarada de pivos, que ocorre com probabilidade minima para");
        System.out.println("QUALQUER entrada. Como o adversario nao controla (nem preve) os sorteios, o tempo esperado e");
        System.out.println("O(n log n) para toda entrada; ele so poderia atacar se o gerador fosse previsivel (semente fixa).");
    }

    private static void conferirEsperado(Random rnd, int n, Fracao teorico) {
        QuickSortAleatorizado q = new QuickSortAleatorizado(rnd);
        int ensaios = 200_000;
        long soma = 0;
        for (int e = 0; e < ensaios; e++) {
            int[] v = new int[n];
            for (int i = 0; i < n; i++) {
                v[i] = i;
            }
            q.ordenarAleatorizado(v);
            soma += q.comparacoes();
        }
        System.out.printf("  Simulacao n = %d (%,d execucoes): media %.4f (exato %.4f)%n", n, ensaios,
                (double) soma / ensaios, teorico.valor());
    }

    // ------------------------------------------------------------------ Q4
    private static void questao4() {
        secao("a) n = 221 = 13 x 17,  n - 1 = 220 = 11011100 (binario) = 128+64+16+8+4");
        tracarFermat(2, 221);
        tracarFermat(21, 221);
        System.out.println("a = 2: resultado != 1 -> \"COMPOSTO\" (correto): 2 e TESTEMUNHA.");
        System.out.println("a = 21: resultado = 1 -> \"provavelmente primo\" (errado): 21 e MENTIROSA.");
        System.out.printf("Mentirosas de 221 em [2, 219]: %d de 218 bases%n", Fermat.mentirosas(221));

        secao("b) n = 341 = 11 x 31,  n - 1 = 340");
        tracarFermat(2, 341);
        tracarFermat(3, 341);
        System.out.println("Pseudoprimo de Fermat na base 2: composto com 2^(n-1) = 1 mod n (341 e o menor deles).");
        int ment341 = Fermat.mentirosas(341);
        System.out.printf("Repetir com bases sorteadas resolve: 341 tem %d mentirosas em 338 bases (%.1f%%); como 341 nao%n",
                ment341, 100.0 * ment341 / 338);
        System.out.println("e de Carmichael, pelo menos metade das bases coprimas e testemunha -> erro <= (1/2)^k.");

        secao("c) n = 561 = 3 x 11 x 17 (numero de Carmichael)");
        tracarFermat(2, 561);
        tracarFermat(5, 561);
        System.out.println("Carmichael: composto com a^(n-1) = 1 mod n para TODA base a coprima com n (Korselt: n livre de");
        System.out.println("quadrados e (p-1) | (n-1) para cada primo p | n: 2|560, 10|560, 16|560).");
        System.out.println("Logo toda base coprima e mentirosa: repetir com bases coprimas nao reduz o erro (fica 100%).");
        int coprimas = 0;
        int detectam = 0;
        for (long b = 2; b <= 559; b++) {
            if (Fermat.mdc(b, 561) == 1) {
                coprimas++;
            } else if (!Fermat.passa(b, 561)) {
                detectam++;
            }
        }
        System.out.printf("Em [2, 559]: %d bases coprimas (todas passam) e %d bases NAO coprimas (todas detectam).%n",
                coprimas, detectam);
        System.out.printf("So detecta se sortear base multipla de 3, 11 ou 17 (mdc(a, 561) > 1): %d/558 ~ %.1f%% por sorteio.%n",
                detectam, 100.0 * detectam / 558);

        secao("d) Erro unilateral e numero de repeticoes");
        System.out.println("\"COMPOSTO\" e sempre correta (a testemunha e um certificado). \"Provavelmente primo\" pode errar.");
        System.out.println("Nao-Carmichael: <= metade das bases sao mentirosas -> P(erro) <= (1/2)^k.");
        System.out.println("(1/2)^k <= 2^-80  =>  k >= 80 repeticoes.");
        Random rnd = new Random(SEMENTE);
        int ensaios = 100_000;
        int erros = 0;
        for (int e = 0; e < ensaios; e++) {
            if (Fermat.provavelmentePrimo(341, 3, rnd)) {
                erros++;
            }
        }
        System.out.printf("Simulacao (341, k = 3): erro empirico %.5f <= (1/2)^3 = 0,125%n", (double) erros / ensaios);

        secao("e) Complexidade");
        System.out.println("b = numero de bits de n. a^(n-1) mod n por quadrados sucessivos: O(b) multiplicacoes modulares;");
        System.out.println("cada uma O(b^2) com o algoritmo escolar -> O(b^3) por base; com k bases: O(k . b^3).");
        System.out.println("Polinomial no TAMANHO de n (bits), ao contrario da divisao por tentativa, O(sqrt(n)) = O(2^(b/2)).");

        secao("f) [IAG + curadoria] Checklist para validar a resposta da IAG");
        System.out.println("- Menciona numeros de Carmichael (561, 1105, 1729...) e que Fermat nao os detecta?");
        System.out.println("- Indica alternativa: Miller-Rabin (padrao na pratica: OpenSSL, FIPS 186-5), que nao tem");
        System.out.println("  \"Carmichael\": para todo composto ao menos 3/4 das bases sao testemunhas -> erro <= 4^-k.");
        System.out.println("- Cita Baillie-PSW (Miller-Rabin base 2 + Lucas forte) como combinacao sem contraexemplo conhecido;");
        System.out.println("  AKS e deterministico e polinomial, mas lento demais na pratica.");
        System.out.println("- Lembra que a fonte de aleatoriedade deve ser um CSPRNG e que primos sao gerados por bibliotecas");
        System.out.println("  auditadas. Registrar prompt, resposta e o que foi conferido em fontes primarias.");
    }

    private static void tracarFermat(long a, long n) {
        List<String> passos = new ArrayList<>();
        long r = Fermat.potencia(a, n - 1, n, passos);
        System.out.printf("%d^%d mod %d (quadrados sucessivos):%n", a, n - 1, n);
        passos.forEach(System.out::println);
        System.out.printf("  => %d^%d mod %d = %d  -> %s%n", a, n - 1, n, r, r == 1 ? "provavelmente primo" : "COMPOSTO");
    }

    // ------------------------------------------------------------------ Q5
    private static Karger grafoLaranja() {
        return new Karger("A,B,C,D,E,F,G,H",
                "A-B", "A-C", "A-D", "B-C", "B-D", "C-D",
                "E-F", "E-G", "E-H", "F-G", "F-H", "G-H",
                "D-E", "C-F");
    }

    private static void questao5() {
        Karger g = grafoLaranja();
        secao("a) Grafo, |V|, |E| e corte minimo");
        System.out.println("""
                   A ------- B              G ------- H
                   | \\     / |              | \\     / |
                   |   \\ /   |              |   \\ /   |
                   |   / \\   |              |   / \\   |
                   | /     \\ |              | /     \\ |
                   C ------- D ------------ E ------- F
                   |                                  |
                   +----------------------------------+   (C-F)
                dois K4 completos: {A,B,C,D} e {E,F,G,H}; pontes D-E e C-F""");
        System.out.printf("|V| = %d, |E| = %d%n", g.numVertices(), g.numArestas());
        int[] fb = g.cortesPorForcaBruta();
        System.out.printf("Forca bruta sobre os 127 cortes: minimo = %d (%d corte com esse tamanho), proximo menor = %d%n",
                fb[0], fb[1], fb[2]);
        System.out.println("Corte minimo {A,B,C,D} | {E,F,G,H}, arestas D-E e C-F (tamanho 2).");
        System.out.println("Justificativa: qualquer outro corte separa vertices de um mesmo K4; dividir um K4 em partes de");
        System.out.println("tamanhos 1+3 custa 3 arestas e 2+2 custa 4. Logo todo outro corte tem >= 3 arestas.");
        System.out.println("Significado: D e C sao as unicas contas que ligam os grupos — o elo minimo entre a rede ja");
        System.out.println("confirmada e a investigada; prioridade para investigar/bloquear essas transferencias.");

        secao("b) Contracoes A-B, C-D, A-C, E-F, G-H, E-G");
        executarSequencia(g, "A-B", "C-D", "A-C", "E-F", "G-H", "E-G");
        System.out.println("Corte obtido: tamanho 2 = corte minimo.");

        secao("c) Contracoes A-B, D-E, C-F, A-C, E-G, G-H");
        executarSequencia(g, "A-B", "D-E", "C-F", "A-C", "E-G", "G-H");
        System.out.println("Corte obtido: tamanho 6 (nao minimo). O corte minimo foi PERDIDO na 2a contracao (D-E):");
        System.out.println("D-E pertence ao corte minimo; ao contrai-la, D e E ficam juntos e esse corte deixa de existir.");

        secao("d) Probabilidade de sucesso e repeticoes");
        int n = g.numVertices();
        double ps = 2.0 / (n * (n - 1));
        int r = (int) Math.ceil(Math.log(0.01) / Math.log(1 - ps));
        System.out.printf("P(sucesso) >= 2/(n(n-1)) = 2/56 = 1/28 ~ %.4f (%.2f%%)%n", ps, 100 * ps);
        System.out.printf("(1 - 1/28)^r <= 0,01  =>  r >= ln(0,01)/ln(27/28) = %.2f  =>  r = %d repeticoes%n",
                Math.log(0.01) / Math.log(1 - ps), r);
        System.out.printf("(com a aproximacao e^(-r/28) <= 0,01: r >= 28 ln 100 = %.1f -> 129)%n", 28 * Math.log(100));
        Random rnd = new Random(SEMENTE);
        int execucoes = 100_000;
        int sucesso = 0;
        for (int e = 0; e < execucoes; e++) {
            if (g.executarAleatorio(rnd) == 2) {
                sucesso++;
            }
        }
        System.out.printf("Simulacao: %,d execucoes, sucesso empirico %.4f (o limite 1/28 e pessimista para este grafo)%n",
                execucoes, (double) sucesso / execucoes);

        secao("e) Em que sentido o Karger erra");
        System.out.println("Todo resultado e um corte VALIDO, entao nunca e menor que o minimo; pode ser MAIOR (item c).");
        System.out.println("Monte Carlo com erro unilateral: a resposta pode estar errada so \"para cima\"; repetindo e");
        System.out.println("guardando o menor corte, a probabilidade de erro cai como (1 - 2/(n(n-1)))^r.");

        secao("f) Limitacao: corte minimo que so isola uma conta legitima");
        Karger h = new Karger("A,B,C,D,L", "A-B", "A-C", "A-D", "B-C", "B-D", "C-D", "A-L");
        int[] fh = h.cortesPorForcaBruta();
        System.out.printf("Exemplo: K4 de laranjas {A,B,C,D} + conta legitima L com uma unica transferencia A-L.%n");
        System.out.printf("Corte minimo = %d: {L} | {A,B,C,D}. O algoritmo \"separa\" a conta inocente com poucas%n", fh[0]);
        System.out.println("transacoes — o que nao diz nada sobre a quadrilha. Tornam o modelo util: pesos (valor, frequencia,");
        System.out.println("recencia), corte minimo com restricao de tamanho/balanceado, rotulos (contas confirmadas como");
        System.out.println("fonte/sumidouro -> corte s-t), atributos (idade da conta, dispositivos, horario, KYC).");
    }

    private static void executarSequencia(Karger g, String... contracoes) {
        g.reiniciar();
        System.out.printf("Inicio: %s | arestas: %d%n", g.supervertices(), g.arestasRestantes());
        for (String c : contracoes) {
            String[] uv = c.split("-");
            int lacos = g.contrair(uv[0], uv[1]);
            System.out.printf("Contrai %s: %s | arestas: %d (laços removidos: %d)%n", c, g.supervertices(),
                    g.arestasRestantes(), lacos);
        }
        System.out.println("Arestas do corte: " + g.arestasDoCorte());
    }

    // ------------------------------------------------------------------ Q6
    private static void questao6() {
        int[][] chaves = {{1, 5, 12}, {3, 5, 9}, {0, 7, 12}, {9, 10, 14}};
        int[] q1 = {2, 5, 9};
        int[] q2 = {1, 7, 14};
        BloomFilter bf = new BloomFilter(16, false);

        secao("a) Insercao de K1..K4 (m = 16, k = 3)");
        for (int i = 0; i < chaves.length; i++) {
            bf.inserir(chaves[i]);
            System.out.printf("K%d -> posicoes %d, %d, %d%n", i + 1, chaves[i][0], chaves[i][1], chaves[i][2]);
        }
        System.out.println(bf.vetor());
        System.out.println("Bits ligados: {0, 1, 3, 5, 7, 9, 10, 12, 14} -> " + bf.bitsLigados() + " de 16");

        secao("b) Consultas");
        consultar(bf, "K2", chaves[1], "VERDADEIRO POSITIVO (K2 foi inserida)");
        consultar(bf, "Q1", q1, "NEGATIVO GARANTIDO (bit 2 = 0)");
        consultar(bf, "Q2", q2, "FALSO POSITIVO (bits 1, 7, 14 ligados por K1, K3, K4)");

        secao("c) Probabilidade de falso positivo");
        double formula = Math.pow(1 - Math.exp(-3.0 * 4 / 16), 3);
        double empirica = Math.pow(bf.bitsLigados() / 16.0, 3);
        System.out.printf("Formula: (1 - e^(-kn/m))^k = (1 - e^(-0,75))^3 = (1 - %.4f)^3 = %.4f ~ %.2f%%%n",
                Math.exp(-0.75), formula, 100 * formula);
        System.out.printf("Empirica: (9/16)^3 = 729/4096 = %.4f ~ %.2f%%  (4 casas)%n", empirica, 100 * empirica);
        System.out.println("A empirica e maior porque a formula e uma media; aqui houve poucas colisoes (5 e 12, 9 duas vezes),");
        System.out.println("e com m = 16 o filtro esta muito cheio. Nunca ha falso negativo: inserir so LIGA bits e nenhum bit");
        System.out.println("e desligado; se a chave foi inserida, seus k bits estao em 1 e a consulta responde \"talvez\".");

        secao("d) Dimensionamento: n = 10 milhoes, p = 1%");
        double n = 10_000_000;
        double m = -n * Math.log(0.01) / Math.pow(Math.log(2), 2);
        double k = m / n * Math.log(2);
        System.out.printf("m = -n ln(p)/(ln 2)^2 = 10^7 x 4,6052 / 0,4805 = %,.0f bits (%.2f bits/chave)%n", m, m / n);
        System.out.printf("  = %,.0f bytes ~ %.2f MB (%.2f MiB)%n", m / 8, m / 8 / 1e6, m / 8 / (1 << 20));
        System.out.printf("k = (m/n) ln 2 = %.2f -> k = 7 funcoes hash%n", k);
        double hashes = n * 32;
        System.out.printf("Hash de 32 bytes por chave: %,.0f bytes = %.0f MB -> o filtro e ~%.1f vezes menor%n",
                hashes, hashes / 1e6, hashes / (m / 8));

        secao("e) Remocao: counting Bloom filter");
        System.out.println("No filtro tradicional um bit pode ter sido ligado por varias chaves (o bit 5 por K1 e K2);");
        System.out.println("zera-lo apagaria outras chaves e criaria FALSO NEGATIVO.");
        BloomFilter cbf = new BloomFilter(16, true);
        for (int[] c : chaves) {
            cbf.inserir(c);
        }
        System.out.println("Counting Bloom filter (contadores no lugar de bits):");
        System.out.println(cbf.vetor());
        cbf.remover(chaves[3]);
        System.out.println("Apos remover K4 (decrementa 9, 10, 14):");
        System.out.println(cbf.vetor());
        System.out.println("K2 continua positiva? " + cbf.consultar(chaves[1]) + " | Q2 agora: "
                + (cbf.consultar(q2) ? "positivo" : "negativo (bit 14 zerou)"));
        System.out.println("Custo: contadores de ~4 bits -> ~4x a memoria; risco de overflow; remover chave nunca inserida");
        System.out.println("corrompe o filtro (so remover o que esta confirmado no banco remoto).");

        secao("f) Fluxo de decisao");
        System.out.println("""
                transacao -> chave destino -> [Bloom filter local]
                                 |                         |
                        "certamente nao esta"      "talvez esteja"
                                 |                         |
                       segue para as demais        [consulta ao banco remoto]
                       regras (aprova rapido)       |                  |
                                                 nao esta            esta
                                                 (era FP)              |
                                                    |          bloqueia / envia
                                            segue normalmente     para analise""");
        System.out.println("Falso positivo custa so uma consulta remota extra (latencia), sem bloquear ninguem. Falso negativo");
        System.out.println("deixaria passar uma transferencia para chave de golpe sem nenhuma checagem — prejuizo direto. Por");
        System.out.println("isso o erro unilateral do Bloom filter casa com o caso de uso.");
    }

    private static void consultar(BloomFilter bf, String nome, int[] pos, String classe) {
        System.out.printf("%s (%d, %d, %d): filtro responde \"%s\" -> %s%n", nome, pos[0], pos[1], pos[2],
                bf.consultar(pos) ? "talvez esteja" : "nao esta", classe);
    }

    // ------------------------------------------------------------------ Q7
    private static void questao7() {
        String[] nomes = {"X", "Y", "Z", "W", "V"};
        int[][] hashes = {{0, 3, 2}, {2, 3, 4}, {0, 1, 4}, {4, 1, 2}, {2, 1, 4}};
        int[] reais = {6, 3, 2, 1, 0};
        CountMinSketch cms = new CountMinSketch(3, 5);

        secao("a) Matriz 3 x 5 apos as 12 transferencias");
        for (int i = 0; i < 4; i++) {
            cms.adicionar(hashes[i], reais[i]);
            System.out.printf("%s x%d -> linha1 col %d, linha2 col %d, linha3 col %d%n", nomes[i], reais[i],
                    hashes[i][0], hashes[i][1], hashes[i][2]);
        }
        System.out.println(cms.matriz());

        secao("b) Estimativas (minimo entre as linhas)");
        for (int i = 0; i < nomes.length; i++) {
            int est = cms.estimar(hashes[i]);
            System.out.printf("%s: min(%s) = %d | real %d | erro %+d%n", nomes[i], cms.valoresPorLinha(hashes[i]), est,
                    reais[i], est - reais[i]);
        }
        System.out.println("Nunca subestima: cada contador soma a frequencia da chave MAIS as de quem colidiu com ela (todas");
        System.out.println(">= 0, so ha incrementos); logo cada linha >= real e o minimo tambem.");

        secao("c) Garantias");
        int total = 12;
        double eps = Math.E / 5;
        double delta = Math.exp(-3);
        System.out.printf("eps = e/w = e/5 = %.4f; delta = e^-d = e^-3 = %.4f%n", eps, delta);
        System.out.printf("Erro <= eps.N = %.4f x 12 = %.2f, com probabilidade >= 1 - delta = %.4f (%.2f%%)%n",
                eps, eps * total, 1 - delta, 100 * (1 - delta));
        System.out.printf("Para eps = 0,001: w = ceil(e/0,001) = ceil(%.2f) = %d colunas%n", Math.E / 0.001,
                (int) Math.ceil(Math.E / 0.001));
        System.out.printf("Para delta = 0,001: d = ceil(ln(1/0,001)) = ceil(%.4f) = %d linhas -> %,d contadores%n",
                Math.log(1000), (int) Math.ceil(Math.log(1000)), 7 * 2719);

        secao("d) Count-Min x elemento popular (Questao 2)");
        System.out.println("Popular (det./LV/MC): janela ARMAZENADA e pequena; precisa reler o vetor (sorteio + contagem");
        System.out.println("O(n)) e responde com contagem exata da conta encontrada.");
        System.out.println("Count-Min: FLUXO CONTINUO, uma passada, memoria fixa d x w independente do numero de chaves;");
        System.out.println("consulta qualquer chave a qualquer momento, mas so com estimativa (superestima). Combinacao");
        System.out.println("pratica: o sketch sinaliza candidatas (heavy hitters) e a contagem exata confirma.");

        secao("e) HyperLogLog: dispositivos distintos por conta");
        double erro = 1.04 / Math.sqrt(1024);
        System.out.printf("Erro padrao = 1,04/sqrt(1024) = 1,04/32 = %.4f ~ %.2f%%  (1.024 registradores ~ 1 KB)%n",
                erro, 100 * erro);
        Random rnd = new Random(SEMENTE);
        System.out.println("Simulacao (m = 1.024): distintos reais | estimativa | erro relativo");
        for (int dist : new int[]{100, 1_000, 10_000, 100_000, 1_000_000}) {
            HyperLogLog hll = new HyperLogLog(10);
            long base = rnd.nextLong();
            for (int i = 0; i < dist; i++) {
                long dispositivo = base + i;
                hll.adicionar(dispositivo);
                hll.adicionar(dispositivo); // repeticao nao altera: so conta distintos
            }
            double est = hll.estimar();
            System.out.printf("  %,10d | %,12.0f | %+6.2f%%%n", dist, est, 100 * (est - dist) / dist);
        }
        System.out.println("Exato exigiria um conjunto (hash set) de IDs por conta: memoria proporcional aos distintos.");
        System.out.println("Ex.: 10 milhoes de contas x 50 dispositivos x 16 bytes = 8 GB so de IDs (fora overhead do set),");
        System.out.println("crescendo sem limite; o HLL usa ~1 KB fixo por conta (10 GB -> 10 milhoes x 1 KB) e pode ser");
        System.out.println("reduzido com m menor ou registradores esparsos, alem de permitir uniao (max) entre janelas.");

        secao("f) [IAG + curadoria] Tabela de referencia para conferir a resposta da IAG");
        System.out.println("""
                Estrutura    | Pergunta                    | Tipo de erro                | Memoria          | Operacoes
                -------------+-----------------------------+-----------------------------+------------------+----------------------
                Bloom filter | x pertence ao conjunto?     | so falso positivo (Q6)      | ~9,6 bits/chave  | inserir, consultar
                             |                             |                             | p/ 1%  (Q6d)     | (remover so counting)
                Count-Min    | quantas vezes x apareceu?   | so superestima (Q7b),       | d x w contadores | incrementar, estimar,
                             |                             | <= eps.N c/ prob. 1-delta   | (e/eps . ln 1/d) | somar sketches
                HyperLogLog  | quantos elementos distintos?| bilateral, erro 1,04/sqrt(m)| m registradores  | adicionar, estimar,
                             |                             | (Q7e)                       | de ~5-6 bits     | unir (max)""");
        System.out.println("Pontos que costumam vir errados: dizer que Bloom tem falso negativo; que Count-Min subestima;");
        System.out.println("que HLL responde pertinencia ou frequencia; que Bloom permite remocao; memoria do HLL em O(n).");
    }

    // ------------------------------------------------------------------ Q8
    private static void questao8() {
        secao("a) Quadro-resumo");
        System.out.println("""
                Algoritmo          | Tipo            | O que e aleatorio     | Pode falhar | Erro             | Complexidade
                -------------------+-----------------+-----------------------+-------------+------------------+---------------------------
                popular-Determ.    | deterministico  | nada                  | nao         | -                | O(n) esperado; espaco O(k)
                popular-LasVegas   | Las Vegas       | posicao sorteada      | tempo       | -                | O(n) esperado; pior ilimitado
                popular-MonteCarlo | Monte Carlo     | posicao sorteada      | resposta    | unilateral (*)   | O(k.n)
                Quick Sort aleat.  | Las Vegas       | indice do pivo        | tempo       | -                | O(n log n) esp.; pior O(n^2)
                Teste de Fermat    | Monte Carlo     | base a                | resposta    | unilateral       | O(k.b^3), b = bits de n
                Karger             | Monte Carlo     | aresta contraida      | resposta    | unilateral (>=)  | O(n^2) por execucao; O(n^4 log n) p/ alta prob.
                Bloom filter       | estrutura prob. | funcoes hash          | resposta    | unilateral (FP)  | O(k) por operacao; O(m) bits
                Count-Min Sketch   | estrutura prob. | funcoes hash          | resposta    | unilateral (sup.)| O(d) por operacao; O(d.w)
                HyperLogLog        | estrutura prob. | funcao hash           | resposta    | bilateral        | O(1) por elemento; O(m)""");
        System.out.println("(*) com verificacao por contagem, so \"nao ha popular\" pode estar errada.");

        secao("b) Las Vegas -> Monte Carlo e o caminho inverso");
        System.out.println("LV -> MC: executar ate c.E[T] passos; se nao terminou, parar e responder \"nao sei\"/um palpite.");
        System.out.println("Pela desigualdade de Markov, P(T > c.E[T]) <= 1/c: tempo limitado, erro <= 1/c.");
        Random rnd = new Random(SEMENTE);
        int execucoes = 100_000;
        int falhas = 0;
        int limite = 6; // c = 2, E[T] = 3 tentativas na janela da Questao 2
        for (int e = 0; e < execucoes; e++) {
            Popular p = new Popular();
            if (p.monteCarlo(JANELA, () -> rnd.nextInt(JANELA.length), limite, false) == null) {
                falhas++;
            }
        }
        System.out.printf("Ex.: popular-LV (E[T] = 3) cortado em 2.E[T] = 6 tentativas: falha empirica %.4f <= 1/2 (Markov);%n",
                (double) falhas / execucoes);
        System.out.printf("valor exato (2/3)^6 = %.4f.%n", Math.pow(2.0 / 3, 6));
        System.out.println("MC -> LV: possivel quando a resposta pode ser VERIFICADA eficientemente: repetir o MC ate a");
        System.out.println("verificacao aprovar (ex.: popular — contar em O(n); fatoracao — multiplicar os fatores).");
        System.out.println("Nao da para Fermat (\"primo\" nao tem certificado barato) nem Karger (verificar minimalidade custa");
        System.out.println("um algoritmo exato) — nesses casos so se reduz o erro repetindo.");

        secao("c) Modelo de ML x algoritmo probabilistico");
        System.out.println("Fermat: a incerteza vem de SORTEIOS INTERNOS do algoritmo, controlados por nos; a garantia vale");
        System.out.println("para TODA entrada (erro <= 2^-k, exceto Carmichael) e cai exponencialmente repetindo.");
        System.out.println("Classificador de fraude: a incerteza vem dos DADOS (amostra historica, rotulos ruidosos, mudanca de");
        System.out.println("comportamento dos fraudadores); a garantia e estatistica, medida em teste, valida so sob a hipotese");
        System.out.println("de que o futuro se parece com o passado. Repetir a predicao nao reduz o erro, e a mesma entrada");
        System.out.println("pode ser sempre classificada errada (o adversario explora isso).");

        secao("d) \"Probabilisticos resolvem NP-dificil em tempo polinomial\"");
        System.out.println("Falso. Aleatoriedade nao e conhecida por resolver NP-dificeis em tempo polinomial: isso exigiria");
        System.out.println("NP contido em BPP, o que se acredita falso. Na aula, os ganhos sao em problemas ja polinomiais");
        System.out.println("(corte minimo, ordenacao) ou de decisao especificos (primalidade). Para a alocacao de analistas,");
        System.out.println("o caminho realista e heuristica/metaheuristica aleatorizada (busca local, simulated annealing),");
        System.out.println("aproximacao ou solver exato em instancias pequenas — sem garantia de otimo em tempo polinomial.");

        secao("e) Recomendacao tecnica a diretoria (ate 10 linhas)");
        System.out.println("""
                1. Aceitar erro probabilistico so com erro UNILATERAL no lado seguro: o erro pode gerar uma checagem
                   extra (falso positivo), nunca liberar fraude ou bloquear sem revisao (ex.: Bloom -> consulta remota).
                2. A probabilidade de erro deve ser quantificada e configuravel (k, m, w, d), documentada e monitorada
                   em producao; erro desconhecido nao e aceitavel em auditoria nem perante o regulador.
                3. Toda decisao que afeta o cliente (bloqueio, recusa) deve ser verificavel depois: registrar entrada,
                   semente/sorteios e resultado, permitindo reproduzir e explicar a decisao (auditabilidade, BACEN/LGPD).
                4. Preferir Las Vegas quando o resultado precisa ser exato e o tempo tem folga; Monte Carlo/estruturas
                   probabilisticas quando ha prazo rigido (liquidacao em segundos) E verificacao posterior barata.
                5. Usar CSPRNG e nao expor a semente: aleatoriedade previsivel reabre ataques (Questao 3).""");
    }

    // ------------------------------------------------------------------ Q9
    private static void questao9() {
        long p = 10_007;
        long[] a = {1500, 320, 7800, 45, 2999, 610, 1500, 88};
        long[] b = {1500, 320, 610, 45, 2999, 7800, 1500, 88};

        secao("a) Enunciado");
        System.out.println("""
                O banco liquida lotes de transferencias Pix e mantem uma replica do lote em um segundo data center.
                Antes de confirmar a liquidacao, os dois sites precisam verificar se os lotes sao IDENTICOS (mesmos
                valores, na mesma ordem). O link entre os sites e caro e o lote real tem milhoes de valores, entao
                enviar o lote inteiro a cada conferencia nao e viavel. Um atacante interno que altere ou TROQUE A
                ORDEM de valores (desviando o credito de uma conta para outra) nao pode passar despercebido.
                Instancia (valores em R$, n = 8):
                  Site A: 1500 320 7800 45 2999 610 1500 88
                  Site B: 1500 320  610 45 2999 7800 1500 88   (posicoes 3 e 6 trocadas)
                Primo p = 10.007 (maior que qualquer valor); sorteios fixos de r: 7, 1234, 9001.""");

        secao("b) Definicao formal");
        System.out.println("Entrada: vetores A e B de n inteiros em [0, p-1], p primo.");
        System.out.println("Saida: \"DIFERENTES\" ou \"IGUAIS (com prob. de erro <= ((n-1)/p)^k)\".");
        System.out.println("Fonte de aleatoriedade: r sorteado uniforme em [0, p-1], independente a cada repeticao.");
        System.out.println("Criterio de sucesso: se A != B, responder DIFERENTES; se A = B, responder IGUAIS (sempre certo).");

        secao("c) Classificacao, pseudocodigo e resolucao da instancia");
        System.out.println("""
                Monte Carlo com erro unilateral ("DIFERENTES" sempre correto; "IGUAIS" pode errar).
                  conciliar(A, B, p, k):
                    para t = 1 ate k:
                      r <- aleatorio(0, p-1)
                      se F(A, r) != F(B, r): devolva DIFERENTES     // certeza
                    devolva IGUAIS                                  // provavel
                  F(V, r):  h <- 0;  para i = n-1 ate 0: h <- (h.r + V[i]) mod p;  devolva h   (Horner)""");
        long somaA = 0;
        long somaB = 0;
        for (int i = 0; i < a.length; i++) {
            somaA += a[i];
            somaB += b[i];
        }
        System.out.printf("Checksum por soma: A = %d, B = %d -> iguais! A soma NAO detecta a troca de ordem.%n", somaA, somaB);
        for (long r : new long[]{7, 1234, 9001}) {
            long fa = Fingerprint.impressao(a, r, p);
            long fb = Fingerprint.impressao(b, r, p);
            System.out.printf("r = %4d: F(A) = %4d, F(B) = %4d -> %s%n", r, fa, fb, fa == fb ? "iguais (continua)" : "DIFERENTES");
            if (fa != fb) {
                break;
            }
        }

        secao("d) Variavel aleatoria: ocorrencia de erro");
        int ruins = Fingerprint.sorteiosRuins(a, b, p);
        int n = a.length;
        System.out.printf("D(r) = F(A,r) - F(B,r) tem grau <= n-1 = %d e nao e nulo -> no maximo %d raizes mod p.%n", n - 1, n - 1);
        System.out.printf("P(erro por sorteio) <= (n-1)/p = 7/10.007 = %.6f (%.4f%%)%n", (n - 1.0) / p, 100.0 * (n - 1) / p);
        System.out.printf("Forca bruta nesta instancia: %d valores de r colidem (D(r) = 7190 r^2 (1 - r^3): r = 0 e r = 1)%n", ruins);
        System.out.printf("  -> P(erro) real = %d/10.007 = %.6f%n", ruins, (double) ruins / p);
        double alvo = 1e-9;
        int k = (int) Math.ceil(Math.log(alvo) / Math.log((n - 1.0) / p));
        System.out.printf("Confianca escolhida: erro <= 10^-9 -> k >= ln(10^-9)/ln(7/10.007) = %.2f -> k = %d repeticoes%n",
                Math.log(alvo) / Math.log((n - 1.0) / p), k);
        System.out.println("Em producao (n ~ 10^6) usa-se p ~ 2^61 - 1: (n-1)/p ~ 4,3 x 10^-13 com UMA repeticao.");

        secao("e) Complexidade x solucao deterministica");
        System.out.println("Probabilistica: tempo O(k.n) operacoes mod p em cada site; COMUNICACAO O(k log p) bits (r e F(r)).");
        System.out.println("Espaco extra O(1). Deterministica: enviar o lote inteiro e comparar, O(n) tempo e O(n log M) bits");
        System.out.println("de comunicacao. Um hash criptografico (SHA-256) tambem usa O(n) tempo e 256 bits, mas sua garantia");
        System.out.println("depende de hipotese computacional; a impressao polinomial tem limite de erro PROVADO para qualquer");
        System.out.println("entrada, desde que r seja secreto e sorteado depois que o lote esta fixo.");

        secao("f) [IAG + curadoria] Roteiro de registro");
        System.out.println("(1) Afirmacao correta esperada: \"se as impressoes diferem, os lotes sao certamente diferentes\".");
        System.out.println("(2) A verificar: o limite (n-1)/p — conferido aqui por forca bruta sobre todos os r (2 <= 7).");
        System.out.println("(3) Hipotese nao explicita: r deve ser secreto/sorteado apos fixar o lote; se o atacante conhecer r,");
        System.out.println("    ele escolhe uma alteracao com D(r) = 0. Tambem: valores devem ser < p (senao a e a+p colidem).");
        System.out.println("(4) Alteracao no enunciado: declarar que valores estao em [0, p-1] e que r e gerado por CSPRNG");
        System.out.println("    no site verificador depois do fechamento do lote.");
    }

    // ------------------------------------------------------------------ util
    private static void secao(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
    }

    private static int lerInteiro(String mensagem) {
        System.out.print(mensagem);
        String valor = scanner.nextLine().trim();
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numerico invalido: '" + valor + "'.");
        }
    }

    private static void pausar(String mensagem) {
        if (Ritmo.ativo()) {
            System.out.print(mensagem);
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        }
    }
}
