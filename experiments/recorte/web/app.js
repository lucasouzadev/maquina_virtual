'use strict';

const paths = {
  mark: '<path d="M5 14V5h9M10 19h9v-9M8 16l8-8"/>',
  search: '<circle cx="10.8" cy="10.8" r="5.6"/><path d="m15 15 4.4 4.4"/>',
  gallery: '<rect x="4" y="4" width="16" height="16" rx="3"/><circle cx="9" cy="9" r="1.4"/><path d="m5 17 5-4 3 2 3-5 4 5"/>',
  people: '<circle cx="9" cy="8" r="3"/><path d="M3 19v-1a5 5 0 0 1 5-5h2a5 5 0 0 1 5 5v1m1-14a3 3 0 0 1 0 6m1 3a4 4 0 0 1 4 4v1"/>',
  bookmark: '<path d="M6 5a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v16l-6-4-6 4z"/>',
  user: '<circle cx="12" cy="7.5" r="3.3"/><path d="M5 21v-1.5a6 6 0 0 1 6-6h2a6 6 0 0 1 6 6V21"/>',
  comment: '<path d="M20.5 11.5a8.5 8.5 0 0 1-8.5 8.5 9 9 0 0 1-3.8-.8L3 21l1.7-4.7A8.5 8.5 0 1 1 20.5 11.5z"/>',
  heart: '<path d="M20.2 6.1c-2.3-2.2-5.9-1.4-8.2 1-2.3-2.4-5.9-3.2-8.2-1-2.6 2.6-1.5 6 1 8.4 2.7 2.7 7.2 5.5 7.2 5.5s4.5-2.8 7.2-5.5c2.5-2.4 3.6-5.8 1-8.4z"/>',
  play: '<path fill="currentColor" d="M8 5v14l11-7z"/>',
  pause: '<path stroke-width="3" d="M9 6v12m6-12v12"/>',
  prev: '<path d="m15 5-7 7 7 7"/>',
  next: '<path d="m9 5 7 7-7 7"/>',
  close: '<path d="m6 6 12 12M18 6 6 18"/>',
  more: '<circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/>',
  check: '<path d="m5 12 4 4 10-10"/>',
  arrow: '<path d="M5 12h14m-7-7 7 7-7 7"/>',
  settings: '<circle cx="12" cy="12" r="3"/><path d="m10 3-1 2-2 1-2-1-2 3 1.5 2v4L3 16l2 3 2-1 2 1 1 2h4l1-2 2-1 2 1 2-3-1.5-2v-4L21 8l-2-3-2 1-2-1-1-2z"/>',
  bell: '<path d="M5 16h14l-2-3V9a5 5 0 0 0-10 0v4zM10 19a2 2 0 0 0 4 0"/>'
};

const artElements = {
  orbit: '<div class="disc"></div>',
  map: '<div class="route"></div>',
  paper: '<div class="paper-card">Rascunho</div><div class="paper-card">Coleção</div>',
  pulse: '<div class="halo"></div>',
  spectrum: '<div class="bars"><i style="--bar:46%"></i><i style="--bar:88%"></i><i style="--bar:67%"></i><i style="--bar:94%"></i><i style="--bar:50%"></i></div>',
  light: '<div class="beam"></div>'
};
const categories = ['Tudo', ...new Set(clips.map(clip => clip.tag))];
const tabs = [
  ['explore', 'gallery', 'Explorar'],
  ['community', 'people', 'Pessoas'],
  ['saved', 'bookmark', 'Salvos'],
  ['profile', 'user', 'Você']
];
const searchTypes = ['Tudo', 'Apps', 'Pessoas', 'Temas'];
const intro = [
  ['Explore os clipes', 'Passe pelos estudos em movimento ou veja o catálogo em grade.', 'orbit'],
  ['Encontre quem fez', 'Abra os perfis para descobrir mais experimentos e acompanhar criadores.', 'map'],
  ['Faça sua coleção', 'Salve os clipes e deixe comentários nos estudos que quer revisitar.', 'paper']
];
const defaults = {
  saved: [], liked: [], follows: [], comments: {}, recent: [], favorites: [], theme: 'dark',
  profile: { name: 'Visitante', handle: 'visitante', bio: '' }
};
const storageKey = 'recorte.local.v1';
let data = readData();
const state = {
  tab: 'explore', layout: 'clip', category: 'Tudo', clip: clips[0].id, playing: false, seconds: 0,
  community: 'people', query: '', searchType: 'Tudo', sheets: [], introStep: 0
};
const app = document.querySelector('#app');
const sheet = document.querySelector('#sheet');
const notice = document.querySelector('#notice');
let noticeTimer;
let priorFocus;
let dragStart;
let lastTime = performance.now();

