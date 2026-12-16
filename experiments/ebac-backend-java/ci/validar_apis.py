import json
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


def consultar(porta, caminho, metodo="GET", corpo=None, tipo="application/json"):
    headers = {"Content-Type": tipo} if corpo is not None else {}
    dados = corpo.encode() if corpo is not None else None
    req = Request(f"http://127.0.0.1:{porta}/{caminho}", data=dados, headers=headers, method=metodo)
    try:
        with urlopen(req, timeout=5) as resposta:
            return resposta.status, resposta.read().decode()
    except HTTPError as erro:
        return erro.code, erro.read().decode()


def conferir(resposta, status, trecho=""):
    codigo, corpo = resposta
    assert codigo == status and trecho in corpo, (codigo, corpo)


for porta, rota in [(18440, "produtos"), (18441, "clientes"), (18442, "produtos")]:
    for tentativa in range(60):
        try:
            if consultar(porta, rota)[0] == 200:
                break
        except URLError:
            pass
        time.sleep(1)
    else:
        raise RuntimeError(f"{porta} não respondeu")

conferir(consultar(18440, "produtos", "POST", "Caderno", "text/plain"), 200, "Caderno")
conferir(consultar(18440, "produtos", "POST", "Caneta", "text/plain"), 200, "Caneta")
conferir(consultar(18440, "produtos/1", "DELETE"), 200)
conferir(consultar(18440, "produtos", "POST", "Livro", "text/plain"), 200, "Livro")
conferir(consultar(18440, "produtos", "GET"), 200, '"3":"Livro"')
conferir(consultar(18440, "produtos/99", "PUT", "Novo", "text/plain"), 404)
print("PASS M40 criar, listar, excluir, ID após exclusão e 404")

conferir(consultar(18441, "clientes", "POST", json.dumps({"nome": "Ana", "email": "ana@example.test"})), 201, "Ana")
conferir(consultar(18441, "clientes/1", "PUT", json.dumps({"nome": "Bia", "email": "bia@example.test"})), 200, "Bia")
conferir(consultar(18441, "clientes/1"), 200, "Bia")
conferir(consultar(18441, "clientes?nome=Bia"), 200, "Bia")
conferir(consultar(18441, "clientes/99"), 404)
conferir(consultar(18441, "clientes", "POST", json.dumps({"nome": "Ana", "email": "inválido"})), 400)

conferir(consultar(18442, "produtos", "POST", json.dumps({"nome": "Caneta", "preco": 2.5})), 201, "Caneta")
conferir(consultar(18442, "produtos/1", "PUT", json.dumps({"nome": "Livro", "preco": 20})), 200, "Livro")
conferir(consultar(18442, "produtos/1"), 200, "Livro")
conferir(consultar(18442, "produtos?nome=Livro"), 200, "Livro")
conferir(consultar(18442, "produtos/99"), 404)
conferir(consultar(18442, "produtos", "POST", json.dumps({"nome": "Caneta", "preco": -1})), 400)
print("PASS M42 cadastro, alteração, busca por ID/nome, 400 e 404 nos dois serviços")
