const $ = selector => document.querySelector(selector);
const state = { token: localStorage.getItem('playnest_token'), user: null, games: [], categories: [] };
const statuses = { NAO_INICIADO: 'Não iniciado', JOGANDO: 'Jogando', CONCLUIDO: 'Concluído' };
const html = value => String(value ?? '').replace(/[&<>"']/g, char => ({
  '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
})[char]);
const money = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
let toastTimer;

async function request(path, method = 'GET', body) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  const response = await fetch(path, { method, headers, body: JSON.stringify(body) });
  if (response.status === 204) return;
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new Error(data?.mensagem || Object.values(data?.erros || {})[0]
    || (response.status === 403 ? 'Acesso negado. Confira sua sessão e permissões.' : 'Não foi possível concluir a operação.'));
  return data;
}

function notify(message, error = false) {
  const feedback = $('dialog[open] .feedback');
  if (feedback) {
    feedback.textContent = message;
    return;
  }
  const toast = $('#toast');
  toast.textContent = message;
  toast.className = `toast show${error ? ' error' : ''}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { toast.className = 'toast'; }, 4000);
}

function dialog(name, title, content) {
  const element = $(`#${name}-dialog`);
  $(`#${name}-content`).innerHTML = `<div class="dialog-content">
    <h2 id="${name}-title">${html(title)}</h2>${content}<p class="feedback" role="status"></p>
  </div>`;
  if (!element.open) element.showModal();
  return element;
}

function action(container, key, callback, event = 'click') {
  container.querySelectorAll(`[data-${key}]`).forEach(control => {
    control.addEventListener(event, () => callback(Number(control.dataset[key]), control));
  });
}

function save(form, handler) {
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    try { await handler(new FormData(form)); }
    catch (error) { notify(error.message, true); }
    finally { button.disabled = false; }
  });
}

async function remove(path, prompt, refresh) {
  if (!confirm(prompt)) return;
  try {
    await request(path, 'DELETE');
    await refresh();
    notify('Registro removido.');
  } catch (error) { notify(error.message, true); }
}

function showPage() {
  const pages = {
    catalogo: { title: 'Catálogo de jogos', allowed: true },
    biblioteca: { title: 'Minha biblioteca', allowed: Boolean(state.user) },
    admin: { title: 'Administração', allowed: state.user?.role === 'ADMIN' }
  };
  const requested = location.hash.slice(1);
  const current = Object.hasOwn(pages, requested) && pages[requested].allowed ? requested : 'catalogo';
  if (requested && requested !== current) history.replaceState(null, '', '#catalogo');
  $('#page-title').textContent = pages[current].title;
  Object.keys(pages).forEach(page => {
    $(`#${page}`).hidden = page !== current;
    const link = $(`nav a[href="#${page}"]`);
    if (page === current) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  });
}

function syncSession() {
  try {
    const encoded = state.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const bytes = Uint8Array.from(atob(encoded), char => char.charCodeAt(0));
    const user = JSON.parse(new TextDecoder().decode(bytes));
    state.user = user.exp * 1000 > Date.now() ? user : null;
  } catch { state.user = null; }
  if (!state.user) {
    state.token = null;
    localStorage.removeItem('playnest_token');
  }
  const admin = state.user?.role === 'ADMIN';
  $('nav [data-auth-only]').hidden = !state.user;
  $('nav [data-admin-only]').hidden = !admin;
  showPage();
  const account = $('#account-actions');
  if (state.user) {
    account.innerHTML = `<span class="user-chip">${html(state.user.sub)}</span><button class="button ghost" id="logout">Sair</button>`;
    $('#logout').onclick = () => {
      state.token = null;
      syncSession();
      renderGames();
      $('#library-content').replaceChildren();
      $('#admin-records').replaceChildren();
      notify('Sessão encerrada.');
    };
  } else {
    account.innerHTML = '<button class="button ghost" id="open-login">Entrar</button><button class="button primary" id="open-register">Criar conta</button>';
    $('#open-login').onclick = () => openAuth();
    $('#open-register').onclick = () => openAuth(true);
  }
}

