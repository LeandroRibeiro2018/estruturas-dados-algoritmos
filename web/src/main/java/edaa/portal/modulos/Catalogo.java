package edaa.portal.modulos;

import edaa.portal.modulos.Modulo.Exemplo;
import edaa.portal.modulos.Modulo.Laboratorio;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Lista das aulas, com os exemplos "no dia a dia" e as entradas sugeridas. */
@Component
public class Catalogo {

    private final List<Modulo> modulos = List.of(
            new Modulo("aula1", "aula1", "Aula 1", "Funções, Somatórios e Indução Matemática",
                    "Piso e teto, crescimento exponencial, busca binária e prova por indução.",
                    List.of(
                            new Exemplo("Paginação de resultados",
                                    "95 produtos, 10 por página: ⌈95/10⌉ = 10 páginas. O teto aparece em toda "
                                            + "loja virtual e em todo relatório paginado."),
                            new Exemplo("Reconexão do celular",
                                    "Quando a rede cai, apps tentam de novo em 1 s, 2 s, 4 s, 8 s... (backoff "
                                            + "exponencial) para não derrubar o servidor com tentativas."),
                            new Exemplo("Achar uma palavra no dicionário",
                                    "Abrir no meio e descartar metade a cada passo: busca binária, log₂ n passos. "
                                            + "O git bisect usa a mesma ideia para achar o commit com bug.")),
                    Map.of(1, "120", 2, "95\n10", 3, "4", 4, "6\n3\n8\n15\n21\n42\n57\n21",
                            5, "2\nSKU-1\n20\n3\nSKU-2\n5\n10", 6, "loja\n2\nroupas\n0\ncalcados\n0"),
                    List.of()),
            new Modulo("aula2", "aula2", "Aula 2", "Corretude de Algoritmos Iterativos e Recursivos",
                    "Invariantes de laço, buscas e algoritmos de ordenação.",
                    List.of(
                            new Exemplo("Ordenar cartas na mão",
                                    "Pegar uma carta e encaixá-la entre as já ordenadas é o Insertion Sort."),
                            new Exemplo("Juntar extratos de dois bancos",
                                    "Intercalar duas listas já ordenadas por data é o passo de junção do Merge Sort."),
                            new Exemplo("Fila de reprocessamento",
                                    "Pedidos que falharam voltam para o fim da fila até um limite de tentativas.")),
                    Map.of(1, "SKU-1004", 4, "true\n1000000\ntrue\nfalse", 8, "11"),
                    List.of()),
            new Modulo("aula3", "aula3", "Aula 3", "Análise Assintótica e Algoritmos Iterativos",
                    "Notação O, Ω e Θ; contar operações de laços.",
                    List.of(
                            new Exemplo("Por que o sistema ficou lento com mais clientes?",
                                    "Um laço dentro de outro (O(n²)) com 1.000 clientes faz 1 milhão de passos; "
                                            + "com 100.000 clientes, 10 bilhões."),
                            new Exemplo("Escolher a estrutura certa",
                                    "Procurar CPF em lista (O(n)) x em índice (O(log n)): a diferença só aparece "
                                            + "quando os dados crescem.")),
                    Map.of(), List.of()),
            new Modulo("aula4", "aula4", "Aula 4", "Análise Assintótica e Algoritmos Recursivos",
                    "Recorrências, Teorema Mestre, Merge Sort x Quick Sort.",
                    List.of(
                            new Exemplo("Dividir para conquistar",
                                    "Corrigir 1.000 provas dividindo entre monitores, que dividem de novo... "
                                            + "é a recorrência T(n) = 2T(n/2) + n."),
                            new Exemplo("Ordenação nas linguagens",
                                    "Bibliotecas usam variações de Merge Sort (estável, para objetos) e Quick Sort "
                                            + "(rápido em memória, para números).")),
                    Map.of(), List.of()),
            new Modulo("aula6", "aula6", "Aula 6", "Lista Ligada, Pilha e Fila",
                    "Estruturas lineares e suas operações em O(1).",
                    List.of(
                            new Exemplo("Ctrl+Z e botão Voltar", "Desfazer e o histórico do navegador são pilhas (LIFO)."),
                            new Exemplo("Fila do atendimento e da impressora",
                                    "Quem chega primeiro é atendido primeiro (FIFO)."),
                            new Exemplo("Playlist", "Próxima/anterior em uma playlist é uma lista duplamente ligada.")),
                    Map.of(), List.of()),
            new Modulo("aula7", "aula7", "Aula 7", "Árvores Binárias e seus Percursos",
                    "Árvore binária de busca, remoção e percursos.",
                    List.of(
                            new Exemplo("Pastas do computador", "O explorador de arquivos percorre uma árvore."),
                            new Exemplo("Árvore de decisão",
                                    "\"Tem febre? Sim → tem tosse? ...\": cada pergunta é um nó binário."),
                            new Exemplo("Autocompletar e índices", "Buscar por chave ordenada em O(altura).")),
                    Map.of(), List.of()),
            new Modulo("aula8", "aula8", "Aula 8", "Árvores Balanceadas e Filas de Prioridade",
                    "AVL (rotações), heap e Heap Sort.",
                    List.of(
                            new Exemplo("Triagem do pronto-socorro",
                                    "O mais grave é atendido primeiro, não quem chegou antes: fila de prioridade (heap)."),
                            new Exemplo("Índice de banco de dados",
                                    "Árvores balanceadas garantem busca em O(log n) mesmo com inserções em ordem."),
                            new Exemplo("Top 10 mais vendidos", "Um heap mantém os k maiores de um fluxo.")),
                    Map.of(), List.of()),
            new Modulo("aula9", "aula9", "Aula 9", "Algoritmos em Grafos",
                    "Representações, DFS, BFS, caminhos eulerianos e hamiltonianos.",
                    List.of(
                            new Exemplo("\"Pessoas que você talvez conheça\"",
                                    "Amigos de amigos são os vértices a distância 2 numa BFS."),
                            new Exemplo("Sair de um labirinto", "A DFS segue um caminho até o fim e volta (backtracking)."),
                            new Exemplo("Rota do carteiro e do entregador",
                                    "Passar por todas as ruas uma vez (Euler) x visitar todos os endereços (Hamilton).")),
                    Map.of(), List.of()),
            new Modulo("aula11", "aula11", "Aula 11", "Algoritmos Gulosos",
                    "Troco, mochila fracionária, Dijkstra e Kruskal.",
                    List.of(
                            new Exemplo("Troco no caixa", "Dar sempre a maior moeda possível funciona no real — mas não em qualquer sistema."),
                            new Exemplo("GPS", "O menor caminho entre dois pontos de um mapa é o problema do Dijkstra."),
                            new Exemplo("Cabear um prédio gastando menos", "Árvore geradora mínima (Kruskal).")),
                    Map.of(), List.of()),
            new Modulo("aula12", "aula12", "Aula 12", "Programação Dinâmica",
                    "Fibonacci, mochila 0-1 e Bellman-Ford.",
                    List.of(
                            new Exemplo("Escolher projetos com orçamento fixo",
                                    "Cada projeto tem custo e retorno; entra ou não entra: mochila 0-1."),
                            new Exemplo("Roteamento na internet",
                                    "Protocolos de vetor de distância (como o RIP) seguem a ideia do Bellman-Ford."),
                            new Exemplo("Arbitragem de câmbio",
                                    "Um ciclo de conversões que dá lucro é um ciclo negativo (usando −log das taxas).")),
                    Map.of(), List.of()),
            new Modulo("aula14", "aula14", "Aula 14", "Algoritmos Probabilísticos",
                    "Las Vegas, Monte Carlo e estruturas de dados probabilísticas — Centro Antifraude Pix.",
                    List.of(
                            new Exemplo("Senha vazada e lista de golpes",
                                    "Um Bloom filter responde em microssegundos se uma chave \"talvez\" está numa "
                                            + "lista enorme; só nesse caso consulta o servidor."),
                            new Exemplo("Assuntos do momento",
                                    "Count-Min Sketch conta hashtags ou contas recebedoras num fluxo sem guardar um "
                                            + "contador para cada uma."),
                            new Exemplo("Visitantes únicos",
                                    "HyperLogLog (Redis PFCOUNT, APPROX_COUNT_DISTINCT em bancos analíticos) conta "
                                            + "milhões de distintos com ~1 KB."),
                            new Exemplo("Cadeado do HTTPS",
                                    "Gerar chaves criptográficas exige testar primalidade de números enormes com "
                                            + "testes probabilísticos.")),
                    Map.of(),
                    List.of(
                            new Laboratorio("bloom", "Bloom filter: lista de chaves Pix de golpe",
                                    "Insira chaves, consulte e caçe um falso positivo.", 6),
                            new Laboratorio("countmin", "Count-Min Sketch: contas recebedoras em alta",
                                    "Registre transferências e veja a matriz e as estimativas.", 7),
                            new Laboratorio("popular", "Conta dominante: Las Vegas x Monte Carlo",
                                    "Sorteie posições, veja as tentativas e simule 10.000 execuções.", 2),
                            new Laboratorio("karger", "Karger: separando a rede de contas-laranja",
                                    "Clique nas arestas para contrair ou deixe o acaso escolher.", 5),
                            new Laboratorio("fermat", "Teste de Fermat: o número é primo?",
                                    "Exponenciação modular passo a passo, mentirosas e Carmichael.", 4),
                            new Laboratorio("quicksort", "Quick Sort sob ataque",
                                    "Pivô fixo x aleatório com entradas preparadas por um adversário.", 3),
                            new Laboratorio("hyperloglog", "HyperLogLog: dispositivos distintos por conta",
                                    "Estime milhões de distintos com poucos registradores.", 7))),
            new Modulo("p1", "provas/p1", "P1", "Plano de Reflorestamento Sustentável com Drones",
                    "Prova P1: análise de algoritmos aplicada a um cenário de drones.",
                    List.of(new Exemplo("Planejamento com dados ordenados",
                            "Encontrar um talhão num cadastro ordenado com busca binária em ⌈log₂ n⌉ + 1 passos.")),
                    Map.of(3, "1000000\n-1"),
                    List.of()),
            new Modulo("p2", "provas/p2", "P2", "Estruturas de Dados na Linha de Produção (BigO Motors)",
                    "Prova P2: fila, pilha, lista, árvores, AVL e grafos numa fábrica.",
                    List.of(new Exemplo("Fábrica de veículos",
                            "Fila na entrada da linha, pilha de retrabalho, árvore de montagem e BFS para distribuir peças.")),
                    Map.of(), List.of()));

    public List<Modulo> todos() {
        return modulos;
    }

    public Optional<Modulo> porChave(String chave) {
        return modulos.stream().filter(m -> m.chave().equalsIgnoreCase(chave)).findFirst();
    }
}
