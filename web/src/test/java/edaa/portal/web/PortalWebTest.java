package edaa.portal.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

/** Sobe o servidor de verdade e renderiza todas as paginas. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PortalWebTest {
    private final HttpClient http = HttpClient.newHttpClient();

    @Autowired
    private Environment env;

    private HttpResponse<String> get(String caminho, boolean fragmento) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(url(caminho));
        if (fragmento) {
            b.header(PortalController.FRAGMENTO, "1");
        }
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI url(String caminho) {
        return URI.create("http://localhost:" + env.getProperty("local.server.port") + caminho);
    }

    @Test
    void paginaInicialListaTodasAsAulas() throws Exception {
        HttpResponse<String> r = get("/", false);
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("Algoritmos Probabilísticos"));
        assertTrue(r.body().contains("/aula/p2"));
    }

    @Test
    void todasAsAulasRenderizam() throws Exception {
        for (String c : new String[]{"aula1", "aula2", "aula3", "aula4", "aula6", "aula7", "aula8", "aula9", "aula11",
            "aula12", "aula14", "p1", "p2"}) {
            HttpResponse<String> r = get("/aula/" + c, false);
            assertEquals(200, r.statusCode(), c);
            assertTrue(r.body().contains("Executar"), c);
        }
        assertEquals(404, get("/aula/inexistente", false).statusCode());
    }

    @Test
    void executarDevolveSoOFragmentoComOCabecalho() throws Exception {
        String corpo = "opcao=1&entradas=" + URLEncoder.encode("120", StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(url("/aula/aula1/executar"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header(PortalController.FRAGMENTO, "1")
                .POST(HttpRequest.BodyPublishers.ofString(corpo)).build();
        HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, r.statusCode());
        assertTrue(r.body().trim().startsWith("<div id=\"resultado\""), r.body());
        assertTrue(r.body().contains("Quantidade: 120"));
        assertFalse(r.body().contains("<html"));
    }

    @Test
    void rastrearDevolveJsonComPassosEFontes() throws Exception {
        HttpRequest req = HttpRequest.newBuilder(url("/aula/aula14/rastrear"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("opcao=4")).build();
        HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.headers().firstValue("Content-Type").orElse("").contains("json"));
        assertTrue(r.body().contains("\"passos\":[{"), r.body().substring(0, Math.min(400, r.body().length())));
        assertTrue(r.body().contains("\"Fermat.java\""));
        // a pagina da aula e os laboratorios oferecem o botao
        assertTrue(get("/aula/aula14", false).body().contains("data-rastrear"));
        assertTrue(get("/lab/aula14/fermat", false).body().contains("data-opcao=\"4\""));
    }

    @Test
    void laboratoriosRenderizamCompletosEEmFragmento() throws Exception {
        String[] caminhos = {"/lab/aula14", "/lab/aula14/bloom?acao=exemplo", "/lab/aula14/bloom?acao=cacar&m=16",
            "/lab/aula14/countmin?acao=q7&consulta=V", "/lab/aula14/popular",
            "/lab/aula14/popular?janela=A+B+C+D+E&seq=", "/lab/aula14/karger?acao=simular",
            "/lab/aula14/karger?seq=A-B,C-D,A-C,E-F,G-H,E-G", "/lab/aula14/fermat?n=561&a=5",
            "/lab/aula14/quicksort?n=500&entrada=iguais", "/lab/aula14/hyperloglog?b=8&n=20000"};
        for (String c : caminhos) {
            HttpResponse<String> completo = get(c, false);
            assertEquals(200, completo.statusCode(), c);
            assertTrue(completo.body().contains("<html"), c);
            if (!c.equals("/lab/aula14")) {
                HttpResponse<String> frag = get(c, true);
                assertEquals(200, frag.statusCode(), c);
                assertTrue(frag.body().trim().startsWith("<div id=\"painel\""), c);
            }
        }
    }
}
