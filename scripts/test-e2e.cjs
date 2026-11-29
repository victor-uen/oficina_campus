/** Interface real com login -> REST -> JPA/H2 em arquivo -> consulta após reiniciar o Java. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const os = require('node:os');
const net = require('node:net');
const { spawn } = require('node:child_process');
const { once } = require('node:events');
const { chromium } = require('playwright');

const root = path.resolve(__dirname, '..');
const option = name => { const i = process.argv.indexOf(name); return i < 0 ? null : process.argv[i + 1]; };
const owner = option('--owner');
const all = fs.readdirSync(path.join(root, 'apresentacao-backend/src/main/resources/formularios'))
  .filter(f => f.endsWith('.json')).flatMap(f => JSON.parse(fs.readFileSync(path.join(root, 'apresentacao-backend/src/main/resources/formularios', f), 'utf8')));
const modules = all.filter(m => !owner || m.owner === Number(owner));
assert.ok(modules.length, 'O integrante selecionado não existe neste recorte.');
const output = path.join(root, 'apresentacao-backend/target/e2e');
fs.mkdirSync(output, { recursive: true });
const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'oficina-campus-e2e-'));
const jar = path.join(root, 'apresentacao-backend/target/oficina-campus.jar');
assert.ok(fs.existsSync(jar), 'Execute mvn verify antes do teste E2E.');
const delay = ms => new Promise(resolve => setTimeout(resolve, ms));
let server, browser, base, log;
const results = { edition: 'grupo', browser: null, flows: [], restart: false, errors: [] };
const MARINA = ['marina@example.com', 'marina123'], BEATRIZ = ['beatriz@example.com', 'beatriz123'];
const LUCAS = { nome: 'Lucas Portal', email: 'lucas.portal@example.com', telefone: '(81) 97777-0000', profissao: 'Estudante', senha: 'portal2026' };

/** Sessão da API fora do navegador: guarda os cookies (sessão e XSRF-TOKEN) e manda o token CSRF. */
function sessaoApi() {
  const jar = {};
  const guardar = r => { for (const c of r.headers.getSetCookie()) { const [par] = c.split(';'); const i = par.indexOf('='); const k = par.slice(0, i).trim(), v = par.slice(i + 1).trim(); if (!v || /max-age=0/i.test(c)) delete jar[k]; else jar[k] = v; } };
  const chamar = async (url, method = 'GET', body) => {
    const headers = { 'Content-Type': 'application/json', Cookie: Object.entries(jar).map(([k, v]) => `${k}=${v}`).join('; ') };
    if (method !== 'GET' && jar['XSRF-TOKEN']) headers['X-XSRF-TOKEN'] = decodeURIComponent(jar['XSRF-TOKEN']);
    const r = await fetch(base + url, { method, headers, ...(body ? { body: JSON.stringify(body) } : {}) }); guardar(r); return r;
  };
  return {
    chamar,
    async entrar([email, senha]) { await chamar('/api/acesso/sessao'); const r = await chamar('/api/acesso/entrar', 'POST', { email, senha }); assert.equal(r.status, 200, await r.text()); return this; }
  };
}
let marina;
async function request(url, method = 'GET', body) {
  const response = await marina.chamar(url, method, body);
  const data = await response.json();
  assert.ok(response.ok, `${method} ${url}: ${response.status} ${JSON.stringify(data)}`);
  return data;
}

async function start(selectedJar, suffix) {
  const listener = net.createServer();
  await new Promise(resolve => listener.listen(0, '127.0.0.1', resolve));
  const port = listener.address().port;
  await new Promise(resolve => listener.close(resolve));
  base = `http://127.0.0.1:${port}`;
  log = fs.openSync(path.join(output, `servidor-${suffix}.log`), 'w');
  server = spawn('java', ['-jar', selectedJar, `--server.port=${port}`, `--spring.datasource.url=jdbc:h2:file:${path.join(temp, 'campus')};DB_CLOSE_ON_EXIT=FALSE`, `--campus.agora=${AGORA}`, '--campus.acesso.contas-de-exemplo=true'], { cwd: root, stdio: ['ignore', log, log] });
  for (let i = 0; i < 180; i++) {
    if (server.exitCode !== null) throw Error(`Servidor encerrou: consulte servidor-${suffix}.log`);
    try { if ((await fetch(base + '/api/meta')).ok) return; } catch { }
    await delay(500);
  }
  throw Error('O servidor não ficou disponível em 90 segundos.');
}