function readData() {
  try {
    return { ...defaults, ...JSON.parse(localStorage.getItem(storageKey)) };
  } catch {
    return { ...defaults };
  }
}

function writeData() {
  try {
    localStorage.setItem(storageKey, JSON.stringify(data));
  } catch {
    // The prototype remains usable during this session when storage is disabled.
  }
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, key => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[key]);
}

function normalize(value) {
  return value.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase().trim();
}

function icon(name) {
  return `<svg viewBox="0 0 24 24" aria-hidden="true">${paths[name]}</svg>`;
}

function buttonGlyph(symbol, title, action, options = {}) {
  const { value, pressed, disabled, text = '' } = options;
  return `<button type="button" class="icon-button" aria-label="${title}" title="${title}"
    data-action="${action}"${action === 'save' ? ' id="recorte-save" data-testid="recorte-save"' : ''}${value ? ` data-value="${value}"` : ''}
    ${pressed === undefined ? '' : `aria-pressed="${pressed}"`} ${disabled ? 'disabled' : ''}>
    ${icon(symbol)}${text ? `<span>${text}</span>` : ''}</button>`;
}

function selectButtons(items, action, selected, className = 'segment') {
  return `<div class="${className}"${className === 'chips' ? ' role="group" aria-label="Filtros"' : ''}>${items.map(([key, label]) =>
    `<button class="${className === 'chips' ? 'chip' : ''}" type="button" data-action="${action}" data-value="${key}" ${action === 'layout' ? `id="recorte-${key}" data-testid="recorte-${key}"` : ''} aria-pressed="${key === selected}">${label}</button>`
  ).join('')}</div>`;
}

function notify(message) {
  clearTimeout(noticeTimer);
  notice.textContent = message;
  notice.classList.add('visible');
  noticeTimer = setTimeout(() => notice.classList.remove('visible'), 2100);
}

function person(id) {
  return creators.find(entry => entry.id === id);
}

function activeClips() {
  return state.category === 'Tudo' ? clips : clips.filter(clip => clip.tag === state.category);
}

function currentClip() {
  return clips.find(clip => clip.id === state.clip) ?? clips[0];
}

function timecode(seconds) {
  return `0:${String(Math.floor(seconds)).padStart(2, '0')}`;
}

function setClip(id, layout = state.layout) {
  if (!clips.some(clip => clip.id === id)) return;
  if (!activeClips().some(clip => clip.id === id)) state.category = 'Tudo';
  state.clip = id;
  state.seconds = 0;
  state.playing = false;
  state.layout = layout;
  state.tab = 'explore';
}

function changeClip(direction) {
  const items = activeClips();
  const index = items.findIndex(clip => clip.id === state.clip);
  if (!items[index + direction]) return;
  setClip(items[index + direction].id);
  render();
  document.querySelector('#stage')?.focus({ preventScroll: true });
}

function artwork(clip) {
  return `<div class="art ${clip.art}" aria-hidden="true"><span class="art-index">${clip.tag.toUpperCase()}</span>
    <div class="plate">${artElements[clip.art]}</div>
    <div class="art-caption">${clip.app}<span>${clip.title}</span></div></div>`;
}

