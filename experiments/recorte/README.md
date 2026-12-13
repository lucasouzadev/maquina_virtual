# Recorte

Protótipo de uma galeria de estudos de interface. Os vídeos de referência mostram os fluxos de descoberta e discussão do Spotted in Prod. Recorte usa uma identidade visual própria, clipes interativos desenhados em CSS e um catálogo fictício.

- Explore clipes com reprodução, posição, botões e arraste horizontal. Alterne para a grade e filtre por tema.
- Busque aplicativos, pessoas e temas. Abra o estudo, veja o perfil de quem criou e siga pessoas na comunidade.
- Salve clipes, curta e comente. Edite o perfil e escolha apps favoritos. A aparência, os salvos e as mudanças locais ficam no armazenamento do WebView ou do navegador.
- Ajustes incluem temas claro, escuro e do sistema e a opção de rever a introdução.

## Executar

HTML, CSS e JavaScript compartilhados em `web/`. iOS roda o pacote local em WKWebView e Android usa WebView com os arquivos do APK. O catálogo funciona offline. Os clipes são cenas animadas, sem áudio. A conversa, o ranking e o perfil são locais, sem conta ou sincronização.

```sh
python3 -m http.server --directory web 8000
```

Abra http://localhost:8000. A partir da raiz do repositório, use `python3 scripts/lab.py run android recorte` com um emulador iniciado. Para iOS, exporte o UDID retornado por `python3 scripts/lab.py boot-ios` em `LAB_IOS_UDID` antes de `python3 scripts/lab.py run ios recorte`.

O push em `experiment/recorte` aciona os dois adaptadores. O Android usa API 35 e abre clipe, grade e salvos no WebView, com uma asserção da interface em cada estado. `RECORTE_RUN_MAESTRO=1` também executa o fluxo em Maestro 2.11.0 em um emulador conectado. No iOS, o app é aberto no Simulator nos estados de clipe, grade e conversa. Os PNGs e metadados ficam no run.