function openAuth(register = false, email = '') {
  const modal = dialog('auth', register ? 'Crie sua conta' : 'Entrar', `<form class="dialog-form">
    ${register ? '<label>Nome<input name="nome" required maxlength="120" autocomplete="name"></label>' : ''}
    <label>E-mail<input name="email" type="email" maxlength="150" value="${html(email)}" required autocomplete="username"></label>
    <label>Senha<input name="senha" type="password" required ${register ? 'minlength="6" maxlength="255" autocomplete="new-password"' : 'autocomplete="current-password"'}></label>
    <button type="submit" class="button primary">${register ? 'Criar conta' : 'Entrar'}</button>
    <button type="button" class="button ghost" id="switch-auth">${register ? 'Já tenho conta' : 'Criar uma conta'}</button>
  </form>`);
  $('#switch-auth').onclick = () => openAuth(!register, modal.querySelector('[name="email"]').value);
  save(modal.querySelector('form'), async data => {
    const result = await request(register ? '/auth/registro' : '/auth/login', 'POST', Object.fromEntries(data));
    if (register) {
      openAuth(false, data.get('email'));
      notify('Conta criada. Entre para continuar.');
      return;
    }
    state.token = result.token;
    localStorage.setItem('playnest_token', result.token);
    modal.close();
    syncSession();
    renderGames();
    await Promise.all([loadLibrary(), loadAdmin()]);
    notify('Login realizado.');
  });
}

function table(label, columns, rows, empty) {
  return `<table aria-label="${html(label)}">
    <thead><tr>${columns.map(column => `<th scope="col">${html(column)}</th>`).join('')}</tr></thead>
    <tbody>${rows.join('') || `<tr><td class="empty-state" colspan="${columns.length}">${html(empty)}</td></tr>`}</tbody>
  </table>`;
}

function renderGames() {
  const query = $('#search-games').value.trim().toLocaleLowerCase('pt-BR');
  const games = state.games.filter(game => [game.titulo, ...game.categorias].join(' ').toLocaleLowerCase('pt-BR').includes(query));
  const grid = $('#game-grid');
  grid.innerHTML = table('Catálogo de jogos', ['Jogo', 'Categorias', 'Preço', 'Ações'], games.map(game => `<tr>
    <td class="game-title"><strong>${html(game.titulo)}</strong>${game.ativo ? '' : ' <span class="tag">Inativo</span>'}<p>${html(game.descricao)}</p></td>
    <td><div class="tag-list">${game.categorias.map(name => `<span class="tag">${html(name)}</span>`).join('') || '—'}</div></td>
    <td class="nowrap">${money.format(game.preco)}</td>
    <td><div class="row-actions"><button class="button ghost small" data-review="${game.id}">Avaliações</button>
      ${state.user ? `<button class="button primary small" data-add="${game.id}">+ Biblioteca</button>` : ''}
    </div></td>
  </tr>`), 'Nenhum jogo encontrado.');
  action(grid, 'review', openReview);
  action(grid, 'add', async (id, button) => {
    button.disabled = true;
    try {
      await request(`/api/bibliotecas/usuario/${state.user.usuarioId}/jogos`, 'POST', { jogoId: id });
      await loadLibrary();
      notify('Jogo adicionado à biblioteca.');
    } catch (error) { notify(error.message, true); }
    finally { button.disabled = false; }
  });
}

async function loadCatalog() {
  [state.games, state.categories] = await Promise.all([request('/api/jogos'), request('/api/categorias')]);
  renderGames();
}