function thumbGrid(items, prefix = 'recorte-card') {
  return `<div class="thumb-grid">${items.map(clip => `<button class="thumb" type="button" data-action="open-clip" data-value="${clip.id}" id="${prefix}-${clip.id}" data-testid="${prefix}-${clip.id}" aria-label="Abrir ${clip.title}">
    ${artwork(clip)}<strong>${clip.title}</strong><small>${clip.app} · ${clip.tag}</small></button>`).join('')}</div>`;
}

function player() {
  const clip = currentClip();
  const items = activeClips();
  const index = items.findIndex(entry => entry.id === clip.id);
  const saved = data.saved.includes(clip.id);
  const count = (openingComments[clip.id]?.length ?? 0) + (data.comments[clip.id]?.length ?? 0);
  return `<figure class="feature">
    <div class="stage" id="stage" tabindex="0" aria-label="Prévia de ${clip.title}">
      ${artwork(clip)}<span class="stage-position">${index + 1} / ${items.length}</span>
    </div>
    <div class="seek"><span id="elapsed">${timecode(state.seconds)}</span>
      <input id="seek" type="range" aria-label="Posição do clipe" min="0" max="${clip.duration}" step=".1" value="${state.seconds}">
      <span>${timecode(clip.duration)}</span>
    </div>
    <figcaption class="feature-info">
      <div><h2>${clip.title}</h2><p>${clip.app} · ${clip.tag}</p></div>
      <div class="player-actions" role="group" aria-label="Ações do clipe">
        ${buttonGlyph(state.playing ? 'pause' : 'play', state.playing ? 'Pausar clipe' : 'Reproduzir clipe', 'play')}
        ${buttonGlyph('comment', 'Abrir conversa', 'comments')}
        ${buttonGlyph('bookmark', saved ? 'Remover dos salvos' : 'Salvar clipe', 'save', { pressed: saved })}
      </div>
    </figcaption>
    <div class="player-bottom">
      <div class="inline-actions">
        <button class="text-button subtle" type="button" data-action="comments" aria-label="Ver comentários">
          ${count === 1 ? '1 comentário' : `${count} comentários`}</button>
        ${buttonGlyph('more', 'Detalhes do clipe', 'details')}
      </div>
      <div class="pair">
        ${buttonGlyph('prev', 'Clipe anterior', 'previous', { disabled: index < 1 })}
        ${buttonGlyph('next', 'Próximo clipe', 'next', { disabled: index === items.length - 1 })}
      </div>
    </div>
  </figure>`;
}

function explorePage() {
  return `<div class="section-title"><h1>Explorar</h1>
    ${selectButtons([['clip', 'Clipe'], ['grid', 'Grade']], 'layout', state.layout)}</div>
    ${selectButtons(categories.map(tag => [tag, tag]), 'category', state.category, 'chips')}
    ${state.layout === 'clip' ? player() : thumbGrid(activeClips())}`;
}

function avatar(entry, large = false) {
  return `<span class="avatar${large ? ' large' : ''}" aria-hidden="true" style="--tone:${entry.color ?? '#c9b7f2'}">${escapeHtml(entry.initials ?? entry.name.split(/\s+/).slice(0, 2).map(word => word[0]).join('').toUpperCase())}</span>`;
}

function badge(clip) {
  return `<span class="badge" aria-hidden="true" style="--tone:${clip.color}">${clip.app[0]}</span>`;
}

function followButton(id) {
  const following = data.follows.includes(id);
  return `<button class="action" type="button" data-action="follow" data-value="${id}" aria-pressed="${following}">${following ? 'Seguindo' : 'Seguir'}</button>`;
}

