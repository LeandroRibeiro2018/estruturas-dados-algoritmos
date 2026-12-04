package edaa.portal.modulos;

import java.util.List;
import java.util.Map;

/**
 * Execucao gravada linha a linha pelo depurador: cada passo diz onde o
 * programa estava, com quais variaveis, e quanto da saida ja tinha sido impresso.
 *
 * @param fontes      arquivo -> linhas do codigo-fonte (so os arquivos que aparecem nos passos)
 * @param docs        chave do metodo ou da classe -> comentario Javadoc em texto simples
 * @param passos      linhas executadas, em ordem
 * @param saida       saida completa do programa
 * @param truncado    true se o limite de passos foi atingido (o resto rodou sem gravar)
 * @param acelerados  quantas linhas deixaram de ser gravadas por repetirem demais (lacos longos)
 */
public record Rastro(
        String modulo,
        int opcao,
        String tituloExplicacao,
        String explicacao,
        Map<String, List<String>> fontes,
        Map<String, String> docs,
        List<Passo> passos,
        String saida,
        boolean truncado,
        int acelerados,
        boolean tempoEsgotado,
        String erro,
        long milissegundos) {

    /**
     * @param arquivo    arquivo-fonte (ex.: BloomFilter.java)
     * @param linha      linha 1-based prestes a executar
     * @param classe     classe declarante (sem pacote)
     * @param metodo     nome legivel do metodo
     * @param doc        chave em {@link Rastro#docs()} do metodo, ou null
     * @param pilha      chamadas ativas do modulo, da mais externa para a atual
     * @param variaveis  locais visiveis e campos de this
     * @param saida      tamanho da saida (em caracteres) ja impressa neste passo
     * @param acelerou   true se, a partir daqui, esta linha deixa de ser gravada
     */
    public record Passo(String arquivo, int linha, String classe, String metodo, String doc,
            List<String> pilha, List<Variavel> variaveis, int saida, boolean acelerou) {
    }

    public record Variavel(String nome, String tipo, String valor) {
    }
}
