#!/usr/bin/env python3
"""Fluxo do protótipo num navegador de celular, via WebDriver (W3C), sem dependências."""
import json, os, re, subprocess, sys, time, urllib.request
from pathlib import Path

plataforma, driver = sys.argv[1], sys.argv[2].rstrip("/")
caps = json.loads(os.environ["WD_CAPS"])
url = os.environ.get("APP_URL", "http://localhost:8000/index.html")
lab = os.environ.get("LAB_ROOT")
# Fora do LAB_OUTPUT: as capturas sobrevivem mesmo quando um passo falha.
destino = Path(lab) / "artifacts" / "mudanca" / plataforma if lab else None
EL = "element-6066-11e4-a52e-4f735466cecf"


def wd(metodo, caminho, corpo=None):
    dados = json.dumps(corpo).encode() if corpo is not None else None
    req = urllib.request.Request(driver + caminho, data=dados, method=metodo,
                                 headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=240) as r:
            return json.load(r)["value"]
    except urllib.error.HTTPError as e:
        raise RuntimeError(json.load(e)["value"].get("message", str(e)).split("\n")[0]) from None


def js(codigo):
    return wd("POST", s + "/execute/sync", {"script": codigo, "args": []})


def achar(css, espera=10):
    fim = time.time() + espera
    while True:
        for e in wd("POST", s + "/elements", {"using": "css selector", "value": css}):
            if wd("GET", f"{s}/element/{e[EL]}/displayed"):
                return f"{s}/element/{e[EL]}"
        if time.time() > fim:
            raise RuntimeError(f"não apareceu: {css}")
        time.sleep(0.3)


def t(testid):
    return f'[data-testid="{testid}"]'


def tocar(css):
    el = achar(css)
    # Só rola se outra coisa cobre o alvo (barra fixa). Rolar com o teclado aberto
    # desalinha o toque do driver e ele cai fora do botão.
    wd("POST", s + "/execute/sync", {"script": """const e=arguments[0],r=e.getBoundingClientRect(),
        p=document.elementFromPoint(r.x+r.width/2,r.y+r.height/2);
        if(!p||(p!==e&&!e.contains(p)))e.scrollIntoView({block:'center'})""",
        "args": [{EL: el.rsplit("/", 1)[1]}]})
    wd("POST", el + "/click", {})