function personRows(items) {
  return `<ul class="list">${items.map(entry => `<li class="row">
    <button class="row row-button" type="button" data-action="person" data-value="${entry.id}">${avatar(entry)}<span class="flex"><strong>${entry.name}</strong><small>@${entry.handle}</small></span></button>
    ${state.community === 'ranking' && state.tab === 'community' && !sheet.open ? `<span class="subtle">${entry.points} pts</span>` : followButton(entry.id)}</li>`).join('')}</ul>`;
}

function communityPage() {
  const ranking = state.community === 'ranking';
  const items = ranking ? [...creators].sort((a, b) => b.points - a.points) : creators;
  return `<div class="section-title"><h1>Comunidade</h1>
    ${selectButtons([['people', 'Pessoas'], ['ranking', 'Ranking']], 'community', state.community)}</div>${personRows(items)}`;
}

function savedPage() {
  const items = data.saved.map(id => clips.find(clip => clip.id === id)).filter(Boolean);
  return `<div class="section-title"><h1>Salvos</h1></div>`
    + (items.length ? thumbGrid(items) : '<p class="empty">Os clipes que você salvar aparecem aqui.</p>');
}

function profilePage() {
  const picks = clips.filter(clip => data.favorites.includes(clip.id));
  return `<div class="section-title"><h1>Seu perfil</h1>${buttonGlyph('settings', 'Ajustes', 'settings')}</div>
    <div class="profile-head">${avatar(data.profile, true)}<div><h2>${escapeHtml(data.profile.name)}</h2>
      <p class="subtle">@${escapeHtml(data.profile.handle)}</p></div><button class="action" type="button" data-action="edit">Editar perfil</button></div>
    ${data.profile.bio ? `<p class="group subtle">${escapeHtml(data.profile.bio)}</p>` : ''}
    <div class="stats"><button class="action" type="button" data-action="following">${data.follows.length} seguindo</button>
      <button class="action" type="button" data-action="nav" data-value="saved">${data.saved.length} salvos</button></div>
    <div class="section-title"><h2>Apps favoritos</h2></div>
    ${picks.length ? thumbGrid(picks) : '<p class="subtle">Escolha seus apps favoritos ao editar o perfil.</p>'}`;
}

const pages = { explore: explorePage, community: communityPage, saved: savedPage, profile: profilePage };
function render(resetScroll = false) {
  const active = document.activeElement;
  const oldScroll = resetScroll ? 0 : (document.querySelector('main')?.scrollTop ?? 0);
  document.documentElement.className = data.theme === 'dark' ? '' : data.theme;
  app.innerHTML = `<header class="topbar"><div class="shell topbar-inner">
    <div class="wordmark"><span class="brand-mark">${icon('mark')}</span>Recorte</div>
    <div class="top-actions">${buttonGlyph('bell', 'Notificações', 'notifications')}${buttonGlyph('search', 'Buscar', 'search')}</div>
  </div></header>
  <main id="main"><div class="shell content">${pages[state.tab]()}</div></main>
  <footer class="bottom"><nav class="shell tabbar" aria-label="Navegação principal">
    ${tabs.map(([id, symbol, label]) => `<button class="tab" type="button" data-action="nav" data-value="${id}" id="recorte-nav-${id}" data-testid="recorte-nav-${id}" ${id === state.tab ? 'aria-current="page"' : ''}>${icon(symbol)}<span>${label}</span></button>`).join('')}
  </nav></footer>`;
  document.querySelector('main').scrollTop = oldScroll;
  if (active && active.dataset.action && !sheet.open) {
    const replacement = [...app.querySelectorAll('[data-action]')].find(element =>
      element.dataset.action === active.dataset.action && element.dataset.value === active.dataset.value);
    replacement?.focus({ preventScroll: true });
  }
  updatePlayback();
}

function updatePlayback() {
  const stage = document.querySelector('#stage');
  if (!stage) return;
  const duration = currentClip().duration;
  stage.style.setProperty('--progress', Math.min(100, state.seconds / duration * 100));
  document.querySelector('#elapsed').textContent = timecode(state.seconds);
  const seek = document.querySelector('#seek');
  if (document.activeElement !== seek) seek.value = state.seconds;
}

