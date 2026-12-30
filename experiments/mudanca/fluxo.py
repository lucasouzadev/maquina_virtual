#!/usr/bin/env python3
"""Fluxo do protótipo num navegador de celular, via WebDriver (W3C), sem dependências."""
import json, os, subprocess, sys, time, urllib.request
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


def criar_caixa():
    tocar(t("nova-caixa"))
    digitar(t("comodo"), "Escritório")
    digitar(t("limite"), "4")
    foto("nova-caixa-com-teclado")
    time.sleep(2)  # o teclado termina de abrir antes do toque
    js("""window.__ev=[];for(const n of ['pointerdown','pointerup','click','submit','invalid'])
      addEventListener(n,e=>__ev.push([n,(e.target.id||e.target.dataset?.testid||e.target.tagName),
      Math.round(e.clientY||0),Math.round(visualViewport.height)].join(':')),true)""")
    tocar(t("criar-caixa"))
    time.sleep(2)
    if js("return location.hash") != "#caixa-3":
        # Não esconde a falha: o 2º toque só serve para saber se o 1º se perdeu.
        print("DIAG 1o toque sem efeito; eventos:", js("return __ev"))
        foto("apos-primeiro-toque")
        tocar(t("criar-caixa"))
        time.sleep(2)
        print("DIAG após 2o toque:", js("return location.hash"), js("return __ev"))
        raise RuntimeError("o 1º toque em Criar e encher não criou a caixa")
    confere(texto(t("titulo-caixa")), "Caixa 3")


def item_simples():
    tocar(t("add-item"))
    foto("folha-de-item")
    tocar('[data-exemplo="tesoura"]')
    confere(wd("GET", achar(t("nome-item")) + "/property/value"), "Tesoura")
    tocar(t("salvar-item"))
    confere(texto(t("item")), "Tesoura")
    confere(texto(t("lotacao")), "Começada")


def item_complexo():
    tocar(t("add-item"))
    tocar('[data-exemplo="cabos"]')
    confere(texto(t("aviso")), "Não reconheci")
    foto("nao-reconheceu")
    tocar(t("salvar-item"))
    time.sleep(0.5)
    confere(str(js("return document.querySelectorAll('[data-testid=item]').length")), "2")
    confere(texto(t("lotacao")), "Pela metade")
    foto("caixa-com-itens")
    tocar('[data-status="Fechada"]')
    time.sleep(0.5)
    confere(str(js("return document.querySelectorAll('[data-testid=lotacao]').length")), "0")


def buscar():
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
    tocar(t("fechar-busca"))
    achar(t("caixa"))
    confere(str(js("return document.documentElement.scrollWidth > innerWidth")), "False")
    foto("inicio")
    tocar(f'{t("comodo-card")}[data-filtro="escritorio"]')
    time.sleep(0.5)
    confere(str(js("return document.querySelectorAll('[data-testid=caixa]').length")), "1")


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
    passos = [inicio, criar_caixa, item_simples, item_complexo, buscar, persiste, inicio_e_comodos]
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
