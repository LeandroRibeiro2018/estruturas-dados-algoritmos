# Portal web (Spring Boot + Thymeleaf)

Front-end visual e interativo para todas as aulas do repositório.

- **Todas as aulas e provas**: cada página lista os exercícios do menu da aula.
  Ao clicar em **Executar**, o portal roda o mesmo código Java do terminal e
  mostra a explicação e a saída, formatadas. Ao lado ficam exemplos de uso no
  dia a dia.
- **Código executando**: o botão **Ver código executando** abre, por cima da
  página, uma tela translúcida que reproduz a execução linha a linha. Ela mostra:
  - o código-fonte com a linha atual destacada e as já executadas marcadas;
  - as variáveis, com as que mudaram em destaque;
  - a pilha de chamadas;
  - a explicação do algoritmo (Javadoc da classe) e do método atual;
  - a saída impressa até aquele ponto.

  Os controles são: reproduzir/pausar (espaço), passo a passo (← →), barra de
  posição, velocidade e "pular linhas do Main". O endereço `#rastro-N` abre direto
  o exercício N, e cada laboratório da Aula 14 tem o mesmo botão apontando para
  a questão correspondente.
- **Laboratórios da Aula 14**: páginas interativas para os algoritmos
  probabilísticos.

| Laboratório | O que dá para fazer |
|---|---|
| Bloom filter | inserir e consultar chaves Pix, ver os bits, caçar um falso positivo, dimensionar para 10 milhões de chaves |
| Count-Min Sketch | registrar transferências, ver a matriz em mapa de calor, comparar a estimativa com o valor real |
| Conta dominante | Las Vegas x Monte Carlo com sorteios fixos ou aleatórios e simulação de 10.000 execuções |
| Karger | clicar nas arestas para contraí-las, sortear, executar 5.000 vezes |
| Teste de Fermat | exponenciação modular passo a passo, bases mentirosas, números de Carmichael |
| Quick Sort sob ataque | pivô fixo x aleatório com entradas crescente, aleatória ou iguais |
| HyperLogLog | estimar até 2 milhões de distintos e ver o erro e os registradores |

## Como executar

Requisito: **JDK 21**. Não precisa instalar o Maven: o wrapper baixa o Maven
e as dependências na primeira execução.

```powershell
cd web
.\mvnw.cmd spring-boot:run      # Windows
```

```bash
cd web
./mvnw spring-boot:run          # Git Bash, Linux ou macOS
```

Abra <http://localhost:8080>.

Testes: `./mvnw test` (lógica dos laboratórios conferida com os resultados da
lista, execução real de todos os módulos e renderização de todas as páginas).

## Como funciona

- **Exercícios das aulas** (`modulos/ExecutorModulos`): compila
  `src/*.java` de cada módulo sem alterar nada nele e executa
  `Main.main(opção)` num classloader isolado, capturando `System.out`.
  O código é recompilado sozinho quando algum fonte muda. As entradas de
  teclado (aulas 1 e 2 e P1) vêm do formulário e aparecem na saída como se
  tivessem sido digitadas. As execuções são feitas uma de cada vez,
  porque `System.out` é global: o portal é uma ferramenta local de estudo,
  não um servidor multiusuário.
- **Código executando** (`modulos/RastreadorExecucao`, `static/js/rastro.js`):
  - O módulo é compilado com `-g` e roda numa JVM filha controlada pelo
    depurador do Java (JDI).
  - Cada linha das classes do módulo recebe um breakpoint. Em cada parada, o
    servidor grava a linha, as variáveis, a pilha e quanto da saída já saiu.
  - Para os laços longos não esgotarem o limite de 2.500 passos, uma linha
    gravada 30 vezes deixa de ser gravada e o programa segue até o fim.
  - O navegador recebe tudo em JSON (`POST /aula/{chave}/rastrear`) e reproduz
    sem voltar ao servidor.
  - As explicações vêm dos comentários do próprio código.
- **Interatividade** (`static/js/app.js`): formulários e links com
  `data-alvo` pedem ao servidor só o fragmento Thymeleaf
  (`X-Fragmento: 1`) e trocam aquele trecho da página. Sem JavaScript, tudo
  continua funcionando com recarga completa. O estado dos laboratórios fica
  na URL, então dá para copiar o endereço e compartilhar a tela.
- **Laboratórios** (`lab/*Lab.java`): implementações próprias, pequenas e
  com hash real (SHA-256), porque as classes dos módulos estão no pacote
  padrão e não podem ser importadas por código em pacote. O Count-Min usa
  as funções hash do enunciado da Questão 7 quando w = 5 e d = 3.

## Configuração

`portal.raiz` (em `application.properties` ou `--portal.raiz=...`) aponta a
pasta raiz do repositório. Se ficar vazio, o portal sobe a partir da pasta
atual até encontrar `executar.sh` e `aula1/`.

## Próximos passos

O portal genérico já cobre todas as aulas. Os próximos laboratórios
interativos podem seguir o mesmo padrão da Aula 14 (uma classe `*Lab` e um
template com `th:fragment="painel"`). Candidatos: rotações AVL (aula 8),
BFS/DFS animados (aula 9), Dijkstra passo a passo (aula 11) e a tabela da
mochila 0-1 (aula 12).

## Publicar no Render

O repositório já tem `Dockerfile`, `.dockerignore` e `render.yaml` na raiz.

1. Em <https://dashboard.render.com>, clique em **New + → Blueprint** e escolha
   este repositório (e o branch). O Render lê o `render.yaml` e cria o serviço
   `edaa-portal` no plano gratuito.
2. O primeiro build leva alguns minutos. Depois, cada push no branch publica
   sozinho.
3. O endereço fica em `https://edaa-portal.onrender.com`, ou com um sufixo se
   o nome já estiver em uso.

A imagem usa um JDK, porque o portal compila as aulas e usa o depurador. A
memória está ajustada para os 512 MB do plano gratuito: testado com
`docker run --memory=512m`, o pico foi de cerca de 190 MB rodando e rastreando
todas as aulas. No plano gratuito, o serviço dorme depois de uns 15 minutos sem
acesso, e o primeiro acesso seguinte leva cerca de 1 minuto.

Para testar a imagem localmente:

```bash
docker build -t edaa-portal .
docker run --memory=512m -p 8080:8080 edaa-portal
```
