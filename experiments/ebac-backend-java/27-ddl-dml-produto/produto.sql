BEGIN;

CREATE TEMP TABLE produto (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    preco NUMERIC(10,2) NOT NULL CHECK (preco >= 0)
);
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_schema = (SELECT nspname FROM pg_namespace WHERE oid = pg_my_temp_schema())
  AND table_name = 'produto'
ORDER BY ordinal_position;

ALTER TABLE pg_temp.produto ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_schema = (SELECT nspname FROM pg_namespace WHERE oid = pg_my_temp_schema())
  AND table_name = 'produto'
ORDER BY ordinal_position;

INSERT INTO pg_temp.produto (nome, preco) VALUES ('Caderno', 19.90) RETURNING *;
UPDATE pg_temp.produto SET preco = 21.50 WHERE nome = 'Caderno' RETURNING *;
DELETE FROM pg_temp.produto WHERE nome = 'Caderno' RETURNING *;
SELECT COUNT(*) AS linhas_restantes FROM pg_temp.produto;

DROP TABLE pg_temp.produto;
SELECT to_regclass('pg_temp.produto') IS NULL AS tabela_removida;

COMMIT;
