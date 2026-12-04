package edaa.portal.web;

import edaa.portal.modulos.Catalogo;
import edaa.portal.modulos.Modulo;
import edaa.portal.modulos.RastreadorExecucao;
import edaa.portal.modulos.Rastro;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** JSON com a execucao gravada linha a linha, usado pela tela "codigo executando" (rastro.js). */
@RestController
public class RastroController {
    private final Catalogo catalogo;
    private final RastreadorExecucao rastreador;

    public RastroController(Catalogo catalogo, RastreadorExecucao rastreador) {
        this.catalogo = catalogo;
        this.rastreador = rastreador;
    }

    @PostMapping("/aula/{chave}/rastrear")
    public Rastro rastrear(@PathVariable String chave, @RequestParam int opcao,
            @RequestParam(defaultValue = "") String entradas) {
        Modulo m = catalogo.porChave(chave)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aula nao encontrada: " + chave));
        List<String> linhas = entradas.isBlank() ? List.of()
                : Arrays.asList(entradas.replace("\r", "").split("\n", -1));
        return rastreador.rastrear(m, opcao, linhas);
    }
}