function tick(now) {
  const delta = Math.min((now - lastTime) / 1000, .2);
  lastTime = now;
  if (state.playing && !document.hidden && !sheet.open) {
    state.seconds += delta;
    if (state.seconds >= currentClip().duration) {
      state.seconds = currentClip().duration;
      state.playing = false;
      render();
    } else {
      updatePlayback();
    }
  }
  requestAnimationFrame(tick);
}

function searchResults() {
  const q = normalize(state.query);
  const matches = (...fields) => fields.some(value => normalize(value).includes(q));
  const apps = ['Tudo', 'Apps'].includes(state.searchType) ? clips.filter(clip => matches(clip.app, clip.title, clip.tag)) : [];
  const people = ['Tudo', 'Pessoas'].includes(state.searchType) ? creators.filter(entry => matches(entry.name, entry.handle)) : [];
  const topics = ['Tudo', 'Temas'].includes(state.searchType) ? categories.slice(1).filter(tag => matches(tag)) : [];
  const recent = !q && state.searchType === 'Tudo' ? data.recent : [];
  if (!apps.length && !people.length && !topics.length && !recent.length) return '<p class="empty">Nenhum resultado para essa busca.</p>';
  return `${recent.length ? `<p class="subtle">Buscas recentes</p>${selectButtons(recent.map((term, index) => [String(index), escapeHtml(term)]), 'recent', '', 'chips')}` : ''}
    <ul class="list">${apps.map(clip => `<li><button class="row row-button" type="button" data-action="app" data-value="${clip.id}">
      ${badge(clip)}<span class="flex"><strong>${clip.app}</strong><small>${clip.title} · ${clip.tag}</small></span>${icon('next')}</button></li>`).join('')}
    ${people.map(entry => `<li><button class="row row-button" type="button" data-action="person" data-value="${entry.id}">
      ${avatar(entry)}<span class="flex"><strong>${entry.name}</strong><small>@${entry.handle}</small></span>${icon('next')}</button></li>`).join('')}
    ${topics.map(tag => `<li><button class="row row-button" type="button" data-action="topic" data-value="${tag}">
      <span class="badge" aria-hidden="true">#</span><span class="flex"><strong>${tag}</strong><small>Tema</small></span>${icon('arrow')}</button></li>`).join('')}</ul>`;
}

function rememberSearch() {
  const term = state.query.trim();
  if (!term) return;
  data.recent = [term, ...data.recent.filter(entry => normalize(entry) !== normalize(term))].slice(0, 4);
  writeData();
}

function commentsPanel() {
  const clip = currentClip();
  const liked = data.liked.includes(clip.id);
  const comments = [...(openingComments[clip.id] ?? []), ...(data.comments[clip.id] ?? [])];
  return `<div class="message-topic">${artwork(clip)}<div class="flex"><strong>${clip.title}</strong><p class="subtle">${clip.app}</p></div>
    ${buttonGlyph('heart', liked ? 'Retirar curtida' : 'Curtir clipe', 'like', { pressed: liked, text: String(clip.likes + Number(liked)) })}</div>
    <div class="comments">${comments.length ? `<ul class="list">${comments.map(entry => `<li class="row comment">${avatar(entry)}<div class="flex"><strong>${escapeHtml(entry.name)}</strong><p>${escapeHtml(entry.text)}</p></div></li>`).join('')}</ul>` : '<p class="empty">Ainda não há comentários.</p>'}</div>
    <form class="composer" data-form="comment"><input class="field" name="text" aria-label="Seu comentário" placeholder="Escreva um comentário" maxlength="280" required>
      <button class="primary" type="submit">Enviar</button></form>`;
}

