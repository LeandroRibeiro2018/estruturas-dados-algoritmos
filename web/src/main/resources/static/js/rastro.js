// Tela "código executando": abre por cima da página (fundo translúcido) e reproduz, linha a linha,
// a execução gravada pelo depurador no servidor (POST /aula/{chave}/rastrear). Mostra o código com a
// linha atual, as variáveis (destacando o que mudou), a pilha de chamadas, a explicação do método
// (Javadoc do próprio código) e a saída do programa até aquele ponto.
(() => {
  const PALAVRAS = new Set(('abstract assert boolean break byte case catch char class const continue default do double ' +
    'else enum extends final finally float for if implements import instanceof int interface long native new ' +
    'package private protected public record return short static super switch synchronized this throw throws ' +
    'try var void volatile while true false null yield').split(' '));

  let estado = null; // { r, i, visiveis, tocando, timer, arquivo, linhasHtml }

  const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

  /** Realce simples de sintaxe Java, linha a linha, com estado para comentários de bloco. */
  function colorir(linhas) {
    let emBloco = false;
    return linhas.map((linha) => {
      let html = '';
      let i = 0;
      while (i < linha.length) {
        if (emBloco) {
          const fim = linha.indexOf('*/', i);
          const ate = fim < 0 ? linha.length : fim + 2;
          html += '<span class="tk-com">' + esc(linha.slice(i, ate)) + '</span>';
          emBloco = fim < 0;
          i = ate;
          continue;
        }
        const resto = linha.slice(i);
        let m;
        if (resto.startsWith('//')) {
          html += '<span class="tk-com">' + esc(resto) + '</span>';
          break;
        }
        if (resto.startsWith('/*')) {
          emBloco = true;
          continue;
        }
        if ((m = /^"(?:[^"\\]|\\.)*"?|^'(?:[^'\\]|\\.)*'?/.exec(resto))) {
          html += '<span class="tk-str">' + esc(m[0]) + '</span>';
        } else if ((m = /^\d[\d_]*(?:\.\d+)?[lLfFdD]?/.exec(resto))) {
          html += '<span class="tk-num">' + esc(m[0]) + '</span>';
        } else if ((m = /^[A-Za-z_$][\w$]*/.exec(resto))) {
          const w = m[0];
          const cls = PALAVRAS.has(w) ? 'tk-kw' : /^[A-Z]/.test(w) ? 'tk-tipo' : (resto[w.length] === '(' ? 'tk-fn' : '');
          html += cls ? '<span class="' + cls + '">' + w + '</span>' : w;
        } else {
          m = [resto[0]];
          html += esc(m[0]);
        }
        i += m[0].length;
      }
      return html;
    });
  }

  function el(tag, cls, texto) {
    const e = document.createElement(tag);
    if (cls) e.className = cls;
    if (texto != null) e.textContent = texto;
    return e;
  }

  function montarTela(titulo) {
    const tela = el('div', 'rastro');
    tela.setAttribute('role', 'dialog');
    tela.setAttribute('aria-modal', 'true');
    tela.setAttribute('aria-label', 'Código executando');
    tela.innerHTML = `
      <div class="rastro-janela">
        <header class="rastro-cab">
          <div>
            <span class="rastro-selo">código executando</span>
            <strong class="rastro-titulo"></strong>
          </div>
          <div class="rastro-cab-dir">
            <span class="rastro-contador"></span>
            <button type="button" class="rastro-fechar" aria-label="Fechar (Esc)">×</button>
          </div>
        </header>
        <div class="rastro-corpo">
          <div class="rastro-esq">
            <nav class="rastro-abas" aria-label="Arquivos"></nav>
            <div class="rastro-codigo" tabindex="0"><div class="rastro-carregando">
              <span class="giro" aria-hidden="true"></span>
              <p><strong>Executando com o depurador…</strong></p>
              <p>Cada linha do programa está sendo gravada com as variáveis daquele instante.</p>
            </div></div>
            <section class="rastro-console">
              <h4>Saída do programa</h4>
              <pre></pre>
            </section>
          </div>
          <aside class="rastro-dir">
            <details class="rastro-sobre" open>
              <summary>Sobre o exercício</summary>
              <div class="rastro-sobre-texto"></div>
            </details>
            <section class="rastro-classe" hidden>
              <h4>Algoritmo / estrutura: <span class="rastro-classe-nome"></span></h4>
              <pre class="rastro-doc-classe"></pre>
            </section>
            <section class="rastro-metodo">
              <h4>Método atual</h4>
              <p class="rastro-metodo-nome"></p>
              <pre class="rastro-doc"></pre>
            </section>
            <section>
              <h4>Variáveis</h4>
              <table class="rastro-vars"><tbody></tbody></table>
            </section>
            <section>
              <h4>Pilha de chamadas</h4>
              <ol class="rastro-pilha"></ol>
            </section>
          </aside>
        </div>
        <footer class="rastro-controles">
          <button type="button" data-acao="inicio" title="Início (Home)">⏮</button>
          <button type="button" data-acao="voltar" title="Passo anterior (←)">◀</button>
          <button type="button" data-acao="tocar" class="rastro-tocar" title="Reproduzir / pausar (espaço)">▶</button>
          <button type="button" data-acao="avancar" title="Próximo passo (→)">▶︎|</button>
          <button type="button" data-acao="fim" title="Fim (End)">⏭</button>
          <input type="range" class="rastro-barra" min="0" value="0" aria-label="Posição na execução">
          <label class="rastro-vel">Velocidade
            <input type="range" min="0" max="100" value="55" aria-label="Velocidade">
          </label>
          <label class="rastro-pular"><input type="checkbox"> pular linhas do Main</label>
        </footer>
      </div>`;
    tela.querySelector('.rastro-titulo').textContent = titulo;
    document.body.append(tela);
    document.body.classList.add('rastro-aberto');
    tela.querySelector('.rastro-fechar').focus();

    tela.addEventListener('click', (ev) => {
      if (ev.target === tela || ev.target.closest('.rastro-fechar')) {
        fechar();
        return;
      }
      const b = ev.target.closest('[data-acao]');
      if (b && estado) {
        acao(b.dataset.acao);
      }
      const aba = ev.target.closest('[data-arquivo]');
      if (aba && estado) {
        mostrarArquivo(aba.dataset.arquivo, null);
      }
    });
    tela.querySelector('.rastro-barra').addEventListener('input', (ev) => {
      if (estado) {
        pausar();
        irPara(Number(ev.target.value));
      }
    });
    tela.querySelector('.rastro-pular input').addEventListener('change', (ev) => {
      if (!estado) return;
      const atual = estado.visiveis[estado.i];
      filtrar(ev.target.checked);
      const prox = estado.visiveis.findIndex((p) => p >= atual);
      irPara(prox < 0 ? estado.visiveis.length - 1 : prox);
    });
    return tela;
  }

  function fechar() {
    pausar();
    document.querySelector('.rastro')?.remove();
    document.body.classList.remove('rastro-aberto');
    if (location.hash.startsWith('#rastro-')) history.replaceState(null, '', location.pathname + location.search);
    estado?.origem?.focus();
    estado = null;
  }

  function filtrar(pularMain) {
    const todos = estado.r.passos.map((_, i) => i);
    const semMain = todos.filter((i) => estado.r.passos[i].arquivo !== 'Main.java');
    estado.visiveis = pularMain && semMain.length ? semMain : todos;
    const barra = estado.tela.querySelector('.rastro-barra');
    barra.max = Math.max(0, estado.visiveis.length - 1);
  }

  function atraso() {
    const v = Number(estado.tela.querySelector('.rastro-vel input').value); // 0..100
    return Math.round(1500 * Math.pow(0.955, v)); // ~1500 ms (lento) a ~15 ms (rápido)
  }

  function tocar() {
    if (estado.i >= estado.visiveis.length - 1) {
      irPara(0);
    }
    estado.tocando = true;
    estado.tela.querySelector('.rastro-tocar').textContent = '⏸';
    const passo = () => {
      if (!estado || !estado.tocando) return;
      if (estado.i >= estado.visiveis.length - 1) {
        pausar();
        return;
      }
      irPara(estado.i + 1);
      estado.timer = setTimeout(passo, atraso());
    };
    estado.timer = setTimeout(passo, atraso());
  }

  function pausar() {
    if (!estado) return;
    estado.tocando = false;
    clearTimeout(estado.timer);
    const b = estado.tela?.querySelector('.rastro-tocar');
    if (b) b.textContent = '▶';
  }

  function acao(nome) {
    const n = estado.visiveis.length;
    if (nome === 'tocar') {
      estado.tocando ? pausar() : tocar();
      return;
    }
    pausar();
    if (nome === 'inicio') irPara(0);
    if (nome === 'fim') irPara(n - 1);
    if (nome === 'voltar') irPara(Math.max(0, estado.i - 1));
    if (nome === 'avancar') irPara(Math.min(n - 1, estado.i + 1));
  }

  function mostrarArquivo(arquivo, linhaAtual) {
    const t = estado.tela;
    const caixa = t.querySelector('.rastro-codigo');
    if (estado.arquivo !== arquivo) {
      estado.arquivo = arquivo;
      if (!estado.html[arquivo]) {
        estado.html[arquivo] = colorir(estado.r.fontes[arquivo] || []);
      }
      const ol = el('ol', 'rastro-linhas');
      ol.innerHTML = estado.html[arquivo].map((h, k) =>
        `<li data-n="${k + 1}"><span class="ln">${k + 1}</span><code>${h || ' '}</code></li>`).join('');
      caixa.replaceChildren(ol);
      t.querySelectorAll('.rastro-abas [data-arquivo]').forEach((a) =>
        a.classList.toggle('ativa', a.dataset.arquivo === arquivo));
    }
    // linhas já executadas até aqui (neste arquivo) ficam marcadas
    const visitadas = new Set();
    const limite = estado.visiveis[estado.i];
    for (let k = 0; k <= limite; k++) {
      const p = estado.r.passos[k];
      if (p.arquivo === arquivo) visitadas.add(p.linha);
    }
    caixa.querySelectorAll('li').forEach((li) => {
      const n = Number(li.dataset.n);
      li.classList.toggle('visitada', visitadas.has(n));
      li.classList.toggle('atual', n === linhaAtual);
    });
    const atual = caixa.querySelector('li.atual');
    if (atual) {
      const topo = atual.offsetTop - caixa.clientHeight / 2 + atual.clientHeight / 2;
      // perto: rolagem suave (dá para seguir o salto com os olhos); longe ou tocando rápido: direto
      const longe = Math.abs(caixa.scrollTop - topo) > caixa.clientHeight;
      caixa.scrollTo({ top: Math.max(0, topo), behavior: longe || (estado.tocando && atraso() < 120) ? 'auto' : 'smooth' });
    }
  }

  function anteriorNoMesmoMetodo(k) {
    const p = estado.r.passos[k];
    for (let j = k - 1; j >= 0; j--) {
      const q = estado.r.passos[j];
      if (q.pilha.length === p.pilha.length && q.metodo === p.metodo) return q;
      if (q.pilha.length < p.pilha.length) return null; // saiu do método: variáveis novas
    }
    return null;
  }

  function irPara(i) {
    estado.i = i;
    const t = estado.tela;
    const k = estado.visiveis[i];
    const p = estado.r.passos[k];
    if (!p) return;
    t.querySelector('.rastro-barra').value = i;
    t.querySelector('.rastro-contador').textContent = `passo ${i + 1} de ${estado.visiveis.length}`;
    mostrarArquivo(p.arquivo, p.linha);

    // método atual e sua explicação
    t.querySelector('.rastro-metodo-nome').textContent = `${p.metodo}  ·  ${p.arquivo}:${p.linha}`;
    const docClasse = p.classe !== 'Main' ? estado.r.docs['classe:' + p.classe.split('.')[0]] : null;
    const secClasse = t.querySelector('.rastro-classe');
    secClasse.hidden = !docClasse;
    t.querySelector('.rastro-classe-nome').textContent = p.classe.split('.')[0];
    t.querySelector('.rastro-doc-classe').textContent = docClasse || '';
    const doc = p.doc && estado.r.docs[p.doc];
    const docEl = t.querySelector('.rastro-doc');
    docEl.textContent = doc || 'Este método não tem comentário no código. Acompanhe as variáveis ao lado.';
    docEl.classList.toggle('sem-doc', !doc);

    // variáveis, com destaque para o que mudou desde o passo anterior no mesmo método
    const ant = anteriorNoMesmoMetodo(k);
    const antes = new Map((ant?.variaveis || []).map((v) => [v.nome, v.valor]));
    const tbody = t.querySelector('.rastro-vars tbody');
    tbody.replaceChildren(...(p.variaveis.length ? p.variaveis.map((v) => {
      const tr = el('tr');
      if (ant && antes.get(v.nome) !== v.valor) tr.className = antes.has(v.nome) ? 'mudou' : 'nova';
      const nome = el('th', null, v.nome);
      nome.title = v.tipo;
      tr.append(nome, el('td', 'tipo', v.tipo), el('td', 'valor', v.valor));
      return tr;
    }) : [(() => { const tr = el('tr'); tr.append(el('td', 'sem-vars', 'nenhuma variável neste ponto')); return tr; })()]));

    // pilha de chamadas
    const pilha = t.querySelector('.rastro-pilha');
    pilha.replaceChildren(...p.pilha.map((c, j) => el('li', j === p.pilha.length - 1 ? 'pilha-atual' : null, c)));

    // saída: o que já foi impresso, com o trecho novo em destaque
    const pre = t.querySelector('.rastro-console pre');
    const antesSaida = k > 0 ? estado.r.passos[k - 1].saida : 0;
    const novo = estado.r.saida.slice(Math.min(antesSaida, p.saida), p.saida);
    pre.replaceChildren(document.createTextNode(estado.r.saida.slice(0, p.saida - novo.length)));
    if (novo) pre.append(el('mark', null, novo));
    pre.parentElement.scrollTop = pre.parentElement.scrollHeight;

    t.querySelector('.rastro-cab').classList.toggle('acelerou', !!p.acelerou);
  }

  function renderizar(r) {
    const t = estado.tela;
    estado.r = r;
    estado.html = {};
    estado.arquivo = null;
    const abas = t.querySelector('.rastro-abas');
    abas.replaceChildren(...Object.keys(r.fontes).map((a) => {
      const b = el('button', null, a);
      b.type = 'button';
      b.dataset.arquivo = a;
      return b;
    }));
    const sobre = t.querySelector('.rastro-sobre-texto');
    sobre.replaceChildren();
    if (r.tituloExplicacao) sobre.append(el('h5', null, r.tituloExplicacao));
    if (r.explicacao) sobre.append(el('pre', null, r.explicacao));
    const avisos = [];
    if (r.truncado) avisos.push(`A gravação parou em ${r.passos.length} passos; o restante rodou sem gravar (a saída abaixo está completa).`);
    if (r.acelerados) avisos.push(`Laços longos: linhas repetidas mais de 30 vezes deixam de ser gravadas para o programa chegar ao fim (${r.acelerados} linhas aceleradas).`);
    if (r.tempoEsgotado) avisos.push('A execução passou do tempo limite e foi interrompida.');
    if (r.erro) avisos.push('Erro: ' + r.erro);
    avisos.forEach((a) => sobre.append(el('p', 'rastro-aviso', a)));
    if (!r.tituloExplicacao && !r.explicacao && !avisos.length) {
      t.querySelector('.rastro-sobre').remove();
    }
    if (!r.passos.length) {
      t.querySelector('.rastro-codigo').replaceChildren(el('p', 'rastro-carregando', 'Nenhuma linha foi gravada.'));
      t.querySelector('.rastro-console pre').textContent = r.saida;
      return;
    }
    const pular = t.querySelector('.rastro-pular input');
    const temOutros = r.passos.some((p) => p.arquivo !== 'Main.java');
    pular.checked = temOutros;
    pular.parentElement.hidden = !temOutros;
    filtrar(pular.checked);
    irPara(0);
  }

  async function abrir(botao) {
    const opcao = botao.dataset.opcao || botao.closest('form')?.querySelector('[name=opcao]')?.value || '';
    // o botão do painel de resultado usa as entradas digitadas no formulário do mesmo exercício
    const form = botao.closest('form') ||
      document.querySelector(`.exercicio input[name=opcao][value="${opcao}"]`)?.form;
    const dados = new URLSearchParams();
    dados.set('opcao', opcao);
    history.replaceState(null, '', '#rastro-' + opcao);
    const entradas = form?.querySelector('[name=entradas]');
    if (entradas) dados.set('entradas', entradas.value);
    const titulo = botao.dataset.titulo || botao.closest('.exercicio')?.querySelector('.exercicio-texto')?.textContent || '';
    if (estado) fechar();
    const tela = montarTela(titulo);
    estado = { tela, i: 0, visiveis: [], tocando: false, origem: botao };
    try {
      const resp = await fetch(botao.dataset.url, { method: 'POST', body: dados });
      if (!resp.ok) throw new Error('HTTP ' + resp.status);
      const r = await resp.json();
      if (!estado || estado.tela !== tela) return; // fechada enquanto carregava
      renderizar(r);
    } catch (erro) {
      if (estado && estado.tela === tela) {
        tela.querySelector('.rastro-codigo').replaceChildren(
          el('p', 'rastro-carregando', 'Não foi possível rastrear a execução (' + erro.message + ').'));
      }
    }
  }

  document.addEventListener('click', (ev) => {
    const b = ev.target.closest('[data-rastrear]');
    if (b) {
      ev.preventDefault();
      abrir(b);
    }
  });

  // Endereço com #rastro-N (ou #rastro-N@passo) abre direto o exercício N: dá para compartilhar o link.
  window.addEventListener('DOMContentLoaded', async () => {
    const m = /^#rastro-(\d+)(?:@(\d+))?$/.exec(location.hash);
    const botao = m && (document.querySelector(`.exercicio input[name=opcao][value="${m[1]}"]`)
      ?.form?.querySelector('[data-rastrear]') || document.querySelector(`[data-rastrear][data-opcao="${m[1]}"]`));
    if (!botao) return;
    await abrir(botao);
    if (estado?.r && m[2]) {
      pausar();
      irPara(Math.min(Number(m[2]), estado.visiveis.length - 1));
    }
  });

  document.addEventListener('keydown', (ev) => {
    if (!estado || ev.target.matches('input, textarea, select')) return;
    const mapa = { ArrowRight: 'avancar', ArrowLeft: 'voltar', Home: 'inicio', End: 'fim', ' ': 'tocar' };
    if (ev.key === 'Escape') {
      fechar();
    } else if (mapa[ev.key] && estado.r) {
      ev.preventDefault();
      acao(mapa[ev.key]);
    }
  });
})();
