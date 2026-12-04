# Aula 14 — Algoritmos Probabilísticos

Projeto que resolve a lista de exercícios da Aula 14 (Centro Antifraude de
Pagamentos Instantâneos — Pix). Cada opção do menu é uma questão e executa
todos os itens dela, com os cálculos feitos pelo programa e conferidos por
simulação com semente fixa (os resultados se repetem a cada execução).

## Como executar

```bash
cd "aula14/estrutudaDados"
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Ou, pela raiz do repositório: `.\executar.ps1 14` (passo a passo).

## Questões implementadas

1. Modelando o risco — Bernoulli, linearidade, geométrica, uniforme, custo esperado
2. Elemento popular — determinístico (hash) x Las Vegas x Monte Carlo, janela n = 15
3. Quick Sort aleatorizado — ataque com entrada ordenada, valor esperado exato, pior caso
4. Teste de Fermat — 221, 341 (pseudoprimo) e 561 (Carmichael), com as potências intermediárias
5. Algoritmo de Karger — corte mínimo entre as contas-laranja e as investigadas
6. Bloom filter — m = 16, k = 3; falso positivo, dimensionamento e counting Bloom filter
7. Count-Min Sketch (d = 3, w = 5) e HyperLogLog (m = 1.024)
8. Quadro-resumo à diretoria — Las Vegas x Monte Carlo x estruturas probabilísticas x ML
9. Projeto — conciliação de lotes entre data centers por impressão digital polinomial

## Resumo das respostas

| Questão | Resultado principal |
|---|---|
| 1 | E[X] = 10; E[Y] = 500; P(Y ≤ 100) = 1 − 0,998¹⁰⁰ ≈ 18,14%; P(auditoria) = 1/10.000; E[C] = R$ 0,51 (R$ 510 mil/dia) → R$ 0,33 (R$ 330 mil/dia) |
| 2 | C2 é popular (5 de 15); o Las Vegas acha na 3ª tentativa (posições 3, 11, 6) com 45 comparações; p = 1/3 e E[T] = 3; MC com k = 10 erra (4/5)¹⁰ ≈ 10,74%; k = 21 (≤ 1%) e k = 31 (≤ 0,1%); com 20 tentativas o acerto é 98,85% (o “99%” é aproximado) |
| 3 | E[C(2)] = 1, E[C(3)] = 8/3, E[C(4)] = 29/6 (pior caso 1, 3, 6); P(pior caso, n = 10) = 2⁹/10! = 2/14.175 ≈ 0,0141% |
| 4 | 2²²⁰ mod 221 = 16 (testemunha); 21²²⁰ mod 221 = 1 (mentirosa); 2³⁴⁰ mod 341 = 1, 3³⁴⁰ mod 341 = 56; 561 passa nas bases 2 e 5; k = 80; O(k·b³) |
| 5 | \|V\| = 8, \|E\| = 14, corte mínimo 2 (D–E, C–F); a 1ª sequência acha esse corte, a 2ª o perde ao contrair D–E e devolve um corte de 6; P ≥ 1/28; 127 repetições |
| 6 | 9 bits ligados; K2 verdadeiro positivo, Q1 negativo garantido, Q2 falso positivo; 14,69% (fórmula) x 17,80% (empírica); 95,9 Mbit ≈ 12 MB, k = 7 (vs. 320 MB) |
| 7 | Estimativas X = 7, Y = 3, Z = 3, W = 1, V = 3; ε = 0,5437, δ = 0,0498; w = 2.719, d = 7; HLL 3,25% |
| 8 | Tabela comparativa, conversão LV → MC por Markov, ML x Fermat, NP-difícil, recomendação |
| 9 | A soma simples não detecta a troca de ordem; a impressão digital detecta já no 1º sorteio; só 2 dos 10.007 valores de r colidem (o limite teórico é 7) |

## Itens [IAG + curadoria]

Os itens 2f, 4f, 7f e 9f pedem interação com uma IA generativa, e a nota vem
da curadoria. O programa não substitui esse registro: ele traz o material de
referência para validar a resposta da IAG.

- **2f** — implementação Java de referência executada 10.000 vezes (média de
  tentativas ≈ 3; erro com k = 3 ≈ 8/27) e o que conferir no sorteio de
  índices do código Python (base 0, `randrange(n)`).
- **4f** — checklist: números de Carmichael, Miller-Rabin, Baillie-PSW, CSPRNG.
- **7f** — tabela de referência Bloom × Count-Min × HyperLogLog.
- **9f** — roteiro dos quatro registros pedidos (afirmação correta, verificação,
  hipótese implícita, alteração no enunciado).

Para entregar, registre o prompt usado, a resposta da IAG e a sua validação.

## Observações

- O algoritmo popular-LasVegas não tem limite de tentativas. O programa só
  usa um limite de segurança na demonstração da janela sem conta popular,
  em que ele nunca terminaria.
- Na Questão 3, a partição de Lomuto faz exatamente m − 1 comparações, como
  pede o item d. O valor esperado é calculado com frações exatas pela
  recorrência C(n) = (n − 1) + (2/n)·Σ C(k).
- Na Questão 5, a força bruta sobre os 127 cortes confirma que o corte
  mínimo é único e que o próximo menor tem 3 arestas.