function detailPanel(clip, appPanel) {
  const author = person(clip.creator);
  return `<div class="group"><div class="message-topic">${artwork(clip)}<div class="flex"><strong>${clip.app}</strong><p class="subtle">${clip.title}</p></div></div>
    <p class="subtle">${clip.note}</p><button class="row row-button" type="button" data-action="person" data-value="${author.id}">
      ${avatar(author)}<span class="flex"><strong>${author.name}</strong><small>@${author.handle}</small></span>${icon('next')}</button>
    ${appPanel ? `<button class="primary" type="button" data-action="open-clip" data-value="${clip.id}">Abrir clipe</button>` :
      `<div class="inline-actions"><button class="action" type="button" data-action="share" data-value="${clip.id}">Compartilhar</button>
      <button class="action" type="button" data-action="app" data-value="${clip.id}">Ver app</button></div>`}</div>`;
}

function editPanel() {
  const profile = data.profile;
  const favorites = clips.map(clip => `<option value="${clip.id}" ${data.favorites.includes(clip.id) ? 'selected' : ''}>${clip.app}</option>`).join('');
  return `<form class="group" data-form="profile">
    <label><span>Nome</span><input name="name" class="field" value="${escapeHtml(profile.name)}" maxlength="35" required></label>
    <label><span>Usuário</span><input name="handle" class="field" value="${escapeHtml(profile.handle)}" maxlength="24" pattern="[A-Za-z0-9_.]+" required></label>
    <label><span>Bio</span><textarea name="bio" class="field" maxlength="160">${escapeHtml(profile.bio)}</textarea></label>
    <label><span>Apps favoritos</span><select name="favorites" class="field" multiple size="4">${favorites}</select></label>
    <button class="primary" type="submit">Salvar perfil</button></form>`;
}

function contents(current) {
  if (current.type === 'search') {
    return ['Buscar', `<form class="search-box" data-form="search">${icon('search')}
      <input type="search" id="search-input" name="query" aria-label="Buscar apps, pessoas e temas" placeholder="Apps, pessoas e temas" autocomplete="off" value="${escapeHtml(state.query)}">
      ${buttonGlyph('close', 'Limpar busca', 'clear-search')}</form>
      ${selectButtons(searchTypes.map(type => [type, type]), 'search-type', state.searchType, 'chips')}
      <div id="search-results">${searchResults()}</div>`];
  }
  if (current.type === 'comments') return ['Conversa', commentsPanel()];
  if (current.type === 'details' || current.type === 'app') {
    const clip = clips.find(clip => clip.id === current.id) ?? currentClip();
    return [current.type === 'details' ? 'Sobre o clipe' : clip.app, detailPanel(clip, current.type === 'app')];
  }
  if (current.type === 'person') {
    const entry = person(current.id);
    return ['Perfil', `<div class="profile-head">${avatar(entry, true)}<div><h3>${entry.name}</h3><p class="subtle">@${entry.handle}</p></div>${followButton(entry.id)}</div>
      <p class="group subtle">${entry.bio}</p>${thumbGrid(clips.filter(clip => clip.creator === entry.id), 'recorte-perfil')}`];
  }
  if (current.type === 'following') return ['Seguindo', data.follows.length ? personRows(creators.filter(entry => data.follows.includes(entry.id))) : '<p class="empty">Você ainda não segue criadores.</p>'];
  if (current.type === 'edit') return ['Editar perfil', editPanel()];
  if (current.type === 'notifications') return ['Notificações', '<p class="empty">Nenhuma notificação por aqui.</p>'];
  if (current.type === 'settings') {
    return ['Ajustes', `<div class="group"><div><p class="subtle">Aparência</p>
      ${selectButtons([['dark', 'Escuro'], ['light', 'Claro'], ['system', 'Sistema']], 'theme', data.theme)}</div>
      <button class="text-button settings-row" type="button" data-action="intro">Ver introdução${icon('next')}</button></div>`];
  }
  const [title, description, art] = intro[state.introStep];
  const clip = clips.find(entry => entry.art === art);
  return ['Recorte', `<div class="group"><div class="intro-art">${artwork(clip)}</div><h3>${title}</h3><p class="subtle">${description}</p>
    <div class="inline-actions">
      ${state.introStep ? '<button class="action" type="button" data-action="intro-back">Voltar</button>' : ''}
      <button class="primary" type="button" data-action="intro-next">${state.introStep === intro.length - 1 ? 'Começar' : 'Continuar'}</button>
    </div></div>`];
}

