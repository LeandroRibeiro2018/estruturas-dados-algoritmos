// Interatividade sem framework: formulários e links com data-alvo="#id" pedem ao servidor só o
// fragmento Thymeleaf (cabeçalho X-Fragmento) e trocam aquele trecho da página. Sem JavaScript,
// os mesmos formulários continuam funcionando com recarga completa.
(() => {
  async function trocar(seletor, url, opcoes) {
    const alvo = document.querySelector(seletor);
    if (!alvo) {
      location.href = url;
      return null;
    }
    alvo.classList.add('carregando');
    alvo.setAttribute('aria-busy', 'true');
    try {
      const resp = await fetch(url, { ...opcoes, headers: { 'X-Fragmento': '1' } });
      if (!resp.ok) {
        throw new Error('HTTP ' + resp.status);
      }
      const modelo = document.createElement('template');
      modelo.innerHTML = (await resp.text()).trim();
      const novo = modelo.content.querySelector(seletor) || modelo.content.firstElementChild;
      alvo.replaceWith(novo);
      return novo;
    } catch (erro) {
      alvo.classList.remove('carregando');
      alvo.removeAttribute('aria-busy');
      const aviso = document.createElement('p');
      aviso.className = 'alerta erro';
      aviso.textContent = 'Não foi possível atualizar (' + erro.message + '). Tente de novo.';
      alvo.prepend(aviso);
      return null;
    }
  }

  document.addEventListener('submit', async (ev) => {
    const form = ev.target;
    const seletor = form.dataset.alvo;
    if (!seletor) {
      return;
    }
    ev.preventDefault();
    const params = new URLSearchParams(new FormData(form, ev.submitter));
    if (form.method.toLowerCase() === 'get') {
      const url = form.action.split('?')[0] + '?' + params;
      if (await trocar(seletor, url, {})) {
        history.replaceState(null, '', url);
      }
      return;
    }
    const novo = await trocar(seletor, form.action, { method: 'POST', body: params });
    document.querySelectorAll('.exercicio').forEach((li) => li.classList.toggle('selecionado', li.contains(form)));
    if (novo && window.matchMedia('(max-width: 1100px)').matches) {
      novo.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  });

  document.addEventListener('click', async (ev) => {
    const link = ev.target.closest('a[data-alvo]');
    if (!link || ev.ctrlKey || ev.metaKey || ev.shiftKey || ev.button !== 0) {
      return;
    }
    ev.preventDefault();
    const url = link.getAttribute('href');
    if (await trocar(link.dataset.alvo, url, {})) {
      history.replaceState(null, '', url);
    }
  });

  // <select data-enviar> envia o formulário ao mudar.
  document.addEventListener('change', (ev) => {
    if (ev.target.matches('select[data-enviar]')) {
      ev.target.form.requestSubmit();
    }
  });
})();
