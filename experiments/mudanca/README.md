# mudanca

Objetivo: validar o protótipo web do app de mudança (catalogar itens em caixas) em navegadores de celular simulados. Dados fictícios.

- Stack: `index.html` sem dependências; `fluxo.py` (Python 3, WebDriver W3C).
- Alvos: Safari no iOS Simulator (só abre e captura telas; sem automação de toque); Chrome no emulador Android API 35 (`chromedriver` da mesma versão).
- Executar: o push desta branch dispara o Device Lab; localmente, `python3 scripts/lab.py run <ios|android> mudanca`.
- Estados: início, nova caixa (teclado), folha de item, item não reconhecido, caixa com itens, busca.
- Fora do teste: câmera real, aparelho físico, app instalável.
