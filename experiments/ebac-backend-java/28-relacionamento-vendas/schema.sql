BEGIN;

CREATE TEMP TABLE cliente (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(120) NOT NULL
) ON COMMIT DROP;

CREATE TEMP TABLE produto (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    preco NUMERIC(10,2) NOT NULL CHECK (preco >= 0)
) ON COMMIT DROP;

CREATE TEMP TABLE venda (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES cliente(id),
    realizada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ON COMMIT DROP;

CREATE TEMP TABLE item_venda (
    venda_id BIGINT REFERENCES venda(id),
    produto_id BIGINT REFERENCES produto(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10,2) NOT NULL CHECK (preco_unitario >= 0),
    PRIMARY KEY (venda_id, produto_id)
) ON COMMIT DROP;

WITH nova_cliente AS (
    INSERT INTO cliente (nome) VALUES ('Ana') RETURNING id
), caixa AS (
    INSERT INTO produto (nome, preco) VALUES ('Livro', 50.00), ('Caderno', 19.90)
    RETURNING id, preco, nome
), nova_venda AS (
    INSERT INTO venda (cliente_id) SELECT id FROM nova_cliente RETURNING id
)
INSERT INTO item_venda (venda_id, produto_id, quantidade, preco_unitario)
SELECT nova_venda.id, caixa.id, CASE WHEN caixa.nome = 'Livro' THEN 2 ELSE 1 END, caixa.preco
FROM nova_venda CROSS JOIN caixa;

SELECT v.id AS venda, c.nome AS cliente, p.nome AS produto,
       i.quantidade, i.preco_unitario, i.quantidade * i.preco_unitario AS subtotal
FROM venda v
JOIN cliente c ON c.id = v.cliente_id
JOIN item_venda i ON i.venda_id = v.id
JOIN produto p ON p.id = i.produto_id
ORDER BY v.id, p.nome;

SELECT v.id AS venda, c.nome AS cliente, SUM(i.quantidade * i.preco_unitario) AS total
FROM venda v
JOIN cliente c ON c.id = v.cliente_id
JOIN item_venda i ON i.venda_id = v.id
GROUP BY v.id, c.nome
ORDER BY v.id;

COMMIT;