function renderSheet(focusSearch = false) {
  const current = state.sheets.at(-1);
  if (!current) return;
  const [title, body] = contents(current);
  sheet.innerHTML = `<div class="sheet-heading"><h2 id="sheet-title">${title}</h2>${buttonGlyph('close', 'Fechar painel', 'close')}</div><div class="sheet-body">${body}</div>`;
  if (!sheet.open) sheet.showModal();
  else sheet.scrollTop = 0;
  if (focusSearch) document.querySelector('#search-input')?.focus({ preventScroll: true });
}

function openSheet(type, id, focusSearch = false) {
  if (!sheet.open) priorFocus = document.activeElement;
  state.sheets.push({ type, id });
  renderSheet(focusSearch);
}

function closeSheet(all = false) {
  if (!state.sheets.length) return false;
  if (all) state.sheets = [];
  else state.sheets.pop();
  if (state.sheets.length) {
    renderSheet();
  } else {
    sheet.close();
    if (priorFocus?.isConnected) priorFocus.focus({ preventScroll: true });
  }
  return true;
}

function toggle(key, id) {
  const contains = data[key].includes(id);
  data[key] = contains ? data[key].filter(value => value !== id) : [...data[key], id];
  writeData();
  return !contains;
}

async function share(id) {
  const clip = clips.find(entry => entry.id === id);
  const text = `Recorte · ${clip.title} — ${clip.app}`;
  try {
    if (navigator.share) await navigator.share({ title: 'Recorte', text });
    else if (navigator.clipboard) {
      await navigator.clipboard.writeText(text);
      notify('Título copiado');
    } else window.prompt('Copiar referência', text);
  } catch (error) {
    if (error.name !== 'AbortError') window.prompt('Copiar referência', text);
  }
}

const actions = {
  nav: value => { closeSheet(true); state.tab = value; state.playing = false; render(true); },
  layout: value => { state.layout = value; state.playing = false; render(true); },
  category: value => {
    state.category = value;
    if (!activeClips().some(clip => clip.id === state.clip)) {
      setClip(activeClips()[0].id);
    }
    render(true);
  },
  community: value => { state.community = value; render(true); },
  'open-clip': value => { closeSheet(true); setClip(value, 'clip'); render(true); },
  previous: () => changeClip(-1),
  next: () => changeClip(1),
  play: () => {
    if (state.seconds >= currentClip().duration) state.seconds = 0;
    state.playing = !state.playing;
    lastTime = performance.now();
    render();
  },
  save: () => { notify(toggle('saved', state.clip) ? 'Clipe salvo' : 'Clipe removido dos salvos'); render(); },
  like: () => {
    const draft = sheet.querySelector('input[name="text"]')?.value;
    toggle('liked', state.clip);
    renderSheet();
    if (draft) sheet.querySelector('input[name="text"]').value = draft;
  },
  follow: value => {
    toggle('follows', value);
    if (state.sheets.length) renderSheet();
    render();
  },
  search: () => openSheet('search', null, true),
  'clear-search': () => {
    state.query = '';
    const input = document.querySelector('#search-input');
    input.value = '';
    document.querySelector('#search-results').innerHTML = searchResults();
    input.focus();
  },
  'search-type': value => { state.searchType = value; renderSheet(); },
  recent: index => { state.query = data.recent[Number(index)]; renderSheet(); },
  topic: value => {
    rememberSearch();
    closeSheet(true);
    state.category = value;
    setClip(activeClips()[0].id, 'grid');
    render(true);
  },
  app: value => { if (state.sheets.at(-1)?.type === 'search') rememberSearch(); openSheet('app', value); },
  person: value => { if (state.sheets.at(-1)?.type === 'search') rememberSearch(); openSheet('person', value); },
  comments: () => openSheet('comments'),
  details: () => openSheet('details', state.clip),
  edit: () => openSheet('edit'),
  following: () => openSheet('following'),
  notifications: () => openSheet('notifications'),
  settings: () => openSheet('settings'),
  theme: value => { data.theme = value; writeData(); render(); renderSheet(); },
  intro: () => { state.introStep = 0; openSheet('intro'); },
  'intro-next': () => { if (state.introStep === intro.length - 1) closeSheet(); else { state.introStep++; renderSheet(); } },
  'intro-back': () => { state.introStep--; renderSheet(); },
  close: () => closeSheet(),
  share
};

