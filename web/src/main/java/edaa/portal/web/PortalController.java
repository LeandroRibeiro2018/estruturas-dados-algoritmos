package edaa.portal.web;

import edaa.portal.modulos.Catalogo;
import edaa.portal.modulos.Execucao;
import edaa.portal.modulos.ExecutorModulos;
import edaa.portal.modulos.Modulo;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PortalController {
    /** Cabecalho enviado pelo app.js: devolve so o fragmento a ser trocado na pagina. */
    public static final String FRAGMENTO = "X-Fragmento";

    private final Catalogo catalogo;
    private final ExecutorModulos executor;

    public PortalController(Catalogo catalogo, ExecutorModulos executor) {
        this.catalogo = catalogo;
        this.executor = executor;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("modulos", catalogo.todos());
        return "index";
    }

    @GetMapping("/aula/{chave}")
    public String aula(@PathVariable String chave, Model model) {
        preparar(modulo(chave), model);
        return "aula";
    }

    @PostMapping("/aula/{chave}/executar")
    public String executar(@PathVariable String chave, @RequestParam int opcao,
            @RequestParam(defaultValue = "") String entradas,
            @RequestHeader(value = FRAGMENTO, required = false) String fragmento, Model model) {
        Modulo m = modulo(chave);
        List<String> linhas = entradas.isBlank() ? List.of()
                : Arrays.asList(entradas.replace("\r", "").split("\n", -1));
        Execucao resultado = executor.executar(m, opcao, linhas);
        model.addAttribute("modulo", m);
        model.addAttribute("opcao", opcao);
        model.addAttribute("resultado", resultado);
        if (fragmento != null) {
            return "aula :: resultado";
        }
        preparar(m, model);
        return "aula";
    }

    private void preparar(Modulo m, Model model) {
        model.addAttribute("modulo", m);
        model.addAttribute("menu", executor.menu(m));
        model.addAttribute("modulos", catalogo.todos());
    }

    private Modulo modulo(String chave) {
        return catalogo.porChave(chave)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aula nao encontrada: " + chave));
    }
}
