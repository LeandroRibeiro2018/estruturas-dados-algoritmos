package edaa.portal.modulos;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ArrayReference;
import com.sun.jdi.Bootstrap;
import com.sun.jdi.CharValue;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.StackFrame;
import com.sun.jdi.StringReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.LaunchingConnector;
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.ClassPrepareRequest;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.EventRequestManager;
import edaa.portal.modulos.Rastro.Passo;
import edaa.portal.modulos.Rastro.Variavel;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Executa um exercicio numa JVM filha controlada pelo depurador do Java (JDI)
 * e grava cada linha executada do modulo: arquivo, linha, metodo, pilha de
 * chamadas, variaveis e quanto da saida ja tinha sido impresso. E o que
 * alimenta a tela "codigo executando" do portal.
 *
 * Cada linha recebe um breakpoint. Para que lacos longos nao consumam todo o
 * limite de passos, uma linha que ja apareceu {@value #MAX_POR_LINHA} vezes
 * deixa de ser gravada (o laco "acelera") e o programa segue ate o fim.
 */
@Service
public class RastreadorExecucao {
    static final int MAX_PASSOS = 2500;
    static final int MAX_POR_LINHA = 30;
    private static final long LIMITE_MS = 90_000;
    private static final int MAX_SAIDA = 2_000_000;
    private static final int MAX_ITENS = 12;
    private static final int MAX_TEXTO = 80;
    private static final int MAX_CAMPOS = 8;
    /** Classes que so controlam o ritmo do terminal: nao ensinam nada na tela. */
    private static final List<String> IGNORADAS = List.of("Ritmo");

    private final ExecutorModulos executor;
    /** Cada rastreamento sobe uma JVM: limita quantos rodam ao mesmo tempo. */
    private final Semaphore vagas;
    /** Opcoes de memoria da JVM filha (em hospedagem com pouca RAM, reduza). */
    private final String opcoesJvm;

    public RastreadorExecucao(ExecutorModulos executor) {
        this(executor, "-Xmx512m", 2);
    }

    @Autowired
    public RastreadorExecucao(ExecutorModulos executor,
            @org.springframework.beans.factory.annotation.Value("${portal.rastro.jvm:-Xmx512m}") String opcoesJvm,
            @org.springframework.beans.factory.annotation.Value("${portal.rastro.simultaneos:2}") int simultaneos) {
        this.executor = executor;
        this.opcoesJvm = opcoesJvm;
        this.vagas = new Semaphore(Math.max(1, simultaneos));
    }

    public Rastro rastrear(Modulo modulo, int opcao, List<String> entradas) {
        Path classes = executor.compilar(modulo);
        Path fontes = executor.fontes(modulo);
        if (!vagas.tryAcquire()) {
            try {
                if (!vagas.tryAcquire(LIMITE_MS, TimeUnit.MILLISECONDS)) {
                    throw new IllegalStateException("Ha rastreamentos demais em andamento. Tente de novo.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrompido", e);
            }
        }
        try {
            return new Sessao(modulo, opcao, classes, fontes, opcoesJvm).executar(entradas);
        } finally {
            vagas.release();
        }
    }

    /** Um rastreamento: estado mutavel de uma unica execucao. */
    private static final class Sessao {
        private final Modulo modulo;
        private final int opcao;
        private final Path classes;
        private final Path pastaFontes;
        private final String opcoesJvm;
        private final List<String> nomesModulo;
        private final List<Passo> passos = new ArrayList<>();
        private final Map<String, List<String>> fontes = new LinkedHashMap<>();
        private final Map<String, String> docs = new LinkedHashMap<>();
        private final Map<Location, Integer> contagem = new HashMap<>();
        private final Map<Location, BreakpointRequest> breakpoints = new HashMap<>();
        private final Saida saida = new Saida(MAX_SAIDA);
        private boolean truncado;
        private int acelerados;
        private VirtualMachine vm;
        private InputStream out;
        private InputStream err;

        Sessao(Modulo modulo, int opcao, Path classes, Path pastaFontes, String opcoesJvm) {
            this.modulo = modulo;
            this.opcao = opcao;
            this.classes = classes;
            this.pastaFontes = pastaFontes;
            this.opcoesJvm = opcoesJvm;
            try (Stream<Path> s = Files.list(classes)) {
                this.nomesModulo = s.map(p -> p.getFileName().toString())
                        .filter(n -> n.endsWith(".class") && !n.contains("$"))
                        .map(n -> n.substring(0, n.length() - ".class".length()))
                        .filter(n -> !IGNORADAS.contains(n))
                        .toList();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        Rastro executar(List<String> entradas) {
            long inicio = System.nanoTime();
            boolean esgotou = false;
            String erro = null;
            try {
                vm = lancar();
                Process processo = vm.process();
                out = processo.getInputStream();
                err = processo.getErrorStream();
                escreverEntradas(processo.getOutputStream(), entradas);
                EventRequestManager erm = vm.eventRequestManager();
                for (String nome : nomesModulo) {
                    for (String filtro : List.of(nome, nome + "$*")) {
                        ClassPrepareRequest cpr = erm.createClassPrepareRequest();
                        cpr.addClassFilter(filtro);
                        cpr.setSuspendPolicy(EventRequest.SUSPEND_ALL);
                        cpr.enable();
                    }
                }
                esgotou = laco(inicio);
            } catch (VMDisconnectedException e) {
                // fim normal do programa
            } catch (Exception e) {
                erro = e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
            } finally {
                encerrar();
            }
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            String texto = saida.texto();
            Execucao exec = Execucao.de(texto, ms, false, esgotou, null);
            return new Rastro(modulo.chave(), opcao, exec.tituloExplicacao(), exec.explicacao(),
                    fontes, docs, List.copyOf(passos), texto, truncado, acelerados, esgotou, erro, ms);
        }

        private VirtualMachine lancar() throws Exception {
            LaunchingConnector con = Bootstrap.virtualMachineManager().defaultConnector();
            Map<String, Connector.Argument> args = con.defaultArguments();
            args.get("main").setValue("Main " + opcao);
            args.get("options").setValue("-cp \"" + classes + "\" -Dritmo.ms=0 -Xss256m " + opcoesJvm
                    + " -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8");
            return con.launch(args);
        }

        private static void escreverEntradas(OutputStream in, List<String> entradas) {
            try (in) {
                StringBuilder sb = new StringBuilder();
                for (String e : entradas) {
                    sb.append(e).append('\n');
                }
                in.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                // o programa pode terminar antes de ler tudo
            }
        }

        /** Laco de eventos. Retorna true se o tempo limite estourou. */
        private boolean laco(long inicio) throws InterruptedException {
            long limite = inicio + LIMITE_MS * 1_000_000;
            while (true) {
                if (System.nanoTime() > limite) {
                    return true;
                }
                EventSet set = vm.eventQueue().remove(50);
                drenar();
                if (set == null) {
                    continue; // nenhum evento: so esvazia a saida para o programa nao travar no pipe
                }
                for (Event ev : set) {
                    if (ev instanceof ClassPrepareEvent cpe) {
                        armar(cpe.referenceType());
                    } else if (ev instanceof BreakpointEvent be) {
                        gravar(be);
                    } else if (ev instanceof VMDeathEvent || ev instanceof VMDisconnectEvent) {
                        return false;
                    }
                }
                set.resume();
            }
        }

        private void armar(ReferenceType tipo) {
            if (truncado) {
                return;
            }
            EventRequestManager erm = vm.eventRequestManager();
            for (Method m : tipo.methods()) {
                if (m.isAbstract() || m.isNative()) {
                    continue;
                }
                try {
                    for (Location loc : m.allLineLocations()) {
                        if (loc.lineNumber() <= 0 || breakpoints.containsKey(loc)) {
                            continue;
                        }
                        BreakpointRequest bp = erm.createBreakpointRequest(loc);
                        bp.setSuspendPolicy(EventRequest.SUSPEND_ALL);
                        bp.enable();
                        breakpoints.put(loc, bp);
                    }
                } catch (AbsentInformationException e) {
                    // sem tabela de linhas: metodo sintetico
                }
            }
        }

        private void gravar(BreakpointEvent be) {
            if (truncado) {
                return;
            }
            Location loc = be.location();
            int vezes = contagem.merge(loc, 1, Integer::sum);
            boolean acelerou = false;
            if (vezes >= MAX_POR_LINHA) {
                BreakpointRequest bp = breakpoints.get(loc);
                if (bp != null && bp.isEnabled()) {
                    bp.disable();
                    acelerados++;
                    acelerou = true;
                }
            }
            ThreadReference thread = be.thread();
            try {
                List<StackFrame> frames = thread.frames();
                List<String> pilha = new ArrayList<>();
                for (int i = frames.size() - 1; i >= 0; i--) {
                    Location l = frames.get(i).location();
                    if (doModulo(l.declaringType())) {
                        pilha.add(nomeMetodo(l.method()) + ":" + l.lineNumber());
                    }
                }
                StackFrame atual = frames.get(0);
                String arquivo = loc.sourceName();
                carregarFonte(arquivo);
                Method m = loc.method();
                String chave = documentar(arquivo, loc.declaringType(), m);
                Passo p = new Passo(arquivo, loc.lineNumber(), simples(loc.declaringType().name()), nomeMetodo(m),
                        chave, pilha, variaveis(atual), saida.tamanho(), acelerou);
                if (!repetido(p)) {
                    passos.add(p);
                }
            } catch (IncompatibleThreadStateException | AbsentInformationException e) {
                return;
            }
            if (passos.size() >= MAX_PASSOS) {
                truncado = true;
                vm.eventRequestManager().deleteAllBreakpoints();
                vm.eventRequestManager().deleteEventRequests(vm.eventRequestManager().classPrepareRequests());
            }
        }

        /** Uma linha com varias posicoes de bytecode (ex.: cabecalho do for) gera eventos iguais seguidos. */
        private boolean repetido(Passo p) {
            if (passos.isEmpty()) {
                return false;
            }
            Passo u = passos.get(passos.size() - 1);
            return u.linha() == p.linha() && u.arquivo().equals(p.arquivo()) && u.pilha().equals(p.pilha())
                    && u.variaveis().equals(p.variaveis()) && u.saida() == p.saida();
        }

        private boolean doModulo(ReferenceType t) {
            String n = t.name();
            int cifrao = n.indexOf('$');
            return nomesModulo.contains(cifrao < 0 ? n : n.substring(0, cifrao));
        }

        // ---------- variaveis ----------

        private List<Variavel> variaveis(StackFrame frame) {
            List<Variavel> lista = new ArrayList<>();
            try {
                List<LocalVariable> locais = frame.visibleVariables();
                Map<LocalVariable, Value> valores = frame.getValues(locais);
                for (LocalVariable v : locais) {
                    if (v.name().equals("args") && frame.location().method().name().equals("main")) {
                        continue;
                    }
                    lista.add(new Variavel(v.name(), simples(v.typeName()), formatar(valores.get(v), true)));
                }
            } catch (AbsentInformationException e) {
                // sem -g
            }
            ObjectReference este = frame.thisObject();
            if (este != null && doModulo(este.referenceType())) {
                int n = 0;
                for (Field f : este.referenceType().allFields()) {
                    if (f.isStatic() || f.isSynthetic()) {
                        continue;
                    }
                    if (n++ >= MAX_CAMPOS) {
                        break;
                    }
                    lista.add(new Variavel("this." + f.name(), simples(f.typeName()), formatar(este.getValue(f), true)));
                }
            }
            return lista;
        }

        private String formatar(Value v, boolean aprofundar) {
            if (v == null) {
                return "null";
            }
            if (v instanceof CharValue c) {
                return "'" + c.value() + "'";
            }
            if (v instanceof PrimitiveValue) {
                return v.toString();
            }
            if (v instanceof StringReference s) {
                return "\"" + cortar(s.value()) + "\"";
            }
            if (v instanceof ArrayReference a) {
                String tipo = simples(a.referenceType().name());
                if (!aprofundar) {
                    return tipo.replace("[]", "[" + a.length() + "]");
                }
                StringBuilder sb = new StringBuilder("[");
                int n = Math.min(a.length(), MAX_ITENS);
                List<Value> itens = n == 0 ? List.of() : a.getValues(0, n);
                for (int i = 0; i < n; i++) {
                    sb.append(i == 0 ? "" : ", ").append(formatar(itens.get(i), false));
                }
                if (a.length() > n) {
                    sb.append(", … (").append(a.length()).append(" itens)");
                }
                return sb.append(']').toString();
            }
            ObjectReference o = (ObjectReference) v;
            ReferenceType tipo = o.referenceType();
            String nome = simples(tipo.name());
            Field valor = tipo.fieldByName("value");
            if (tipo.name().startsWith("java.lang.") && valor != null && !(o.getValue(valor) instanceof ArrayReference)) {
                return formatar(o.getValue(valor), false); // Integer, Long, Double, Boolean...
            }
            if (tipo.name().startsWith("java.")) {
                Field size = tipo.fieldByName("size");
                if (size == null && tipo instanceof ClassType ct && ct.superclass() != null) {
                    size = ct.superclass().fieldByName("size");
                }
                Value tam = size == null ? null : o.getValue(size);
                return nome + (tam instanceof PrimitiveValue ? " (tamanho " + tam + ")" : "") + " #" + o.uniqueID();
            }
            if (!aprofundar || !doModulo(tipo)) {
                return nome + " #" + o.uniqueID();
            }
            if (tipo instanceof ClassType ct && ct.isEnum()) {
                Field f = tipo.fieldByName("name");
                return f == null ? nome : formatar(o.getValue(f), false).replace("\"", "");
            }
            StringBuilder sb = new StringBuilder(nome).append('{');
            int n = 0;
            for (Field f : tipo.allFields()) {
                if (f.isStatic() || f.isSynthetic()) {
                    continue;
                }
                if (n == MAX_CAMPOS) {
                    sb.append(", …");
                    break;
                }
                sb.append(n++ == 0 ? "" : ", ").append(f.name()).append('=').append(formatar(o.getValue(f), false));
            }
            return sb.append('}').toString();
        }

        private static String cortar(String s) {
            String t = s.replace("\n", "\\n");
            return t.length() <= MAX_TEXTO ? t : t.substring(0, MAX_TEXTO) + "…";
        }

        // ---------- codigo-fonte e explicacoes ----------

        private void carregarFonte(String arquivo) {
            fontes.computeIfAbsent(arquivo, a -> {
                try {
                    return Files.readAllLines(pastaFontes.resolve(a), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    return List.of("// fonte " + a + " indisponivel");
                }
            });
        }

        /** Registra (uma vez) o Javadoc do metodo e da classe e devolve a chave do metodo. */
        private String documentar(String arquivo, ReferenceType tipo, Method m) {
            String chave = tipo.name() + "." + m.name() + m.signature();
            if (docs.containsKey(chave)) {
                return docs.get(chave) == null ? null : chave;
            }
            List<String> linhas = fontes.get(arquivo);
            String classe = simples(tipo.name());
            String nomeFonte = m.isConstructor() ? classe.substring(classe.lastIndexOf('.') + 1) : m.name();
            String doc = null;
            if (!m.isStaticInitializer() && !m.name().startsWith("lambda$") && linhas != null) {
                doc = Javadoc.doMetodo(linhas, m.location().lineNumber(), nomeFonte);
            }
            if (linhas != null) {
                // a classe do passo e, se for interna (Arvore.No), tambem a externa (Arvore)
                for (String c : List.of(classe, classe.split("\\.")[0])) {
                    if (!docs.containsKey("classe:" + c)) {
                        docs.put("classe:" + c, Javadoc.daClasse(linhas, c.substring(c.lastIndexOf('.') + 1)));
                    }
                }
            }
            docs.put(chave, doc);
            return doc == null ? null : chave;
        }

        private static String nomeMetodo(Method m) {
            String classe = simples(m.declaringType().name());
            if (m.isConstructor()) {
                return "new " + classe;
            }
            if (m.isStaticInitializer()) {
                return classe + " (inicializacao)";
            }
            if (m.name().startsWith("lambda$")) {
                return classe + ".lambda";
            }
            return classe + "." + m.name();
        }

        // ---------- saida do programa ----------

        /** Le o que o programa ja escreveu (sem bloquear): com a JVM suspensa, o pipe esta estavel. */
        private void drenar() {
            try {
                for (InputStream s : new InputStream[]{out, err}) {
                    int n;
                    while (s != null && (n = s.available()) > 0) {
                        byte[] b = new byte[n];
                        int lidos = s.read(b);
                        if (lidos <= 0) {
                            break;
                        }
                        saida.adicionar(b, lidos);
                    }
                }
            } catch (IOException e) {
                // processo encerrado
            }
        }

        private void encerrar() {
            if (vm == null) {
                return;
            }
            Process p = vm.process();
            try {
                vm.dispose();
            } catch (VMDisconnectedException e) {
                // ja terminou
            }
            try {
                if (!p.waitFor(5, TimeUnit.SECONDS)) {
                    p.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                p.destroyForcibly();
            }
            try {
                saida.adicionarTudo(out);
                saida.adicionarTudo(err);
            } catch (IOException e) {
                // ignora
            }
        }
    }

    /** java.util.ArrayList -> ArrayList; Arvore$No -> Arvore.No. */
    static String simples(String nome) {
        int ponto = nome.lastIndexOf('.');
        return (ponto < 0 ? nome : nome.substring(ponto + 1)).replace('$', '.');
    }

    /** Decodifica UTF-8 aos pedacos, guardando bytes de um caractere incompleto para a proxima leitura. */
    static final class Saida {
        private final int limite;
        private final StringBuilder texto = new StringBuilder();
        private final CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE).onUnmappableCharacter(CodingErrorAction.REPLACE);
        private ByteBuffer pendente = ByteBuffer.allocate(0);
        private boolean cortado;

        Saida(int limite) {
            this.limite = limite;
        }

        synchronized void adicionar(byte[] b, int n) {
            if (texto.length() >= limite) {
                cortado = true;
                return;
            }
            ByteBuffer entrada = ByteBuffer.allocate(pendente.remaining() + n);
            entrada.put(pendente).put(b, 0, n).flip();
            CharBuffer chars = CharBuffer.allocate(entrada.remaining() + 1);
            decoder.decode(entrada, chars, false);
            chars.flip();
            for (int i = 0; i < chars.length(); i++) {
                char c = chars.charAt(i);
                if (c != 13) { // Windows: CRLF vira LF, para os deslocamentos baterem com o texto final
                    texto.append(c);
                }
            }
            pendente = entrada.slice();
        }

        void adicionarTudo(InputStream in) throws IOException {
            if (in == null) {
                return;
            }
            byte[] b = in.readAllBytes();
            adicionar(b, b.length);
        }

        synchronized int tamanho() {
            return texto.length();
        }

        synchronized String texto() {
            String s = texto.toString();
            return cortado ? s + "\n[... saida cortada ...]" : s;
        }
    }

    /** Extrai comentarios Javadoc do codigo-fonte (texto simples, sem tags HTML). */
    static final class Javadoc {
        private static final Pattern TAG_INLINE = Pattern.compile("\\{@(?:code|link|literal|linkplain)\\s+([^}]*)}");

        private Javadoc() {
        }

        /**
         * Procura a declaracao do metodo acima da primeira linha executavel e
         * devolve o comentario que vem logo antes dela.
         */
        static String doMetodo(List<String> linhas, int primeiraLinha, String nome) {
            Pattern decl = Pattern.compile("\\b" + Pattern.quote(nome) + "\\s*\\(");
            int i = Math.min(primeiraLinha - 1, linhas.size() - 1);
            for (int limite = 0; i >= 0 && limite < 40; i--, limite++) {
                if (decl.matcher(linhas.get(i)).find() && !linhas.get(i).trim().startsWith("*")
                        && !linhas.get(i).trim().startsWith("//")) {
                    String linha = linhas.get(i).trim();
                    // uma chamada (ex.: return nome(x);) nao e declaracao
                    if (!linha.startsWith("return") && !linha.contains("=") || linha.contains("{")) {
                        return comentarioAcima(linhas, i);
                    }
                }
            }
            return null;
        }

        static String daClasse(List<String> linhas, String nome) {
            Pattern decl = Pattern.compile("\\b(class|record|enum|interface)\\s+" + Pattern.quote(nome) + "\\b");
            for (int i = 0; i < linhas.size(); i++) {
                if (decl.matcher(linhas.get(i)).find() && !linhas.get(i).trim().startsWith("*")) {
                    return comentarioAcima(linhas, i);
                }
            }
            return null;
        }

        private static String comentarioAcima(List<String> linhas, int declaracao) {
            int i = declaracao - 1;
            while (i >= 0 && (linhas.get(i).isBlank() || linhas.get(i).trim().startsWith("@"))) {
                i--;
            }
            if (i < 0) {
                return null;
            }
            String fim = linhas.get(i).trim();
            if (fim.startsWith("//")) {
                List<String> partes = new ArrayList<>();
                while (i >= 0 && linhas.get(i).trim().startsWith("//")) {
                    partes.add(0, linhas.get(i).trim().replaceFirst("^//+\\s?", ""));
                    i--;
                }
                return limpar(String.join("\n", partes));
            }
            if (!fim.endsWith("*/")) {
                return null;
            }
            int j = i;
            while (j >= 0 && !linhas.get(j).contains("/*")) {
                j--;
            }
            if (j < 0) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (int k = j; k <= i; k++) {
                String l = linhas.get(k).trim()
                        .replaceFirst("^/\\*\\*?", "")
                        .replaceFirst("\\*/$", "")
                        .replaceFirst("^\\*\\s?", "");
                sb.append(l).append('\n');
            }
            return limpar(sb.toString());
        }

        private static String limpar(String s) {
            Matcher m = TAG_INLINE.matcher(s);
            String t = m.replaceAll(r -> Matcher.quoteReplacement(r.group(1)));
            t = t.replaceAll("</?(p|b|i|em|strong|code|pre|ul|ol|li|br)\\s*/?>", "")
                    .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                    .replaceAll("(?m)^@param\\s+(\\S+)", "• $1:")
                    .replaceAll("(?m)^@return\\s*", "• retorna: ")
                    .replaceAll("(?m)^@throws\\s+(\\S+)", "• lança $1:");
            t = t.replaceAll("[ \\t]+\\n", "\n").replaceAll("\\n{3,}", "\n\n").strip();
            return t.isEmpty() ? null : t;
        }
    }

}
