package edaa.portal.modulos;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Compila cada modulo de terminal (sem alterar nada nele) e executa o Main
 * com a opcao escolhida, capturando a saida.
 *
 * Cada execucao usa um classloader novo (estado estatico limpo, como um
 * processo novo). Como System.out/System.in sao globais, as execucoes sao
 * serializadas por uma trava — adequado para um portal didatico local.
 */
@Service
public class ExecutorModulos {
    private static final long LIMITE_MS = 120_000;
    private static final int MAX_SAIDA = 2_000_000;
    private static final Pattern ITEM_MENU = Pattern.compile("^\\s*(\\d+)\\s*-\\s+(.+?)\\s*$");
    private static final Pattern TITULO_MENU = Pattern.compile("^\\s*=+\\s*(.+?)\\s*=+\\s*$");

    private final Path raiz;
    private final Path compilados;
    private final Map<String, Long> versoes = new ConcurrentHashMap<>();
    private final Map<String, Menu> menus = new ConcurrentHashMap<>();
    private final ReentrantLock trava = new ReentrantLock();

    public record ItemMenu(int numero, String texto) {
    }

    public record Menu(String titulo, List<ItemMenu> itens) {
    }

    public ExecutorModulos(@Value("${portal.raiz:}") String raizConfigurada) throws IOException {
        this.raiz = localizarRaiz(raizConfigurada);
        this.compilados = Files.createTempDirectory("portal-modulos-");
    }

    static Path localizarRaiz(String configurada) {
        if (configurada != null && !configurada.isBlank()) {
            return Path.of(configurada).toAbsolutePath().normalize();
        }
        Path atual = Path.of("").toAbsolutePath();
        for (Path p = atual; p != null; p = p.getParent()) {
            if (Files.exists(p.resolve("executar.sh")) && Files.isDirectory(p.resolve("aula1"))) {
                return p;
            }
        }
        throw new IllegalStateException("Raiz do repositorio nao encontrada a partir de " + atual
                + ". Rode o portal dentro do repositorio ou defina portal.raiz.");
    }

    public Path raiz() {
        return raiz;
    }

    public Menu menu(Modulo modulo) {
        compilar(modulo);
        Menu menu = menus.get(modulo.chave());
        if (menu == null) {
            menu = lerMenu(rodar(modulo, new String[0], List.of("0")));
            menus.put(modulo.chave(), menu);
        }
        return menu;
    }

    public Execucao executar(Modulo modulo, int opcao, List<String> entradas) {
        return rodar(modulo, new String[]{Integer.toString(opcao)}, entradas);
    }

    private static Menu lerMenu(Execucao e) {
        String titulo = null;
        List<ItemMenu> itens = new ArrayList<>();
        for (String linha : e.saida().replace("\r", "").split("\n")) {
            Matcher t = TITULO_MENU.matcher(linha);
            Matcher i = ITEM_MENU.matcher(linha);
            if (titulo == null && t.matches()) {
                titulo = t.group(1);
            } else if (i.matches() && Integer.parseInt(i.group(1)) != 0) {
                itens.add(new ItemMenu(Integer.parseInt(i.group(1)), i.group(2)));
            }
        }
        return new Menu(titulo, List.copyOf(itens));
    }

    Path fontes(Modulo modulo) {
        return raiz.resolve(modulo.pasta()).resolve("estrutudaDados").resolve("src");
    }

