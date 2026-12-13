import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { setTimeout as delay } from 'node:timers/promises';

const serial = process.env.LAB_ANDROID_SERIAL;
const adb = (...args) => execFileSync('adb', [...(serial ? ['-s', serial] : []), ...args], {
  encoding: 'utf8',
  timeout: 10000
}).trim();
const pid = adb('shell', 'pidof', 'dev.lucasouza.recorte');
assert.match(pid, /^[0-9]+$/, 'Processo do Recorte ausente');
const port = adb('forward', 'tcp:0', `localabstract:webview_devtools_remote_${pid}`);
assert.match(port, /^[0-9]+$/, 'Porta do WebView ausente');

let socket;
try {
  const response = await fetch(`http://127.0.0.1:${port}/json/list`, { signal: AbortSignal.timeout(10000) });
  assert.ok(response.ok, 'O WebView não respondeu à consulta do dispositivo');
  const page = (await response.json()).find(target => target.type === 'page');
  assert.ok(page?.webSocketDebuggerUrl, 'Nenhuma tela do Recorte foi encontrada');
  const url = new URL(page.webSocketDebuggerUrl);
  url.host = `127.0.0.1:${port}`;
  socket = new WebSocket(url);
  await new Promise((resolve, reject) => {
    socket.addEventListener('open', resolve, { once: true });
    socket.addEventListener('error', () => reject(new Error('Falha ao conectar ao WebView')), { once: true });
  });

  let id = 0;
  function send(method, params = {}) {
    const request = ++id;
    return new Promise((resolve, reject) => {
      function complete(result) {
        clearTimeout(timer);
        socket.removeEventListener('message', receive);
        if (result.error) reject(new Error(result.error.message));
        else resolve(result.result);
      }
      function receive(event) {
        const response = JSON.parse(event.data);
        if (response.id === request) complete(response);
      }
      const timer = setTimeout(() => complete({ error: { message: `Sem resposta do WebView para ${method}` } }), 8000);
      socket.addEventListener('message', receive);
      socket.send(JSON.stringify({ id: request, method, params }));
    });
  }
  async function evaluate(expression) {
    const response = await send('Runtime.evaluate', { expression, returnByValue: true });
    assert.ok(!response.exceptionDetails, response.exceptionDetails?.text);
    return response.result.value;
  }
  async function waitFor(expression, message) {
    for (let attempt = 0; attempt < 20; attempt++) {
      if (await evaluate(expression)) return;
      await delay(180);
    }
    throw new Error(message);
  }
  async function tap(id) {
    const expression = `document.getElementById(${JSON.stringify(id)})`;
    await waitFor(`!!${expression}`, `Controle ausente: ${id}`);
    const point = await evaluate(`(() => {
      const r = ${expression}.getBoundingClientRect();
      return {x: r.left + r.width / 2, y: r.top + r.height / 2};
    })()`);
    await send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [point] });
    await send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  }
  await waitFor("document.querySelector('.feature h2')?.textContent === 'Sintonia fina'", 'Clipe inicial ausente');
  await tap('recorte-grid');
  await tap('recorte-card-deriva');
  await waitFor("document.querySelector('.feature h2')?.textContent === 'O mapa se abre'", 'O clipe selecionado não abriu');
  await tap('recorte-save');
  await waitFor("document.getElementById('recorte-save')?.getAttribute('aria-pressed') === 'true'", 'O clipe não foi salvo');
  await tap('recorte-nav-saved');
  await waitFor("document.querySelector('main h1')?.textContent === 'Salvos' && !!document.getElementById('recorte-card-deriva')", 'O clipe não apareceu nos salvos');
  console.log('PASS Android WebView: grade → clipe → salvar → salvos');
} finally {
  socket?.close();
  adb('forward', '--remove', `tcp:${port}`);
}
