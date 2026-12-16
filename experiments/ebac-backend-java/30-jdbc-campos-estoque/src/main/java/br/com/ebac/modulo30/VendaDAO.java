package br.com.ebac.modulo30;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class VendaDAO {
    private final ConexaoFactory conexoes;

    public VendaDAO() {
        this(Conexao::abrir);
    }

    public VendaDAO(ConexaoFactory conexoes) {
        this.conexoes = Objects.requireNonNull(conexoes);
    }

    public long registrar(long clienteId, Map<Long, Integer> quantidades) {
        if (quantidades.isEmpty()) {
            throw new IllegalArgumentException("Inclua pelo menos um produto");
        }
        try (var conexao = conexoes.abrir()) {
            conexao.setAutoCommit(false);
            try {
                long vendaId = inserirVenda(conexao, clienteId);
                for (var item : new TreeMap<>(quantidades).entrySet()) {
                    if (!EstoqueDAO.baixar(conexao, item.getKey(), item.getValue())) {
                        throw new IllegalArgumentException("Produto inexistente ou estoque insuficiente");
                    }
                    inserirItem(conexao, vendaId, item.getKey(), item.getValue());
                }
                conexao.commit();
                return vendaId;
            } catch (SQLException | RuntimeException erro) {
                try {
                    conexao.rollback();
                } catch (SQLException rollback) {
                    erro.addSuppressed(rollback);
                }
                throw erro;
            }
        } catch (SQLException erro) {
            throw new IllegalStateException("Registrar venda falhou", erro);
        }
    }

    private long inserirVenda(Connection conexao, long clienteId) throws SQLException {
        try (var comando = conexao.prepareStatement(
                "INSERT INTO venda(cliente_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            comando.setLong(1, clienteId);
            comando.executeUpdate();
            try (var ids = comando.getGeneratedKeys()) {
                if (!ids.next()) {
                    throw new SQLException("ID da venda não retornado");
                }
                return ids.getLong(1);
            }
        }
    }

    private void inserirItem(Connection conexao, long vendaId, long produtoId, int quantidade)
            throws SQLException {
        try (var comando = conexao.prepareStatement("""
                INSERT INTO item_venda(venda_id, produto_id, quantidade, preco_unitario)
                SELECT ?, id, ?, preco FROM produto WHERE id = ?
                """)) {
            comando.setLong(1, vendaId);
            comando.setInt(2, quantidade);
            comando.setLong(3, produtoId);
            if (comando.executeUpdate() != 1) {
                throw new SQLException("Produto não encontrado ao registrar o item");
            }
        }
    }
}