document.addEventListener('click', event => {
  const button = event.target.closest('[data-action]');
  if (button && !button.disabled) actions[button.dataset.action]?.(button.dataset.value);
  if (event.target === sheet && sheet.open) {
    const rect = sheet.getBoundingClientRect();
    if (event.clientX < rect.x || event.clientX > rect.right || event.clientY < rect.y) closeSheet();
  }
});

document.addEventListener('input', event => {
  if (event.target.id === 'search-input') {
    state.query = event.target.value;
    document.querySelector('#search-results').innerHTML = searchResults();
  }
  if (event.target.id === 'seek') {
    state.seconds = Number(event.target.value);
    updatePlayback();
  }
});

document.addEventListener('submit', event => {
  const form = event.target;
  if (!form.dataset.form) return;
  event.preventDefault();
  const fields = new FormData(form);
  if (form.dataset.form === 'search') {
    rememberSearch();
    form.querySelector('input').blur();
  } else if (form.dataset.form === 'comment') {
    const text = fields.get('text').trim();
    if (!text) return;
    const id = state.clip;
    data.comments = { ...data.comments, [id]: [...(data.comments[id] ?? []), { name: data.profile.name, text }] };
    writeData();
    render();
    renderSheet();
    const list = sheet.querySelector('.comments');
    list.scrollTop = list.scrollHeight;
  } else {
    const profile = { name: fields.get('name').trim(), handle: fields.get('handle').trim(), bio: fields.get('bio').trim() };
    if (!profile.name || !profile.handle) return;
    data.profile = profile;
    data.favorites = fields.getAll('favorites');
    writeData();
    closeSheet();
    render();
    notify('Perfil atualizado');
  }
});

sheet.addEventListener('cancel', event => { event.preventDefault(); closeSheet(); });
app.addEventListener('pointerdown', event => {
  if (event.target.closest('#stage')) dragStart = [event.clientX, event.clientY];
});
app.addEventListener('pointerup', event => {
  if (!dragStart) return;
  const [x, y] = dragStart;
  dragStart = undefined;
  const dx = event.clientX - x;
  if (Math.abs(dx) > 44 && Math.abs(dx) > Math.abs(event.clientY - y) * 1.35) changeClip(dx < 0 ? 1 : -1);
});
app.addEventListener('pointercancel', () => { dragStart = undefined; });
app.addEventListener('keydown', event => {
  if (event.target.id !== 'stage' || !['ArrowLeft', 'ArrowRight'].includes(event.key)) return;
  event.preventDefault();
  changeClip(event.key === 'ArrowRight' ? 1 : -1);
});
window.visualViewport?.addEventListener('resize', () => {
  const viewport = window.visualViewport;
  const keyboard = Math.max(0, window.innerHeight - viewport.height - viewport.offsetTop);
  sheet.style.setProperty('--keyboard', `${keyboard}px`);
  sheet.style.maxHeight = `min(${Math.floor(viewport.height * .88)}px, 760px)`;
});
window.Recorte = {
  back: () => closeSheet(),
  ready: true
};
render();
requestAnimationFrame(tick);