async function loadLibrary() {
  if (!state.user) return;
  const container = $('#library-content');
  const token = state.token;
  container.textContent = 'Carregando biblioteca…';
  try {
    const library = await request(`/api/bibliotecas/usuario/${state.user.usuarioId}`);
    if (token !== state.token) return;
    container.innerHTML = table('Minha biblioteca', ['Jogo', 'Status', 'Ações'], library.jogos.map(game => `<tr>
      <td><strong>${html(game.tituloJogo)}</strong></td>
      <td>
        <select data-status="${game.id}" aria-label="Status de ${html(game.tituloJogo)}">
          ${Object.entries(statuses).map(([value, label]) => `<option value="${value}" ${value === game.status ? 'selected' : ''}>${label}</option>`).join('')}
        </select>
      </td>
      <td><div class="row-actions">
        <button class="button ghost small" data-review="${game.jogoId}">Avaliações</button>
        <button class="button danger small" data-remove="${game.id}">Remover</button>
      </div></td>
    </tr>`), 'Sua biblioteca está vazia. Adicione jogos pelo catálogo.');
    action(container, 'review', openReview);
    action(container, 'remove', id => remove(`/api/bibliotecas/jogos/${id}`, 'Remover o jogo da sua biblioteca?', loadLibrary));
    action(container, 'status', async (id, select) => {
      select.disabled = true;
      try {
        await request(`/api/bibliotecas/jogos/${id}/status?status=${encodeURIComponent(select.value)}`, 'PATCH');
        notify('Status atualizado.');
      } catch (error) {
        notify(error.message, true);
        await loadLibrary();
      } finally { select.disabled = false; }
    }, 'change');
  } catch (error) {
    if (token === state.token) container.textContent = error.message;
  }
}

async function openReview(gameId) {
  const game = state.games.find(item => item.id === gameId);
  if (!game) return;
  const modal = dialog('review', game.titulo, '<p>Avaliações da comunidade</p><div id="review-list">Carregando…</div><div id="review-editor"></div>');
  const list = $('#review-list');
  try {
    const reviews = await request(`/api/avaliacoes/jogo/${gameId}`);
    if (!list.isConnected || !modal.open) return;
    list.innerHTML = reviews.map(review => `<article class="record">
      <strong>${html(review.nomeUsuario)} · ${review.nota}/5</strong><p>${html(review.comentario)}</p>
    </article>`).join('') || '<p>Nenhuma avaliação publicada.</p>';
    if (!state.user) {
      $('#review-editor').innerHTML = '<button class="button primary">Entrar para avaliar</button>';
      $('#review-editor button').onclick = () => { modal.close(); openAuth(); };
      return;
    }
    const own = reviews.find(review => review.usuarioId === state.user.usuarioId);
    const path = own ? `/api/avaliacoes/${own.id}` : '/api/avaliacoes';
    $('#review-editor').innerHTML = `<form class="dialog-form">
      <label>Nota<select name="nota">${[5, 4, 3, 2, 1].map(n => `<option ${own?.nota === n ? 'selected' : ''}>${n}</option>`).join('')}</select></label>
      <label>Comentário<textarea name="comentario" maxlength="1000">${html(own?.comentario)}</textarea></label>
      <div class="row-actions"><button class="button primary" type="submit">${own ? 'Salvar avaliação' : 'Publicar avaliação'}</button>
      ${own ? '<button class="button ghost" type="button" id="remove-review">Excluir avaliação</button>' : ''}</div>
    </form>`;
    save(modal.querySelector('form'), async data => {
      await request(path, own ? 'PUT' : 'POST', {
        usuarioId: state.user.usuarioId, jogoId: gameId, nota: Number(data.get('nota')), comentario: data.get('comentario') || null
      });
      await openReview(gameId);
      notify('Avaliação salva.');
    });
    const removeButton = $('#remove-review');
    if (removeButton) removeButton.onclick = () => remove(path, 'Excluir sua avaliação?', () => openReview(gameId));
  } catch (error) { list.textContent = error.message; }
}

function categoryOptions(selected = []) {
  return state.categories.map(category => `<label class="check-option">
    <input type="checkbox" name="categoriaIds" value="${category.id}" ${selected.includes(category.nome) ? 'checked' : ''}>${html(category.nome)}
  </label>`).join('') || '<span class="tag">Sem categorias cadastradas</span>';
}

const adminTypes = {
  jogos: { label: 'Jogo', title: 'Jogos', name: 'titulo' },
  categorias: { label: 'Categoria', title: 'Categorias', name: 'nome' },
  usuarios: { label: 'Usuário', title: 'Usuários', name: 'nome' }
};

