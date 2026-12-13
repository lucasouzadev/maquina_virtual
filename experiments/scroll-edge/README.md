# scroll-edge

Sonda sintética (UIKit puro) do efeito de borda suave do iOS 26 na borda inferior: onde o contêiner
`UIScrollEdgeElementContainerInteraction` precisa estar e o que precisa conter para o efeito aparecer e subir acima do conteúdo.

Variantes (argumento `-variant`): `fora`, `foraRise`, `foraRiseLabel`, `foraRiseGlass`, `dentro`, `dentroRise`, `vazio`, `reapontar`.
Stack: Swift, `swiftc` direto, sem Xcode project. Execução: `ci/ios.sh` no runner `xcode-27`. Dados fictícios.
