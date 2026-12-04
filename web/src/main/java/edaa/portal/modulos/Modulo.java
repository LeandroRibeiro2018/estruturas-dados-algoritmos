package edaa.portal.modulos;

import java.util.List;
import java.util.Map;

/**
 * Uma aula (ou prova) do repositorio.
 *
 * @param chave           identificador usado na URL (aula14, p1...)
 * @param pasta           pasta relativa a raiz do repositorio
 * @param rotulo          texto curto do cartao ("Aula 14", "P1")
 * @param titulo          tema da aula
 * @param resumo          uma frase sobre o que se estuda
 * @param diaADia         exemplos de uso no dia a dia
 * @param entradasPadrao  entradas sugeridas para os exercicios que leem do teclado
 * @param laboratorios    paginas interativas desta aula
 */
public record Modulo(
        String chave,
        String pasta,
        String rotulo,
        String titulo,
        String resumo,
        List<Exemplo> diaADia,
        Map<Integer, String> entradasPadrao,
        List<Laboratorio> laboratorios) {

    public record Exemplo(String titulo, String texto) {
    }

    /** @param questao exercicio do menu da aula que implementa o mesmo algoritmo (para ver o codigo executando) */
    public record Laboratorio(String caminho, String titulo, String descricao, int questao) {
    }

    public String entradaPadrao(int opcao) {
        return entradasPadrao.getOrDefault(opcao, "");
    }

    public boolean pedeEntrada(int opcao) {
        return entradasPadrao.containsKey(opcao);
    }
}
