/** Exercita a interface e a persistência no perfil local ou no Compose de teste. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const os = require('node:os');
const net = require('node:net');
const { execFile, spawn } = require('node:child_process');
const { once } = require('node:events');
const { promisify } = require('node:util');
const { chromium } = require('playwright');

const root = path.resolve(__dirname, '..');
const option = name => { const i = process.argv.indexOf(name); return i < 0 ? null : process.argv[i + 1]; };
const owner = option('--owner');
const projeto = option('--projeto');
const porta = option('--porta') || process.env.FCCPD_PORT || '8080';
assert.ok(!projeto || /^[a-z0-9][a-z0-9_-]*$/.test(projeto), 'Informe o nome de um projeto Compose de teste.');
assert.ok(/^\d+$/.test(porta) && Number(porta) >= 1 && Number(porta) <= 65535, 'Informe uma porta válida.');
const all = fs.readdirSync(path.join(root, 'apresentacao-backend/src/main/resources/formularios'))
  .filter(f => f.endsWith('.json')).flatMap(f => JSON.parse(fs.readFileSync(path.join(root, 'apresentacao-backend/src/main/resources/formularios', f), 'utf8')));
const modules = all.filter(m => !owner || m.owner === Number(owner));
assert.ok(modules.length, 'O integrante selecionado não existe neste recorte.');
const output = path.join(root, 'apresentacao-backend/target', projeto ? 'e2e-distribuido' : 'e2e');
fs.mkdirSync(output, { recursive: true });
const jar = path.join(root, 'apresentacao-backend/target/oficina-campus.jar');
const java = process.env.CAMPUS_JAVA_EXECUTABLE || 'java';
assert.ok(projeto || fs.existsSync(jar), 'Execute mvn verify antes do teste E2E.');
const temp = projeto ? null : fs.mkdtempSync(path.join(os.tmpdir(), 'oficina-campus-e2e-'));
const delay = ms => new Promise(resolve => setTimeout(resolve, ms));
let server, browser, base, log;
const results = { edition: 'grupo', ambiente: projeto ? 'compose' : 'h2', browser: null, flows: [], restart: false, errors: [] };

async function request(url, method = 'GET', body) {
  const response = await fetch(base + url, { method, headers: { 'Content-Type': 'application/json' }, ...(body ? { body: JSON.stringify(body) } : {}) });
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
  server = spawn(java, ['-jar', selectedJar, `--server.port=${port}`, `--spring.datasource.url=jdbc:h2:file:${path.join(temp, 'campus')};DB_CLOSE_ON_EXIT=FALSE`], { cwd: root, stdio: ['ignore', log, log] });
  await esperarApi(suffix);
}

async function esperarApi(suffix) {
  for (let i = 0; i < 180; i++) {
    if (server && server.exitCode !== null) throw Error(`Servidor encerrou. Consulte servidor-${suffix}.log.`);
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

async function esperarVisibilidade(rota, id, visivel) {
  for (let i = 0; i < 80; i++) {
    if ((await request(rota)).some(r => r.id === id) === visivel) return;
    await delay(250);
  }
  throw Error(`A visibilidade de ${id} em ${rota} deveria ser ${visivel}.`);
}

async function run() {
  if (projeto) {
    base = `http://127.0.0.1:${porta}`;
    await esperarApi();
  } else await start(jar, 'aplicacao');

  browser = await chromium.launch({ headless: true, ...(process.env.CAMPUS_CHROMIUM_EXECUTABLE ? { executablePath: process.env.CAMPUS_CHROMIUM_EXECUTABLE } : {}), args: ['--no-sandbox'] });
  results.browser = browser.version();
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 } });
  const page = await context.newPage();
  page.on('pageerror', e => results.errors.push(e.message));
  await page.goto(base);
  await page.waitForSelector('.hero');
  assert.match(await page.locator('.badge').first().innerText(), /banco relacional/);

  async function route(id) {
    await page.evaluate(id => { location.hash = id; }, id);
    await page.waitForFunction(id => document.querySelector('.navlink.active')?.getAttribute('href') === '#' + id, id);
  }
  async function details(m, row) {
    await page.locator(`[data-action="detail"][data-id="${row.id}"]`).first().click();
    await page.waitForSelector('#drawer[open]');
  }
  async function closed() { await page.waitForFunction(() => !document.querySelector('#drawer').open && !document.querySelector('#confirm').open); }
  async function transition(m, row, action) {
    await details(m, row);
    await page.locator(`#drawer [data-action="${action}"]`).click();
    const response = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}/${row.id}/${action}`) && r.request().method() === 'POST');
    await page.locator('#accept-confirm').click();
    const received = await response;
    assert.equal(received.status(), 200);
    const next = await received.json();
    await closed();
    return next;
  }

  const saved = [];
  for (const m of modules) {
    await route(m.id);
    await page.locator('[data-action="create"]').first().click();
    const data = structuredClone(m.seeds[0]);
    for (const field of m.fields) {
      if (field.kind === 'list') {
        for (let i = 0; i < data[field.key].length; i++) {
          if (i > 0) await page.locator('[data-action="addcomponent"]').click();
          await page.locator('[name="componente"]').nth(i).fill(data[field.key][i]);
        }
      } else if (field.kind === 'select') await page.locator(`[name="${field.key}"]`).selectOption(data[field.key]);
      else await page.locator(`[name="${field.key}"]`).fill(data[field.key] == null ? '' : String(data[field.key]));
    }
    // Exercita uma validação pela tela antes de gravar a ficha de oficina.
    if (m.id === 'oficinas') {
      await page.locator('[name="duracao"]').fill('0');
      await page.locator('[form="record-form"]').click();
      await page.waitForSelector('.form-error');
      await page.locator('[name="duracao"]').fill(String(data.duracao));
    }
    const creation = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}`) && r.request().method() === 'POST');
    await page.locator('[form="record-form"]').click();
    const response = await creation;
    assert.equal(response.status(), 201);
    let row = await response.json();
    await closed();
    assert.deepEqual((await request(`/api/registros/${m.id}/${row.id}`)).dados, data);

    await details(m, row);
    await page.locator('#drawer [data-action="edit"]').click();
    const editable = m.fields.find(f => ['text', 'textarea', 'singleline'].includes(f.kind));
    const updated = 'Revisado para teste de interface';
    await page.locator(`[name="${editable.key}"]`).fill(updated);
    const edition = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}/${row.id}`) && r.request().method() === 'PUT');
    await page.locator('[form="record-form"]').click();
    const edited = await edition;
    assert.equal(edited.status(), 200);
    row = await edited.json();
    await closed();
    assert.equal(row.dados[editable.key], updated);

    const rotaPublica = { oficina: '/api/portal/oficinas', conteudo: '/api/public/conteudo' }[m.policy];
    if (rotaPublica) {
      row = await transition(m, row, 'publicar');
      await esperarVisibilidade(rotaPublica, row.id, true);
      if (m.policy === 'oficina') {
        await route('portal');
        await page.locator('#oficinas-publicadas').getByRole('heading', { name: updated, exact: true }).waitFor();
        const downloadPronto = page.waitForEvent('download');
        await page.getByRole('link', { name: 'Baixar PDFs por categoria' }).click();
        const download = await downloadPronto;
        assert.equal(download.suggestedFilename(), 'catalogos-oficina-campus.zip');
        assert.equal(await download.failure(), null);
        await route(m.id);
      }
      row = await transition(m, row, 'ocultar');
      await esperarVisibilidade(rotaPublica, row.id, false);
      row = await transition(m, row, 'publicar');
      await esperarVisibilidade(rotaPublica, row.id, true);
    }
    row = await transition(m, row, 'arquivar');
    assert.equal(row.estado, 'ARQUIVADO');
    await details(m, row);
    assert.equal(await page.locator('#drawer [data-action="edit"]').count(), m.policy === 'operacao' ? 1 : 0);
    if (m.policy === 'operacao') {
      const situation = row.dados.situacao;
      await page.locator('#drawer [data-action="edit"]').click();
      const change = page.waitForResponse(r => r.url().endsWith(`/api/registros/${m.id}/${row.id}`) && r.request().method() === 'PUT');
      await page.locator('[form="record-form"]').click();
      row = await (await change).json();
      assert.equal(row.estado, 'ARQUIVADO'); assert.equal(row.dados.situacao, situation);
      await closed();
    } else await page.locator('#drawer [data-action="close"]').click();
    row = await transition(m, row, 'restaurar');
    assert.equal(row.estado, m.policy === 'conteudo' ? 'OCULTO' : 'ATIVO');
    if (rotaPublica) await esperarVisibilidade(rotaPublica, row.id, false);
    assert.deepEqual(await request(`/api/registros/${m.id}/${row.id}`), row);
    saved.push(row);
    results.flows.push({ module: m.id, create: true, edit: true, archive: true, restore: true, publication: rotaPublica ? true : null });
    console.log(`PASS ${m.id}: tela -> REST -> ORM; edição, arquivamento e restauração${rotaPublica ? ', publicação/ocultação' : ''}.`);
  }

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
  if (projeto) {
    await promisify(execFile)('docker', ['compose', '-p', projeto, 'restart', 'api'], { cwd: root, timeout: 60000 });
    await esperarApi();
  } else {
    await stop();
    await start(jar, 'reiniciado');
  }
  for (const row of saved) assert.deepEqual(await request(`/api/registros/${row.modulo}/${row.id}`), row);
  results.restart = true;
  assert.deepEqual(results.errors, []);
  console.log(`PASS persistência: ${saved.length} fichas preservadas após reiniciar.`);
}

run().catch(error => { results.errors.push(error.stack); console.error(error); process.exitCode = 1; }).finally(async () => {
  if (browser) await browser.close();
  await stop();
  fs.writeFileSync(path.join(output, 'resultados.json'), JSON.stringify(results, null, 2) + '\n');
  if (temp) fs.rmSync(temp, { recursive: true, force: true });
});
