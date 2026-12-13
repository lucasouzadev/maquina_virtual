# Trabalhando neste repositório

- Abra uma branch `experiment/<slug>` a partir da `main` para cada ideia e coloque o código em `experiments/<slug>/`. A `main` recebe apenas mudanças do laboratório. O push da branch executa o experimento no Device Lab sem PR. Anote stack, versões, comandos de execução, dispositivos e estados a verificar no README do experimento.
- Leia [o guia do laboratório](docs/laboratorio.md) antes de prometer execução. Descubra quais simuladores ou desktops estão acessíveis com `scripts/lab.py doctor`. Se o host da sessão não servir, use o workflow Device Lab para o mesmo commit.
- Execute o app com dados fictícios. Rode primeiro um smoke que abre a tela principal. Se o experimento tiver fluxos móveis, valide os percursos relevantes com Maestro e verifique também teclado, áreas seguras, gesto de voltar, tema e acessibilidade conforme a alteração.
- Para comprovar uma interface, navegue até o estado pedido e capture um PNG com `scripts/lab.py capture`. Abra a captura antes de entregar. Use rótulos de estado como `lista-vazia-escuro` ou `editor-com-teclado`. Um resultado de navegador deve vir identificado como navegador.
- Traga a imagem para o chat quando houver suporte a anexos ou prévia. Inclua plataforma, dispositivo, estado e link para o run ou o arquivo. Marque cada alvo como aprovado, falhou, bloqueado ou não executado conforme a evidência.
- O repositório é público. Use perfis e dados sintéticos nas execuções e nas capturas. Mantenha segredos, dados pessoais, builds e capturas locais fora do Git.
- Se o Agent Kit estiver disponível, use seus fluxos de sessão, QA nativo, E2E, CI e handoff. Anote no handoff o commit, o run, a evidência e o próximo passo para retomar em outro agente.