async function stop() {
  if (server && server.exitCode === null) {
    const closed = once(server, 'exit');
    server.kill('SIGTERM');
    const timer = setTimeout(() => server.kill('SIGKILL'), 15000);
    await closed;
    clearTimeout(timer);
  }
  server = null;
  if (log !== undefined) { fs.closeSync(log); log = undefined; }
}

const ORDER = ['instrutores', 'espacos', 'oficinas', 'usuarios', 'parceiras', 'equipamentos', 'sugestoes', 'atendimentos', 'faq', 'comunicados', 'interesses', 'participantes', 'avaliacoes', 'kits', 'acessibilidade', 'materiais', 'guias', 'leituras', 'tarefas', 'ocorrencias'];
const TAB = { Pessoas: 'pessoas', Recursos: 'recursos', 'Preparação': 'preparacao', 'Execução': 'execucao' };
const AGORA = '2026-10-20T12:00';

async function run() {
  await start(jar, 'aplicacao');

  browser = await chromium.launch({ headless: true, ...(process.env.CAMPUS_CHROMIUM_EXECUTABLE ? { executablePath: process.env.CAMPUS_CHROMIUM_EXECUTABLE } : {}), args: ['--no-sandbox'] });
  results.browser = browser.version();
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 } });
  const page = await context.newPage();
  page.on('pageerror', e => results.errors.push(e.message));
  marina = await sessaoApi().entrar(MARINA);
  // Sem login, a API da organização recusa; a interface abre no portal da comunidade.
  assert.equal((await fetch(base + '/api/registros/oficinas')).status, 401);
  await page.goto(base);
  await page.waitForSelector('.sitehead [data-action="login"]');
  assert.equal(await page.locator('[data-action="profile"]').count(), 0, 'sem seletor de perfil na aplicação real');
  await page.screenshot({ path: path.join(output, 'portal-visitante.png') });
  async function entrar([email, senha], esperado = '.sidebar') {
    await page.locator('[data-action="login"]').first().click();
    await page.waitForSelector('#login-form');
    await page.fill('#login-email', email); await page.fill('#login-senha', senha);
    const r = page.waitForResponse(x => x.url().endsWith('/api/acesso/entrar'));
    await page.locator('[form="login-form"]').click();
    assert.equal((await r).status(), 200);
    await page.waitForSelector(esperado);
    await page.waitForTimeout(200);
  }
  async function sair() {
    await page.locator('[data-action="logout"]').first().click();
    await page.waitForSelector('.sitehead [data-action="login"]');
    await page.waitForTimeout(200);
  }
  // Senha errada não entra.
  await page.locator('[data-action="login"]').first().click();
  await page.fill('#login-email', MARINA[0]); await page.fill('#login-senha', 'senhaErrada1');
  await page.locator('[form="login-form"]').click();
  await page.waitForFunction(() => /E-mail ou senha incorretos/.test(document.querySelector('.form-error')?.textContent || ''));
  await page.keyboard.press('Escape');
  await entrar(MARINA, '.hero');
  assert.match(await page.locator('.badge').first().innerText(), /banco relacional/);
  assert.match(await page.locator('.usermenu').innerText(), /Marina/);
  console.log('PASS login: visitante vê o portal; senha errada é recusada; Marina entra na organização.');

  async function go(hash) {
    await page.evaluate(h => { location.hash = h; }, hash);
    await page.waitForFunction(h => location.hash === '#' + h && document.querySelector('#conteudo') && !document.querySelector('#drawer').open, hash);
  }
  async function details(row) {
    await page.locator(`[data-action="detail"][data-id="${row.id}"]`).first().click();
    await page.waitForSelector('#drawer[open]');
  }
  async function closed() { await page.waitForFunction(() => !document.querySelector('#drawer').open && !document.querySelector('#confirm').open); }
  async function confirmed(url) {
    const response = page.waitForResponse(r => r.url().endsWith(url) && r.request().method() === 'POST');
    await page.locator('#accept-confirm').click();
    const received = await response;
    assert.equal(received.status(), 200, await received.text());
    const next = await received.json();
    await closed();
    return next;
  }
  async function transition(m, row, action) {
    if (m.id === 'oficinas') { await go(`oficina/${row.id}`); await page.locator(`.headactions [data-action="${action}"]`).click(); }
    else { await details(row); await page.locator(`#drawer [data-action="${action}"]`).click(); }
    return confirmed(`/api/registros/${m.id}/${row.id}/${action}`);
  }
  async function fillForm(m, data) {
    for (const field of m.fields) {
      if (field.readonly) continue;
      const locator = page.locator(`#drawer [name="${field.key}"]`);
      if (field.kind === 'ref' && !field.multiple && await locator.first().getAttribute('type') === 'hidden') continue; // oficina já escolhida pela aba
      if (field.kind === 'list') {
        for (let i = 0; i < data[field.key].length; i++) {
          if (i > 0) await page.locator('[data-action="addcomponent"]').click();
          await page.locator('[name="componente"]').nth(i).fill(data[field.key][i]);
        }
      } else if (field.kind === 'ref' && field.multiple) {
        for (const id of data[field.key]) await page.locator(`[name="${field.key}"][value="${id}"]`).check();
      } else if (field.kind === 'select' || field.kind === 'ref') await locator.selectOption(data[field.key] || '');
      else await locator.fill(data[field.key] == null ? '' : String(data[field.key]));
    }
  }

  const saved = [];
  const criados = {}; // primeira ficha criada pela tela em cada módulo; "@modulo:N" usa a ficha N quando existe
  const ref = v => { if (typeof v !== 'string' || !/^@\w+:\d+$/.test(v)) return v; const [mod, n] = v.slice(1).split(':'); return criados[`${mod}:${n}`] || criados[mod]; };
  const resolve = seed => Object.fromEntries(Object.entries(seed).map(([k, v]) => [k, Array.isArray(v) ? [...new Set(v.map(ref))] : ref(v)]));
  const sortedModules = [...modules].sort((a, b) => ORDER.indexOf(a.id) - ORDER.indexOf(b.id));
  for (const m of sortedModules) {
    if (m.create === false) continue; // chegam pelo portal; os fluxos de Lucas estão abaixo
    if (m.id === 'avaliacoes' && !criados['oficinas:3']) {
      // A avaliação só é aceita depois da oficina: o exemplo 3 é uma oficina realizada.
      const passada = await request('/api/registros/oficinas', 'POST', { dados: resolve(all.find(x => x.id === 'oficinas').seeds[3]) });
      criados['oficinas:3'] = passada.id;
      await page.reload(); await page.waitForSelector('.sidebar'); await page.waitForTimeout(200); // a tela relê os cadastros
    }
    const data = resolve(structuredClone(m.seeds[0]));
    if (m.menu.includes('organizacao')) { await go(m.id); await page.locator('[data-action="create"]').first().click(); }
    else { await go(`oficina/${data.oficina}/${TAB[m.tab]}`); await page.locator(`[data-action="createin"][data-module="${m.id}"]`).click(); }
    await page.waitForSelector('#record-form');
    await fillForm(m, data);
    // Exercita validações pela tela antes de gravar a ficha de oficina.
    if (m.id === 'oficinas') {
      await page.locator('[name="duracao"]').fill('0');
      await page.locator('[form="record-form"]').click();
      await page.waitForSelector('.form-error');
      await page.locator('[name="duracao"]').fill(String(data.duracao));
      await page.locator('[name="limite"]').fill('31');
      await page.locator('[form="record-form"]').click();
      await page.waitForFunction(() => /capacidade do espaço/.test(document.querySelector('.form-error')?.textContent || ''));
      await page.locator('[name="limite"]').fill(String(data.limite));
    }
    const creation = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}`) && r.request().method() === 'POST');
    await page.locator('[form="record-form"]').click();
    const response = await creation;
    assert.equal(response.status(), 201, await response.text());
    let row = await response.json();
    if (m.id === 'usuarios') {
      // A senha provisória aparece uma única vez, no cabeçalho da resposta e na tela.
      const senha = response.headers()['senha-provisoria'];
      assert.equal(senha.length, 10);
      await page.waitForSelector('.confirmation .secret');
      assert.equal(await page.locator('.confirmation .secret').innerText(), senha);
      await page.screenshot({ path: path.join(output, 'conta-senha-provisoria.png') });
      await page.locator('#drawer [data-action="close"]').last().click();
    }
    await closed();
    assert.deepEqual((await request(`/api/registros/${m.id}/${row.id}`)).dados, data);

    if (m.id === 'oficinas') { await go(`oficina/${row.id}`); await page.locator('.headactions [data-action="edit"]').click(); }
    else { await details(row); await page.locator('#drawer [data-action="edit"]').click(); }
    const editable = m.fields.find(f => ['text', 'textarea', 'singleline'].includes(f.kind));
    const updated = 'Revisado para teste de interface';
    await page.locator(`[name="${editable.key}"]`).fill(updated);
    const edition = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}/${row.id}`) && r.request().method() === 'PUT');
    await page.locator('[form="record-form"]').click();
    const edited = await edition;
    assert.equal(edited.status(), 200, await edited.text());
    row = await edited.json();
    await closed();
    assert.equal(row.dados[editable.key], updated);

    const publico = m.id === 'faq' ? '/api/public/faq' : '/api/public/conteudo';
    if (m.policy === 'conteudo') {
      row = await transition(m, row, 'publicar');
      assert.ok((await request(publico)).some(r => r.id === row.id));
      row = await transition(m, row, 'ocultar');
      assert.ok(!(await request(publico)).some(r => r.id === row.id));
      row = await transition(m, row, 'publicar');
    }
    row = await transition(m, row, 'arquivar');
    assert.equal(row.estado, 'ARQUIVADO');
    if (m.id !== 'oficinas') {
      await details(row);
      assert.equal(await page.locator('#drawer [data-action="edit"]').count(), m.policy === 'operacao' ? 1 : 0);
      await page.locator('#drawer [data-action="close"]').click();
    }
    row = await transition(m, row, 'restaurar');
    assert.equal(row.estado, m.policy === 'conteudo' ? 'OCULTO' : 'ATIVO');
    if (m.policy === 'conteudo') row = await transition(m, row, 'publicar');
    assert.deepEqual(await request(`/api/registros/${m.id}/${row.id}`), row);
    if (!criados[m.id]) criados[m.id] = row.id;
    saved.push(row);
    results.flows.push({ module: m.id, create: true, edit: true, archive: true, restore: true, publication: m.policy === 'conteudo' ? true : null });
    console.log(`PASS ${m.id}: tela -> REST -> ORM; edição, arquivamento e restauração${m.policy === 'conteudo' ? ', publicação/ocultação' : ''}.`);
  }

  // Calendário: a oficina aparece no dia certo e o clique abre a página dela.
  await go('calendario');
  await page.locator(`.calevent[data-id="${criados.oficinas}"]`).click();
  await page.waitForFunction(id => location.hash === '#oficina/' + id && document.querySelector('.tabs'), criados.oficinas);
  await page.screenshot({ path: path.join(output, 'oficina-marina.png'), fullPage: true });
  console.log('PASS calendário: clique na oficina abre a página com abas.');

  // Lucas: sem login, "Tenho interesse" pede a conta; ele cria a conta e confirma com os contatos dela.
  await sair();
  await page.waitForSelector('.portalcourse');
  if (all.find(m => m.id === 'interesses')) {
    await page.locator(`[data-action="community"][data-module="interesses"][data-oficina="${criados.oficinas}"]`).click();
    await page.waitForSelector('#login-form');
    assert.match(await page.locator('#drawer').innerText(), /manifestar interesse/);
    await page.locator('#drawer [data-action="signup"]').click();
    await page.waitForSelector('#signup-form');
    for (const [k, v] of Object.entries({ nome: LUCAS.nome, email: LUCAS.email, telefone: LUCAS.telefone, profissao: LUCAS.profissao, senha: LUCAS.senha, confirmar: LUCAS.senha })) await page.fill(`#cad-${k}`, v);
    await page.locator('[form="signup-form"]').click();
    await page.waitForSelector('#record-form[data-module="interesses"]');
    assert.equal(await page.locator('#record-form input[name="email"][type="hidden"]').getAttribute('value'), LUCAS.email, 'contatos vêm da conta');
    const publico = page.waitForResponse(r => r.url().endsWith('/api/public/interesses') && r.request().method() === 'POST');
    await page.locator('[form="record-form"]').click();
    const enviado = await publico;
    assert.equal(enviado.status(), 201, await enviado.text());
    await page.waitForSelector('.confirmation');
    assert.match(await page.locator('.confirmation').innerText(), /lucas\.portal@example\.com/);
    await page.screenshot({ path: path.join(output, 'interesse-enviado.png') });
    await page.locator('#drawer [data-action="close"]').first().click();
    await page.waitForSelector(`.portalcourse .pill`);
    const interesse = await enviado.json();
    assert.equal(interesse.dados.nome, LUCAS.nome);
    console.log('PASS portal: Lucas criou a conta, manifestou interesse com os contatos dela e recebeu o aviso do e-mail.');
    // Avaliar: só quem participou da oficina realizada.
    if (criados['oficinas:3']) {
      assert.equal(await page.locator('.portalcourse.past [data-module="avaliacoes"]').count(), 0, 'sem participação, sem avaliação');
      await request('/api/registros/participantes', 'POST', { dados: { nome: LUCAS.nome, email: LUCAS.email, telefone: LUCAS.telefone, profissao: LUCAS.profissao, observacoes: '', oficina: criados['oficinas:3'] } });
      await page.reload(); await page.waitForSelector('.portalcourse'); await page.waitForTimeout(200);
      await page.locator('.portalcourse.past [data-module="avaliacoes"]').click();
      await page.waitForSelector('#record-form[data-module="avaliacoes"]');
      await page.locator('#drawer [name="nota"]').fill('5');
      await page.locator('#drawer [name="aspecto"]').selectOption('Conteúdo da oficina');
      await page.locator('#drawer [name="comentario"]').fill('Gostei muito da prática.');
      const av = page.waitForResponse(r => r.url().endsWith('/api/public/avaliacoes') && r.request().method() === 'POST');
      await page.locator('[form="record-form"]').click();
      assert.equal((await av).status(), 201);
      await closed();
      await page.waitForFunction(() => /Avaliação enviada/.test(document.querySelector('.portalcourse.past')?.innerText || ''));
      console.log('PASS portal: Avaliar aparece só para quem participou e uma vez por oficina.');
    }
    // Beatriz aceita: o interesse vira participante da oficina.
    await sair();
    await entrar(BEATRIZ, '.checklist');
    assert.equal(await page.locator('.sidebar [href="#usuarios"]').count(), 0, 'Beatriz não vê as contas');
    await page.screenshot({ path: path.join(output, 'beatriz-inicio.png'), fullPage: true });
    await go(`oficina/${criados.oficinas}/pessoas`);
    await page.locator(`[data-action="aceitar"][data-id="${interesse.id}"]`).click();
    const aceito = await confirmed(`/api/registros/interesses/${interesse.id}/aceitar`);
    assert.equal(aceito.dados.situacao, 'Aceita');
    const participantes = await request(`/api/registros/participantes?oficina=${criados.oficinas}`);
    assert.ok(participantes.items.some(p => p.dados.email === LUCAS.email));
    saved.push(aceito);
    console.log('PASS apoio: Beatriz aceitou o interesse e a pessoa virou participante.');
    await sair();
  }
  // Atendimento e sugestão: Lucas envia; Beatriz consulta. Quando a tela tem a ação "responder", Marina responde
  // e Lucas lê a resposta em Minhas inscrições; senão, Marina também apenas consulta.
  const portalSo = [['atendimentos', { assunto: 'Certificado da oficina', descricao: 'A oficina emite certificado de participação?', categoria: 'Dúvida' }, 'Respondido'],
    ['sugestoes', { titulo: 'Introdução ao Arduino', descricao: 'Montar o primeiro circuito com sensores.', justificativa: 'Muitos alunos pediram eletrônica.', publico: 'Iniciantes' }, 'Aprovada']];
  for (const [id, dados, situacao] of portalSo) {
    if (!all.some(m => m.id === id)) continue;
    const responde = (all.find(m => m.id === id).actions || []).includes('responder');
    await entrar([LUCAS.email, LUCAS.senha], '.sitehead .usermenu .who');
    await page.locator(`.sitenav [data-action="community"][data-module="${id}"]`).click();
    for (const [k, v] of Object.entries(dados)) {
      const el = page.locator(`#drawer [name="${k}"]`);
      if (await el.evaluate(e => e.tagName) === 'SELECT') await el.selectOption(v); else await el.fill(v);
    }
    const envio = page.waitForResponse(r => r.url().endsWith(`/api/public/${id}`) && r.request().method() === 'POST');
    await page.locator('[form="record-form"]').click();
    const recebido = await envio;
    assert.equal(recebido.status(), 201, await recebido.text());
    let row = await recebido.json();
    await closed();
    await sair();
    await entrar(BEATRIZ, '.sidebar');
    await go(id);
    await details(row);
    assert.equal(await page.locator('#drawer [data-action="responder"], #drawer [data-action="edit"], #drawer [data-action="arquivar"]').count(), 0, `${id}: Beatriz só consulta`);
    await page.keyboard.press('Escape'); await closed();
    await sair();
    await entrar(MARINA, '.hero');
    await go(id);
    assert.equal(await page.locator('[data-action="create"]').count(), 0);
    await details(row);
    assert.equal(await page.locator('#drawer [data-action="edit"]').count(), 0);
    if (!responde) {
      assert.equal(await page.locator('#drawer [data-action="arquivar"], #drawer [data-action="responder"]').count(), 0, `${id}: somente consulta`);
      await page.keyboard.press('Escape'); await closed();
      assert.equal((await marina.chamar(`/api/registros/${id}/${row.id}/arquivar`, 'POST', { versao: row.versao })).status, 409);
      saved.push(row);
      await sair();
      console.log(`PASS ${id}: Lucas enviou pelo portal; Marina e Beatriz apenas consultam.`);
      continue;
    }
    await page.locator('#drawer [data-action="responder"]').click();
    await page.waitForSelector('#respond-form');
    await page.locator('#f-situacao').selectOption(situacao);
    await page.locator('#f-resposta').fill('Obrigada! Vamos tratar disso na próxima reunião.');
    const resposta = page.waitForResponse(r => r.url().endsWith(`/api/registros/${id}/${row.id}/responder`));
    await page.locator('[form="respond-form"]').click();
    assert.equal((await resposta).status(), 200);
    await closed();
    row = await request(`/api/registros/${id}/${row.id}`);
    assert.equal(row.dados.situacao, situacao);
    saved.push(row);
    await sair();
    await entrar([LUCAS.email, LUCAS.senha], '.sitehead .usermenu .who');
    await page.locator('[data-action="portaltab"][data-tab="minhas"]').click();
    await page.waitForFunction(t => document.querySelector('.minhasgrid')?.innerText.includes(t), 'Vamos tratar disso na próxima reunião.');
    await page.screenshot({ path: path.join(output, `minhas-inscricoes-${id}.png`), fullPage: true });
    await sair();
    console.log(`PASS ${id}: Lucas enviou; Marina respondeu (${situacao}); Beatriz só consulta; Lucas leu a resposta em Minhas inscrições.`);
  }
  await entrar([LUCAS.email, LUCAS.senha], '.sitehead .usermenu .who');
  await page.waitForSelector('.portalcourse');
  await page.screenshot({ path: path.join(output, 'portal-lucas.png'), fullPage: true });
  for (const tab of ['comunicados', 'faq']) if (all.some(m => m.id === tab)) {
    await page.locator(`[data-action="portaltab"][data-tab="${tab}"]`).click();
    await page.waitForSelector(tab === 'faq' ? '.faqitem' : '.portalitem');
  }
  // Lucas não acessa a API da organização mesmo com sessão.
  assert.equal(await page.evaluate(() => fetch('/api/registros/oficinas').then(r => r.status)), 403);
  await sair();
  await entrar(MARINA, '.hero');
  await page.evaluate(() => { location.hash = 'dominio'; });
  await page.waitForSelector('.persona');
  assert.equal(await page.locator('.persona').count(), 3);
  await page.evaluate(() => { location.hash = 'mapa'; });
  await page.waitForSelector('button.storycard');
  assert.equal(await page.locator('button.storycard').count(), all.length * 3);
  await page.screenshot({ path: path.join(output, 'mapa-desktop.png'), fullPage: true });
  await page.evaluate(() => { location.hash = 'roteiro'; });
  await page.waitForSelector('.timeline-row');
  await page.setViewportSize({ width: 390, height: 844 });
  await page.screenshot({ path: path.join(output, 'roteiro-mobile.png'), fullPage: true });
  await browser.close(); browser = null;
  await stop();
  await start(jar, 'reiniciado');
  marina = await sessaoApi().entrar(MARINA);
  for (const row of saved) assert.deepEqual(await request(`/api/registros/${row.modulo}/${row.id}`), row);
  results.restart = true;
  assert.deepEqual(results.errors, []);
  console.log(`PASS persistência: ${saved.length} fichas preservadas após reiniciar.`);
}

run().catch(error => { results.errors.push(error.stack); console.error(error); process.exitCode = 1; }).finally(async () => {
  if (browser) await browser.close();
  await stop();
  fs.writeFileSync(path.join(output, 'resultados.json'), JSON.stringify(results, null, 2) + '\n');
  fs.rmSync(temp, { recursive: true, force: true });
});