    /** Compila src/*.java do modulo se algum fonte mudou desde a ultima compilacao. */
    synchronized Path compilar(Modulo modulo) {
        Path fontes = fontes(modulo);
        List<Path> arquivos;
        try (Stream<Path> s = Files.list(fontes)) {
            arquivos = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Nao foi possivel ler " + fontes, e);
        }
        long versao = arquivos.size();
        for (Path p : arquivos) {
            try {
                versao = versao * 31 + Files.getLastModifiedTime(p).toMillis();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        Path destino = compilados.resolve(modulo.chave());
        if (Long.valueOf(versao).equals(versoes.get(modulo.chave())) && Files.exists(destino.resolve("Main.class"))) {
            return destino;
        }
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) {
            throw new IllegalStateException("Compilador Java indisponivel: execute o portal com um JDK, nao um JRE.");
        }
        apagar(destino);
        DiagnosticCollector<JavaFileObject> diag = new DiagnosticCollector<>();
        try (StandardJavaFileManager fm = javac.getStandardFileManager(diag, Locale.getDefault(), StandardCharsets.UTF_8)) {
            Files.createDirectories(destino);
            boolean ok = javac.getTask(null, fm, diag,
                    // -g: tabela de variaveis locais, usada pelo rastreador (JDI) para mostrar os valores
                    List.of("-encoding", "UTF-8", "-nowarn", "-g", "-d", destino.toString()),
                    null, fm.getJavaFileObjectsFromPaths(arquivos)).call();
            if (!ok) {
                throw new IllegalStateException("Falha ao compilar " + modulo.chave() + ":\n" + diag.getDiagnostics()
                        .stream().map(d -> d.toString()).collect(Collectors.joining("\n")));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        versoes.put(modulo.chave(), versao);
        menus.remove(modulo.chave());
        return destino;
    }

    private Execucao rodar(Modulo modulo, String[] args, List<String> entradas) {
        Path classes = compilar(modulo);
        SaidaLimitada buffer = new SaidaLimitada(MAX_SAIDA);
        PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        AtomicReference<Throwable> falha = new AtomicReference<>();
        trava.lock();
        PrintStream out0 = System.out;
        PrintStream err0 = System.err;
        InputStream in0 = System.in;
        String ritmo0 = System.getProperty("ritmo.ms");
        long inicio = System.nanoTime();
        boolean esgotou;
        try (URLClassLoader cl = new URLClassLoader(new URL[]{classes.toUri().toURL()},
                ClassLoader.getPlatformClassLoader())) {
            System.setProperty("ritmo.ms", "0"); // sem pausas nem atraso por linha
            System.setOut(captura);
            System.setErr(captura);
            System.setIn(new EntradaEcoada(entradas, captura));
            Thread t = new Thread(null, () -> {
                try {
                    cl.loadClass("Main").getMethod("main", String[].class).invoke(null, (Object) args);
                } catch (InvocationTargetException e) {
                    falha.set(e.getCause());
                } catch (ReflectiveOperationException | RuntimeException | Error e) {
                    falha.set(e);
                }
            }, "modulo-" + modulo.chave(), 256L * 1024 * 1024);
            t.setDaemon(true);
            t.setContextClassLoader(cl);
            t.start();
            t.join(LIMITE_MS);
            esgotou = t.isAlive();
            if (esgotou) {
                t.interrupt();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            esgotou = true;
        } finally {
            System.setOut(out0);
            System.setErr(err0);
            System.setIn(in0);
            if (ritmo0 == null) {
                System.clearProperty("ritmo.ms");
            } else {
                System.setProperty("ritmo.ms", ritmo0);
            }
            trava.unlock();
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        Throwable erro = falha.get();
        boolean faltou = erro instanceof NoSuchElementException;
        String msgErro = erro == null || faltou ? null : erro.getClass().getSimpleName()
                + (erro.getMessage() == null ? "" : ": " + erro.getMessage());
        return Execucao.de(buffer.texto(), ms, faltou, esgotou, msgErro);
    }

    private static void apagar(Path dir) {
        if (!Files.exists(dir)) {
            return;
        }
        try (Stream<Path> s = Files.walk(dir)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Buffer que para de crescer em um limite (protege contra saidas gigantes). */
    private static final class SaidaLimitada extends ByteArrayOutputStream {
        private final int limite;
        private boolean cortado;

        SaidaLimitada(int limite) {
            this.limite = limite;
        }

        @Override
        public synchronized void write(int b) {
            if (count < limite) {
                super.write(b);
            } else {
                cortado = true;
            }
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            int cabe = Math.min(len, limite - count);
            if (cabe > 0) {
                super.write(b, off, cabe);
            }
            if (cabe < len) {
                cortado = true;
            }
        }

        synchronized String texto() {
            String s = toString(StandardCharsets.UTF_8);
            return cortado ? s + "\n[... saida cortada em " + limite / 1_000_000 + " MB ...]" : s;
        }
    }
}
