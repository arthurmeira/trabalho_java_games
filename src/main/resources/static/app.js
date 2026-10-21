const state = { token: localStorage.getItem('playnest_token'), user: null, games: [], categories: [] };
const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];

function decodeToken(token) {
  try { return JSON.parse(decodeURIComponent(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')).split('').map(char => `%${(`00${char.charCodeAt(0).toString(16)}`).slice(-2)}`).join(''))); }
  catch { return null; }
}

async function request(path, options = {}) {
  const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(options.headers || {}) };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  const response = await fetch(path, { ...options, headers });
  const payload = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    const message = payload?.mensagem || Object.values(payload?.erros || {})[0] || 'Não foi possível concluir a operação.';
    throw new Error(message);
  }
  return payload;
}

function money(value) { return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value); }
function toast(message, error = false) { const element = $('#toast'); element.textContent = message; element.className = `toast show${error ? ' error' : ''}`; setTimeout(() => element.className = 'toast', 3500); }
function setVisible(selector, visible) { $$(selector).forEach(el => el.style.display = visible ? (el.classList.contains('section') ? 'block' : '') : 'none'); }

function syncSession() {
  state.user = state.token ? decodeToken(state.token) : null;
  const actions = $('#account-actions');
  const authenticated = Boolean(state.user);
  setVisible('[data-auth-only]', authenticated);
  setVisible('[data-admin-only]', state.user?.role === 'ADMIN');
  actions.innerHTML = authenticated
    ? `<div class="user-chip"><span class="avatar">${state.user.sub?.[0]?.toUpperCase() || 'U'}</span><span>${state.user.sub}</span></div><button class="button ghost small" id="logout">Sair</button>`
    : '<button class="button ghost" id="open-login">Entrar</button><button class="button primary" id="open-register">Criar conta</button>';
  $('#logout')?.addEventListener('click', () => { localStorage.removeItem('playnest_token'); state.token = null; syncSession(); $('#library-content').innerHTML = ''; toast('Sessão encerrada.'); });
  $('#open-login')?.addEventListener('click', () => openAuth('login'));
  $('#open-register')?.addEventListener('click', () => openAuth('register'));
}

function renderGames() {
  const query = $('#search-games').value.trim().toLowerCase();
  const games = state.games.filter(game => [game.titulo, ...(game.categorias || [])].join(' ').toLowerCase().includes(query));
  $('#game-grid').innerHTML = games.length ? games.map((game, index) => `
    <article class="game-card"><div class="game-art palette-${index % 3}">${game.titulo}</div><h3>${game.titulo}</h3>
      <p>${game.descricao}</p><div class="tag-list">${(game.categorias || []).map(category => `<span class="tag">${category}</span>`).join('') || '<span class="tag">Sem categoria</span>'}</div>
      <div class="game-bottom"><span class="price">${money(game.preco)}</span><div>${state.user ? `<button class="button ghost small" data-library="${game.id}">+ Biblioteca</button> <button class="button primary small" data-review="${game.id}">Avaliar</button>` : '<button class="button ghost small" data-login>Entrar para jogar</button>'}</div></div></article>`).join('')
    : '<div class="empty-state">Nenhum jogo encontrado para esta busca.</div>';
  $$('[data-library]').forEach(button => button.addEventListener('click', () => addToLibrary(Number(button.dataset.library))));
  $$('[data-review]').forEach(button => button.addEventListener('click', () => openReview(Number(button.dataset.review))));
  $$('[data-login]').forEach(button => button.addEventListener('click', () => openAuth('login')));
}

async function loadCatalog() {
  [state.games, state.categories] = await Promise.all([request('/api/jogos'), request('/api/categorias')]);
  renderGames(); renderCategoryOptions();
}

function renderCategoryOptions() {
  $('#category-options').innerHTML = state.categories.map(category => `<label class="check-option"><input type="checkbox" value="${category.id}">${category.nome}</label>`).join('') || '<span class="tag">Crie uma categoria primeiro</span>';
}

async function addToLibrary(gameId) {
  try { await request(`/api/bibliotecas/usuario/${state.user.usuarioId}/jogos`, { method: 'POST', body: JSON.stringify({ jogoId: gameId, status: 'NAO_INICIADO' }) }); toast('Jogo adicionado à sua biblioteca.'); loadLibrary(); }
  catch (error) { toast(error.message, true); }
}

async function loadLibrary() {
  if (!state.user) return;
  const container = $('#library-content'); container.innerHTML = '<div class="empty-state">Carregando biblioteca...</div>';
  try {
    const library = await request(`/api/bibliotecas/usuario/${state.user.usuarioId}`);
    container.innerHTML = library.jogos.length ? library.jogos.map(game => `<div class="library-item"><div class="library-icon">${game.tituloJogo.slice(0, 1)}</div><div><strong>${game.tituloJogo}</strong><span>${game.status.replace('_', ' ')}</span></div><div class="library-actions"><button class="button ghost small" data-library-review="${game.jogoId}">Avaliar</button></div></div>`).join('') : '<div class="empty-state">Sua biblioteca está vazia. Explore o catálogo para adicionar seu primeiro jogo.</div>';
    $$('[data-library-review]').forEach(button => button.addEventListener('click', () => openReview(Number(button.dataset.libraryReview))));
  } catch (error) { container.innerHTML = `<div class="empty-state">${error.message}</div>`; }
}

