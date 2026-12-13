# Guia do laboratório

## Começar uma ideia

1. Crie `experiment/<slug>` a partir de `origin/main`. Dentro da branch, crie `experiments/<slug>/README.md` com o objetivo, estados de teste, stack, versões e comandos de execução. Use letras minúsculas, números e hífens no slug. O nome `smoke` pertence ao teste do laboratório.
2. Inicialize a stack dentro dessa pasta. Versione o lockfile ou wrapper da stack. Para SwiftUI documente o scheme e o bundle ID. Para Kotlin/Compose documente o módulo Gradle e o application ID.
3. Para React Native/Expo, instale as dependências com o lockfile e execute `npx expo run:ios` ou `npx expo run:android`. Use um development build quando a ideia exigir módulos nativos. Se o app depender do Metro em CI, mantenha o bundler ativo no adaptador ou gere uma build de QA com o bundle incluso.
4. Para Capacitor, gere o bundle web e execute `npx cap sync <plataforma>` antes de `npx cap run <plataforma>`. Confirme que o `webDir` aponta para a pasta de saída do build.
5. Para macOS e Windows, documente o comando que abre a janela, o processo esperado e a forma de detectar quando a interface está pronta.

[Build local do Expo](https://docs.expo.dev/guides/local-app-development/) · [Fluxo do Capacitor](https://capacitorjs.com/docs/basics/workflow)

## Executar e capturar localmente

| Alvo | Preparar | Capturar a partir da raiz |
| --- | --- | --- |
| iOS | Instale Xcode e um runtime iOS. Use `python3 scripts/lab.py boot-ios` ou passe `--target <UDID>` para escolher, por exemplo, um iPad já criado no Xcode. Instale e abra seu app no simulador. | `python3 scripts/lab.py capture ios minha-ideia inicio --target <UDID>` |
| Android | Instale o SDK e crie um AVD no Android Studio. Inicie o emulador, abra seu app e confira o serial em `adb devices -l`. | `python3 scripts/lab.py capture android minha-ideia inicio --target emulator-5554` |
| macOS | Abra o app em uma sessão gráfica e dê acesso à gravação de tela à ferramenta que executa o comando. Obtenha o ID de janela pelo app (por exemplo, `NSWindow.windowNumber`) ou por uma ferramenta de automação do host. | `python3 scripts/lab.py capture macos minha-ideia inicio --target <WINDOW_ID>` |
| Windows | Abra a janela na sessão gráfica e informe o PID da janela principal. O shell usado para a captura precisa conseguir acessar essa janela. | `python scripts/lab.py capture windows minha-ideia inicio --target <PID>` |

No iOS e Android, o alvo pode ser omitido quando há exatamente um simulador ou dispositivo disponível. Use `LAB_IOS_UDID` ou `LAB_ANDROID_SERIAL` para fixar um alvo em automações. Os PNGs e seus JSONs ficam em `artifacts/<ideia>/<plataforma>/`.

Para gestos e transições, grave uma reprodução curta quando fizer diferença na revisão. No iOS, use `xcrun simctl io <UDID> recordVideo captura.mp4` e finalize com Ctrl+C. No Android, use `adb -s <SERIAL> shell screenrecord --time-limit 15 /sdcard/lab.mp4` e baixe o vídeo com `adb -s <SERIAL> pull /sdcard/lab.mp4`. Quando som ou vibração for critério de aceitação, registre o estado do som separadamente e valide a sensação do háptico em aparelho físico.

[Comandos do Simulator](https://developer.apple.com/library/archive/documentation/IDEs/Conceptual/iOS_Simulator_Guide/InteractingwiththeiOSSimulator/InteractingwiththeiOSSimulator.html) · [Documentação do ADB](https://developer.android.com/tools/adb)

## Automatizar um experimento

Crie `experiments/<slug>/ci/ios.sh`, `android.sh`, `macos.sh` ou `windows.ps1` para cada alvo que a ideia suporta. O laboratório executa o adaptador com o diretório do experimento como diretório de trabalho.

- O runner `xcode-27` do iOS já fornece `LAB_IOS_UDID` e espera a inicialização do Simulator. O runner Android inicia um Pixel 6 virtual com API 35 e disponibiliza o emulador via ADB.
- O adaptador instala as dependências específicas do experimento, compila, abre o app e aguarda a tela alvo. Pode dirigir gestos via Maestro (iOS/Android) ou automação própria do desktop antes de chamar a captura.
- Chame `python3 "$LAB_ROOT/scripts/lab.py" capture android "$LAB_EXPERIMENT" inicio` no adaptador Android. Ajuste plataforma, alvo e estado nos demais. A captura herda `LAB_OUTPUT` e grava o PNG e o JSON no mesmo diretório temporário. O comando `run` valida somente as capturas produzidas naquela execução antes de publicá-las.
- Para o desktop, abra apenas a janela do protótipo na VM do GitHub. Se as permissões ou a sessão gráfica impedirem a prova, rode a captura em um host interativo confiável e traga o PNG dessa sessão. Uma captura em branco ou de outra janela invalida a evidência.
- Os exemplos em [fixtures/smoke/ci](../fixtures/smoke/ci) usam UIKit, Android SDK, AppKit e WinForms. Cada ideia pode usar outras dependências e testar somente os alvos para os quais tem adaptador.

A `main` recebe atualizações do laboratório. O Device Lab sinaliza um PR para a `main` que inclua arquivos de uma ideia. Para testar a ideia, publique os commits na branch do experimento. O push aciona os adaptadores daquele slug assim que existirem, e as capturas ficam no run da branch.

```sh
git fetch origin main
git switch -c experiment/minha-ideia origin/main
# Depois de gravar o código e o adaptador em um commit
git push -u origin HEAD
```

Quando encerrar o experimento, baixe as capturas que deseja guardar. A branch remota pode ser descartada com `git push origin --delete experiment/minha-ideia`.

Um agente com GitHub CLI autenticado pode disparar, acompanhar e baixar os PNGs do run selecionado. Use uma branch que já tenha o código e o adaptador no GitHub. Na primeira configuração, o workflow de acionamento manual precisa estar presente na branch padrão.

```sh
gh workflow run device-lab.yml --ref experiment/minha-ideia -f experiment=minha-ideia -f platform=android
gh run list --workflow device-lab.yml --branch experiment/minha-ideia
gh run watch <run-id> --exit-status
gh run download <run-id> -n minha-ideia-android -D artifacts/minha-ideia/android
```

Com integração GitHub no chat, o agente pode localizar o run pelo SHA, listar os artefatos e baixar o ZIP. Abra o PNG e confira o JSON da mesma captura. Anexe a imagem no chat ou use a prévia de arquivo da sessão. Indique o link do run quando não houver suporte à prévia. Para execução interativa passo a passo, use um host com a tela disponível ao agente. Cada job do GitHub é isolado e termina depois da execução.

## Validação visual

- Identifique plataforma, modelo ou SO, commit e estado exibido.
- Confira a imagem com o layout esperado. Para UI móvel, cubra telefone e tablet quando o produto tiver os dois layouts, além de tema e teclado quando relevantes.
- Para gestos, responsividade e fluxos críticos, registre o que foi realmente executado. Um smoke aprovado cobre abertura e captura. Uma prévia web cobre o navegador em que foi executada.
- Use dados fictícios e reveja a imagem antes de publicar. O repositório e os artefatos de teste devem ser tratados como públicos.
