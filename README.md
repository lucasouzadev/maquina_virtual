# Máquina Virtual

Laboratório de protótipos para iOS, Android, macOS e Windows. A `main` contém a infraestrutura, a documentação e o teste de funcionamento do laboratório. Cada ideia vive na branch descartável `experiment/<ideia>`, com código em `experiments/<ideia>/` e dependências próprias. Os agentes podem rodar o app, capturar a tela e devolver o PNG no chat com o dispositivo, a versão do sistema e o commit testado.

## Onde cada app roda

| Alvo | Ambiente de execução | Exemplos de stack |
| --- | --- | --- |
| iOS e iPadOS | Xcode Simulator em macOS | SwiftUI, React Native/Expo, Capacitor |
| Android | Android Emulator com aceleração | Kotlin/Compose, React Native/Expo, Capacitor |
| macOS | Janela de app em sessão gráfica do macOS | SwiftUI, AppKit, React Native macOS, Electron, Tauri |
| Windows | Janela de app em sessão gráfica do Windows | WinUI, WPF, React Native Windows, Electron, Tauri |

O Capacitor oferece execução nativa em iOS e Android. A versão web pode ser testada no navegador. Para executar o mesmo front em uma janela desktop no macOS ou Windows, o experimento escolhe um empacotador desktop.

## Primeiro teste

Em **Actions → Device Lab → Run workflow**, escolha `smoke` e a plataforma. O smoke instala ou abre uma tela nativa mínima e gera `inicio.png` e `inicio.json` por plataforma. Mudanças na infraestrutura disparam o smoke em PRs. Um push de `experiment/<ideia>` testa os alvos daquela ideia. A branch pode ser apagada ao encerrar o teste.

Em um host com as ferramentas da plataforma, use Python 3.10+ para checar as CLIs e capturar um estado já aberto. No Windows, substitua `python3` por `python`.

```sh
python3 scripts/lab.py doctor
python3 scripts/lab.py capture android smoke inicio --target emulator-5554
```

O workflow guarda as capturas por 14 dias. Para ver os comandos de download, abrir um novo experimento e integrar a sessão de um agente, consulte o [guia do laboratório](docs/laboratorio.md). As [referências de interação](docs/referencias.md) reúnem Bencho, os projetos do rit3zh e o Agent Kit.