def toque_de_dedo(rotulo):
    """Android: toque do sistema (adb) no botão visível, como um dedo, com o teclado aberto."""
    time.sleep(2)
    foto("antes-do-toque-de-dedo")
    for _ in range(5):
        subprocess.run(["adb", "shell", "uiautomator", "dump", "/data/local/tmp/ui.xml"], capture_output=True)
        xml = subprocess.run(["adb", "shell", "cat", "/data/local/tmp/ui.xml"], capture_output=True, text=True).stdout
        for no in re.findall(r"<node [^>]*>", xml):
            if f'text="{rotulo}"' in no or f'content-desc="{rotulo}"' in no:
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", re.search(r'bounds="([^"]+)"', no)[1]))
                if y2 - y1 < 20:  # recortado: o botão está atrás do teclado
                    print(f"ACHADO: o teclado cobre o botão {rotulo}; fechando o teclado antes de tocar")
                    foto("teclado-cobre-botao")
                    subprocess.run(["adb", "shell", "input", "keyevent", "4"], check=True)
                    break
                print("toque de dedo em", rotulo, (x1, y1, x2, y2))
                subprocess.run(["adb", "shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2)], check=True)
                time.sleep(2)
                return
        time.sleep(2)
    raise RuntimeError(f"BLOCKED: o Android não expôs o botão {rotulo} para o toque")


def enviar(testid):
    """Botão que se toca logo depois de digitar."""
    if plataforma == "android" and lab:
        toque_de_dedo(texto(t(testid)).strip() or wd("GET", achar(t(testid)) + "/attribute/aria-label"))
    else:
        tocar(t(testid))


def digitar(css, texto):
    wd("POST", achar(css) + "/value", {"text": texto})


def texto(css):
    return wd("GET", achar(css) + "/text")


def confere(obtido, esperado):
    if esperado not in obtido:
        raise RuntimeError(f'esperado "{esperado}", veio "{obtido}"')


def foto(estado):
    if not destino:
        return
    time.sleep(1)
    subprocess.run([sys.executable, f"{lab}/scripts/lab.py", "capture", plataforma, "mudanca", estado,
                    "--output", str(destino)], check=False)


def inicio():
    wd("POST", s + "/url", {"url": url})
    achar(t("nova-caixa"), 60)
    achar(t("caixa"))
    foto("inicio-exemplo")


def valor(testid):
    return wd("GET", achar(t(testid)) + "/property/value")


def contar(testid):
    return str(js(f"return document.querySelectorAll('[data-testid={testid}]').length"))


def capturar(exemplo):
    tocar(f'[data-exemplo="{exemplo}"]')
    tocar(t("disparo"))
    achar(t("nome-item"))


def criar_caixa():
    tocar(t("nova-caixa"))
    digitar(t("comodo"), "Escritório")
    foto("nova-caixa-com-teclado")
    enviar("continuar")
    digitar(t("limite"), "4")
    enviar("criar-caixa")
    confere(texto(t("contador")), "0 de 4")
    foto("camera")


def item_simples():
    capturar("tesoura")
    confere(valor("nome-item"), "Tesoura")
    tocar(t("nome-item"))  # abre o teclado, como quem vai corrigir o nome
    foto("registro-do-item")
    enviar("salvar-item")
    confere(texto(t("contador")), "1 de 4")


def item_complexo():
    capturar("cabos")
    confere(texto(t("aviso")), "Não reconheci")
    foto("nao-reconheceu")
    tocar(t("nome-item"))
    enviar("salvar-item")
    confere(texto(t("contador")), "2 de 4")


def encerrar_caixa():
    tocar(t("pronto"))
    confere(texto(t("titulo-caixa")), "Caixa 3")
    confere(contar("item"), "2")
    confere(texto(t("lotacao")), "Pela metade")
    foto("caixa-com-itens")
    tocar(t("avancar"))
    confere(texto(t("situacao")), "Fechada")
    confere(contar("lotacao"), "0")


def buscar():
    tocar(t("voltar-caixa"))
    tocar(t("buscar"))
    digitar(t("campo-busca"), "tesoura")
    time.sleep(0.5)
    confere(js("return [...document.querySelectorAll('[data-testid=resultado]')].map(e=>e.innerText).join(' ')"),
            "Escritório")
    foto("busca")


def persiste():
    wd("POST", s + "/refresh", {})
    digitar(t("campo-busca"), "tesoura")
    time.sleep(0.5)
    confere(js("return document.querySelector('#res').innerText"), "Escritório")


def inicio_e_comodos():
    enviar("fechar-busca")
    achar(t("caixa"))
    confere(str(js("return document.documentElement.scrollWidth > innerWidth")), "False")
    foto("inicio")
    tocar(f'{t("comodo-card")}[data-filtro="escritorio"]')
    time.sleep(0.5)
    confere(contar("caixa"), "1")


def diagnostico():
    try:
        print("DIAG", js("""const b=document.querySelector('[data-testid=criar-caixa]'),r=b&&b.getBoundingClientRect();
          return JSON.stringify({hash:location.hash,vh:innerHeight,vv:visualViewport.height,
          campos:[...document.querySelectorAll('input')].map(i=>i.id+'='+i.value),
          botao:r&&[r.x,r.y,r.width,r.height],noPonto:r&&(document.elementFromPoint(r.x+r.width/2,r.y+r.height/2)||{}).outerHTML?.slice(0,80),
          tela:document.querySelector('#tela')?.innerText.slice(0,200)})"""))
        print("DIAG console", wd("POST", s + "/se/log", {"type": "browser"}))
    except Exception as e:
        print("DIAG indisponível:", e)


def abrir_sessao():
    for tentativa in range(1, 9):
        try:
            return wd("POST", "/session", {"capabilities": {"alwaysMatch": caps}})
        except RuntimeError as erro:
            print(f"sessão, tentativa {tentativa}: {erro}")
            if tentativa == 8:
                raise
            time.sleep(15)


sessao = abrir_sessao()
s = "/session/" + sessao["sessionId"]
falhas = 0
try:
    print("Navegador:", sessao["capabilities"].get("browserName"), sessao["capabilities"].get("browserVersion"))
    passos = [inicio, criar_caixa, item_simples, item_complexo, encerrar_caixa, buscar, persiste, inicio_e_comodos]
    for i, passo in enumerate(passos):
        try:
            passo()
            print("PASS", passo.__name__)
        except Exception as erro:
            falhas = 1
            print("FAIL", passo.__name__, erro)
            diagnostico()
            foto(f"falha-{passo.__name__.replace('_', '-')}")
            for resto in passos[i + 1:]:
                print("NOT RUN", resto.__name__)
            break
    print("NOT RUN camera (foto real exige aparelho físico)")
finally:
    wd("DELETE", s)
sys.exit(falhas)
