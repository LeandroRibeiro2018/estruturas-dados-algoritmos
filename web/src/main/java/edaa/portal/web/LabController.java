package edaa.portal.web;

import edaa.portal.lab.BloomLab;
import edaa.portal.lab.CountMinLab;
import edaa.portal.lab.FermatLab;
import edaa.portal.lab.HyperLogLogLab;
import edaa.portal.lab.KargerLab;
import edaa.portal.lab.PopularLab;
import edaa.portal.lab.QuickSortLab;
import edaa.portal.modulos.Catalogo;
import edaa.portal.modulos.Modulo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Laboratorios interativos da Aula 14 (estado na URL: cada tela pode ser compartilhada). */
@Controller
@RequestMapping("/lab/aula14")
public class LabController {
    private final Catalogo catalogo;

    public LabController(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    public String indice(Model model) {
        Modulo m = catalogo.porChave("aula14").orElseThrow();
        model.addAttribute("modulo", m);
        model.addAttribute("modulos", catalogo.todos());
        return "lab/indice";
    }

    @GetMapping("/bloom")
    public String bloom(@RequestParam(defaultValue = "32") int m, @RequestParam(defaultValue = "3") int k,
            @RequestParam(required = false) List<String> chaves, @RequestParam(defaultValue = "") String nova,
            @RequestParam(defaultValue = "") String acao, @RequestParam(defaultValue = "10000000") long dn,
            @RequestParam(defaultValue = "1") double dp,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        m = limitar(m, 8, 256);
        k = limitar(k, 1, 8);
        List<String> lista = chaves == null ? new ArrayList<>() : new ArrayList<>(chaves.stream()
                .map(String::trim).filter(s -> !s.isEmpty()).distinct().toList());
        String consulta = null;
        String texto = nova.trim();
        switch (acao) {
            case "inserir" -> {
                if (!texto.isEmpty() && !lista.contains(texto)) {
                    lista.add(texto);
                }
            }
            case "consultar" -> consulta = texto;
            case "exemplo" -> lista = new ArrayList<>(BloomLab.EXEMPLO);
            case "limpar" -> lista.clear();
            default -> { }
        }
        model.addAttribute("r", BloomLab.calcular(m, k, lista, consulta, "cacar".equals(acao)));
        model.addAttribute("dim", BloomLab.dimensionar(Math.max(1, Math.min(dn, 10_000_000_000L)),
                Math.max(0.0001, Math.min(dp, 50)) / 100));
        model.addAttribute("dn", dn);
        model.addAttribute("dp", dp);
        return pagina("bloom", frag, model);
    }

    @GetMapping("/countmin")
    public String countMin(@RequestParam(defaultValue = "5") int w, @RequestParam(defaultValue = "3") int d,
            @RequestParam(defaultValue = "") String fluxo, @RequestParam(defaultValue = "") String acao,
            @RequestParam(defaultValue = "") String chave, @RequestParam(defaultValue = "1") int qtd,
            @RequestParam(defaultValue = "") String consulta,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        w = limitar(w, 2, 40);
        d = limitar(d, 1, 8);
        List<String> f = new ArrayList<>(tokens(fluxo));
        switch (acao) {
            case "add" -> {
                for (int i = 0; i < limitar(qtd, 1, 1000) && !chave.isBlank(); i++) {
                    f.add(chave.trim());
                }
            }
            case "q7" -> f = new ArrayList<>(tokens("X X X X X X Y Y Y Z Z W"));
            case "hashtags" -> f = new ArrayList<>(tokens(String.join(" ", repetir("#pix", 40),
                    repetir("#golpe", 25), repetir("#futebol", 18), repetir("#chuva", 12), repetir("#eleicao", 9),
                    repetir("#receita", 6), repetir("#show", 4), repetir("#vagas", 3), repetir("#cinema", 2),
                    "#livros #praia #trem")));
            case "limpar" -> f.clear();
            default -> { }
        }
        if (f.size() > 20_000) {
            f = new ArrayList<>(f.subList(0, 20_000));
        }
        model.addAttribute("r", CountMinLab.calcular(w, d, f, consulta));
        return pagina("countmin", frag, model);
    }

    @GetMapping("/popular")
    public String popular(@RequestParam(defaultValue = PopularLab.JANELA_Q2) String janela,
            @RequestParam(defaultValue = "3, 11, 6, 2") String seq, @RequestParam(defaultValue = "3") int k,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        List<String> j = tokens(janela);
        if (j.isEmpty()) {
            j = tokens(PopularLab.JANELA_Q2);
        }
        if (j.size() > 200) {
            j = j.subList(0, 200);
        }
        int n = j.size();
        List<Integer> s = new ArrayList<>();
        for (String t : tokens(seq)) {
            try {
                int pos = Integer.parseInt(t);
                if (pos >= 1 && pos <= n) {
                    s.add(pos);
                }
            } catch (NumberFormatException ignorado) {
                // posicoes invalidas sao ignoradas
            }
        }
        model.addAttribute("r", PopularLab.calcular(j, s, limitar(k, 1, 50), semente()));
        model.addAttribute("janela", String.join(" ", j));
        return pagina("popular", frag, model);
    }

    @GetMapping("/karger")
    public String karger(@RequestParam(defaultValue = "laranja") String grafo,
            @RequestParam(defaultValue = "") String seq, @RequestParam(defaultValue = "") String acao,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        List<String> s = "reiniciar".equals(acao) ? List.of() : tokens(seq);
        model.addAttribute("r", KargerLab.calcular(grafo, s, "aleatoria".equals(acao), "ate2".equals(acao),
                "simular".equals(acao), semente()));
        return pagina("karger", frag, model);
    }

    @GetMapping("/fermat")
    public String fermat(@RequestParam(defaultValue = "561") long n, @RequestParam(defaultValue = "2") long a,
            @RequestParam(defaultValue = "10") int k,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        long nn = Math.max(5, Math.min(n, FermatLab.N_MAX));
        long aa = Math.max(2, Math.min(a, nn - 2));
        model.addAttribute("r", FermatLab.calcular(nn, aa, limitar(k, 1, 80), semente()));
        model.addAttribute("ajustado", nn != n || aa != a);
        return pagina("fermat", frag, model);
    }

    @GetMapping("/quicksort")
    public String quicksort(@RequestParam(defaultValue = "2000") int n,
            @RequestParam(defaultValue = "crescente") String entrada,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        String e = List.of("crescente", "decrescente", "aleatoria", "iguais").contains(entrada) ? entrada : "crescente";
        model.addAttribute("r", QuickSortLab.calcular(limitar(n, 5, 5000), e, semente()));
        return pagina("quicksort", frag, model);
    }

    @GetMapping("/hyperloglog")
    public String hyperloglog(@RequestParam(defaultValue = "10") int b, @RequestParam(defaultValue = "100000") long n,
            @RequestParam(defaultValue = "3") int rep,
            @RequestHeader(value = PortalController.FRAGMENTO, required = false) String frag, Model model) {
        model.addAttribute("r", HyperLogLogLab.calcular(limitar(b, 4, 16), Math.max(1, Math.min(n, 2_000_000)),
                limitar(rep, 1, 5), semente()));
        java.util.Map<Integer, Integer> opcoes = new java.util.LinkedHashMap<>();
        for (int i = 4; i <= 16; i++) {
            opcoes.put(i, 1 << i);
        }
        model.addAttribute("opcoesM", opcoes);
        return pagina("hyperloglog", frag, model);
    }

    private String pagina(String nome, String fragmento, Model model) {
        Modulo m = catalogo.porChave("aula14").orElseThrow();
        model.addAttribute("modulo", m);
        model.addAttribute("modulos", catalogo.todos());
        model.addAttribute("lab", m.laboratorios().stream().filter(l -> l.caminho().equals(nome)).findFirst()
                .orElseThrow());
        return fragmento != null ? "lab/" + nome + " :: painel" : "lab/" + nome;
    }

    private static long semente() {
        return ThreadLocalRandom.current().nextLong();
    }

    private static int limitar(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static List<String> tokens(String s) {
        if (s == null || s.isBlank()) {
            return List.of();
        }
        return Arrays.stream(s.trim().split("[\\s,;]+")).filter(t -> !t.isEmpty()).toList();
    }

    private static String repetir(String s, int vezes) {
        return String.join(" ", java.util.Collections.nCopies(vezes, s));
    }
}