async function loadAdmin() {
  if (state.user?.role !== 'ADMIN') return;
  const token = state.token;
  const container = $('#admin-records');
  let users = [];
  let usersError = '';
  try { users = await request('/api/usuarios'); }
  catch (error) { usersError = error.message; }
  if (token !== state.token) return;
  const records = { jogos: state.games, categorias: state.categories, usuarios: users };
  container.innerHTML = Object.entries(adminTypes).map(([key, type]) => `<section class="form-card" id="manage-${key}">
    <div class="section-heading"><h3>${type.title}</h3><button class="button success small" data-edit="0">Adicionar</button></div>
    <div class="table-scroll">${table(type.title, ['ID', key === 'jogos' ? 'Título' : 'Nome', 'Ações'], records[key].map(record => `<tr class="record">
      <td class="record-id">${record.id}</td>
      <td><strong>${html(record[type.name])}</strong>${record.email ? `<p>${html(record.email)} · ${html(record.role)}</p>` : ''}</td>
      <td><div class="row-actions">
        <button class="button ghost small" data-edit="${record.id}">Editar</button>
        <button class="button danger small" data-delete="${record.id}">Excluir</button>
      </div></td>
    </tr>`), key === 'usuarios' && usersError ? usersError : 'Nenhum registro cadastrado.')}</div>
  </section>`).join('');
  Object.keys(adminTypes).forEach(key => {
    const section = $(`#manage-${key}`);
    action(section, 'edit', id => editRecord(key, records[key].find(item => item.id === id)));
    action(section, 'delete', id => remove(`/api/${key}/${id}`, 'Excluir este registro?', refreshRecords));
  });
}

async function refreshRecords() {
  await loadCatalog();
  await Promise.all([loadAdmin(), loadLibrary()]);
}

function editRecord(key, record) {
  const item = record || {};
  const fields = {
    jogos: () => `<label>Título<input name="titulo" required maxlength="150" value="${html(item.titulo)}"></label>
      <label>Descrição<textarea name="descricao" required>${html(item.descricao)}</textarea></label>
      <div class="form-row"><label>Preço<input name="preco" type="number" min="0" step="0.01" required value="${html(item.preco)}"></label>
      <label>Lançamento<input name="dataLancamento" type="date" value="${html(item.dataLancamento)}"></label></div>
      <label class="check-option"><input type="checkbox" name="ativo" ${item.ativo === false ? '' : 'checked'}>Ativo</label>
      <fieldset><legend>Categorias</legend><div class="category-options">${categoryOptions(item.categorias)}</div></fieldset>`,
    categorias: () => `<label>Nome<input name="nome" required maxlength="80" value="${html(item.nome)}"></label>
      <label>Descrição<textarea name="descricao" maxlength="255">${html(item.descricao)}</textarea></label>`,
    usuarios: () => `<label>Nome<input name="nome" required maxlength="120" value="${html(item.nome)}"></label>
      <label>E-mail<input name="email" type="email" required maxlength="150" value="${html(item.email)}"></label>
      <label>${record ? 'Nova senha' : 'Senha'}<input name="senha" type="password" autocomplete="new-password" required minlength="6" maxlength="255"></label>
      <label>Perfil<select name="role"><option value="USUARIO">Usuário</option><option value="ADMIN" ${item.role === 'ADMIN' ? 'selected' : ''}>Administrador</option></select></label>`
  };
  const modal = dialog('admin', `${record ? 'Editar' : 'Adicionar'} · ${adminTypes[key].label}`,
    `<form class="dialog-form">${fields[key]()}<button type="submit" class="button primary">Salvar</button></form>`);
  save(modal.querySelector('form'), async data => {
    const body = Object.fromEntries(data);
    if (key === 'jogos') {
      body.preco = Number(body.preco);
      body.dataLancamento ||= null;
      body.ativo = data.has('ativo');
      body.categoriaIds = data.getAll('categoriaIds').map(Number);
    }
    await request(`/api/${key}${record ? `/${record.id}` : ''}`, record ? 'PUT' : 'POST', body);
    modal.close();
    await refreshRecords();
    notify('Registro salvo.');
  });
}

$('#search-games').addEventListener('input', renderGames);
$('#refresh-library').onclick = loadLibrary;
document.querySelectorAll('.dialog-close').forEach(button => { button.onclick = () => button.closest('dialog').close(); });
window.addEventListener('hashchange', () => {
  showPage();
  window.scrollTo(0, 0);
});
syncSession();
refreshRecords().catch(error => { $('#game-grid').textContent = error.message; });