function openAuth(mode = 'login') {
  const content = $('#auth-content');
  content.innerHTML = `<div class="dialog-content"><div class="auth-tabs"><button class="tab ${mode === 'login' ? 'active' : ''}" data-mode="login">Entrar</button><button class="tab ${mode === 'register' ? 'active' : ''}" data-mode="register">Criar conta</button></div>${authForm(mode)}</div>`;
  $$('[data-mode]').forEach(button => button.addEventListener('click', () => openAuth(button.dataset.mode)));
  $('#auth-form').addEventListener('submit', submitAuth);
  $('#auth-dialog').showModal();
}

function authForm(mode) {
  const register = mode === 'register';
  return `<h2>${register ? 'Crie sua conta' : 'Que bom ter você aqui'}</h2><p>${register ? 'Comece a construir sua biblioteca pessoal.' : 'Entre para acessar sua biblioteca e avaliações.'}</p><form class="dialog-form" id="auth-form" data-mode="${mode}">${register ? '<label>Nome<input name="nome" required maxlength="120" placeholder="Seu nome"></label>' : ''}<label>E-mail<input name="email" type="email" required placeholder="voce@email.com"></label><label>Senha<input name="senha" type="password" required minlength="6" placeholder="Mínimo de 6 caracteres"></label><button class="button primary" type="submit">${register ? 'Criar conta' : 'Entrar'}</button></form>`;
}

async function submitAuth(event) {
  event.preventDefault(); const form = new FormData(event.currentTarget); const mode = event.currentTarget.dataset.mode;
  const payload = Object.fromEntries(form.entries());
  try {
    if (mode === 'register') { await request('/auth/registro', { method: 'POST', body: JSON.stringify(payload) }); toast('Conta criada. Agora entre para continuar.'); openAuth('login'); return; }
    const result = await request('/auth/login', { method: 'POST', body: JSON.stringify(payload) });
    state.token = result.token; localStorage.setItem('playnest_token', result.token); $('#auth-dialog').close(); syncSession(); renderGames(); loadLibrary(); toast('Login realizado com sucesso.');
  } catch (error) { toast(error.message, true); }
}

function openReview(gameId) {
  const game = state.games.find(item => item.id === gameId); if (!game) return;
  $('#review-content').innerHTML = `<div class="dialog-content"><h2>Registrar avaliação</h2><p>Conte o que você achou de <span class="review-title">${game.titulo}</span>.</p><form class="dialog-form" id="review-form"><label>Nota<select name="nota" required><option value="5">5 - Excelente</option><option value="4">4 - Muito bom</option><option value="3">3 - Bom</option><option value="2">2 - Regular</option><option value="1">1 - Não gostei</option></select></label><label>Comentário <small>(opcional)</small><textarea name="comentario" maxlength="1000" placeholder="Sua experiência com o jogo..."></textarea></label><button class="button primary" type="submit">Publicar avaliação</button></form></div>`;
  $('#review-form').addEventListener('submit', async event => { event.preventDefault(); const form = new FormData(event.currentTarget); try { await request('/api/avaliacoes', { method:'POST', body:JSON.stringify({ usuarioId:state.user.usuarioId, jogoId:gameId, nota:Number(form.get('nota')), comentario:form.get('comentario') || null }) }); $('#review-dialog').close(); toast('Avaliação publicada.'); } catch (error) { toast(error.message, true); } });
  $('#review-dialog').showModal();
}

async function submitCategory(event) { event.preventDefault(); const form = new FormData(event.currentTarget); try { await request('/api/categorias', { method:'POST', body:JSON.stringify(Object.fromEntries(form.entries())) }); event.currentTarget.reset(); await loadCatalog(); toast('Categoria criada.'); } catch (error) { toast(error.message, true); } }
async function submitGame(event) { event.preventDefault(); const form = new FormData(event.currentTarget); const payload = Object.fromEntries(form.entries()); payload.preco = Number(payload.preco); payload.ativo = true; payload.categoriaIds = $$('#category-options input:checked').map(input => Number(input.value)); if (!payload.dataLancamento) payload.dataLancamento = null; try { await request('/api/jogos', { method:'POST', body:JSON.stringify(payload) }); event.currentTarget.reset(); await loadCatalog(); toast('Jogo adicionado ao catálogo.'); } catch (error) { toast(error.message, true); } }

function bindEvents() {
  $('#hero-login').addEventListener('click', () => state.user ? document.querySelector('#biblioteca').scrollIntoView() : openAuth('login'));
  $('#search-games').addEventListener('input', renderGames);
  $('#refresh-library').addEventListener('click', loadLibrary);
  $('#category-form').addEventListener('submit', submitCategory);
  $('#game-form').addEventListener('submit', submitGame);
  $$('.dialog-close').forEach(button => button.addEventListener('click', event => event.currentTarget.closest('dialog').close()));
}

async function init() { syncSession(); bindEvents(); try { await loadCatalog(); if (state.user) await loadLibrary(); } catch (error) { toast('Não foi possível conectar à API. Inicie a aplicação para continuar.', true); } }
init();
