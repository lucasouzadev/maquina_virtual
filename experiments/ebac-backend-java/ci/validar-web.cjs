const assert = require('node:assert/strict');
const { readFile } = require('node:fs/promises');
const { chromium } = require('playwright');

const jsf = 'http://127.0.0.1:8080/cadastro-jsf/';
const war = 'http://127.0.0.1:8080/modulo39/';

async function esperar(url) {
  for (let tentativa = 0; tentativa < 60; tentativa++) {
    try {
      if ((await fetch(url)).ok) return;
    } catch {}
    await new Promise(resolve => setTimeout(resolve, 1000));
  }
  const resposta = await fetch(url);
  throw new Error('Tomcat respondeu ' + resposta.status + ' para ' + url);
}

async function capturarTerminal(browser, modulo) {
  const terminal = await browser.newPage({ viewport: { width: 1180, height: 960 } });
  const arquivo = modulo === '03' ? '03-jdk.txt' : modulo + '-sql.txt';
  const saida = await readFile('evidencias/' + arquivo, 'utf8');
  await terminal.setContent('<html lang="pt-BR"><title>Registro do runner</title><body style="margin:24px;background:#181818;color:#f4f4f4"><pre style="font:16px monospace;line-height:1.45;white-space:pre-wrap"></pre></body></html>');
  await terminal.locator('pre').evaluate((el, texto) => { el.textContent = texto; }, saida);
  await terminal.screenshot({ path: 'evidencias/' + modulo + '-registro.png', fullPage: true });
  await terminal.close();
}

async function main() {
  const browser = await chromium.launch({ channel: 'chrome', headless: true });
  try {
    for (const modulo of ['03', '27', '28']) await capturarTerminal(browser, modulo);
    await Promise.all([esperar(jsf), esperar(war)]);
    const page = await browser.newPage();
    const resposta = await page.goto(jsf);
    assert.equal(resposta.status(), 200);
    await page.getByRole('heading', { name: 'Cadastro de clientes' }).waitFor();
    for (const mensagem of ['Cliente cadastrado.', 'Este e-mail já foi cadastrado.']) {
      await page.getByLabel('Nome', { exact: true }).fill('Cliente de Teste');
      await page.getByLabel('E-mail', { exact: true }).fill('teste@example.test');
      await page.getByRole('button', { name: 'Cadastrar' }).click();
      await page.getByText(mensagem, { exact: true }).waitFor();
    }
    await page.goto(jsf);
    assert.equal(await page.getByRole('cell', { name: 'teste@example.test', exact: true }).count(), 1);
    await page.screenshot({ path: 'evidencias/38-jsf.png', fullPage: true });
    console.log('PASS M38 cadastro, leitura após recarregar e validação de e-mail duplicado');

    const deploy = await page.goto(war);
    assert.equal(deploy.status(), 200);
    await page.locator('h1').waitFor();
    await page.screenshot({ path: 'evidencias/39-tomcat.png', fullPage: true });
    console.log('PASS M39 WAR publicado no Tomcat, HTTP 200');
  } finally {
    await browser.close();
  }
}

main().catch(error => { console.error(error); process.exitCode = 1; });
