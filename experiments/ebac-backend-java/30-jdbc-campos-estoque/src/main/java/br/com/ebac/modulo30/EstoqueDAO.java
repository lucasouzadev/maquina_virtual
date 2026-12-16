package br.com.ebac.modulo30;
import java.sql.*;import java.util.Objects;
public class EstoqueDAO {
 private final ConexaoFactory conexoes;public EstoqueDAO(){this(Conexao::abrir);}public EstoqueDAO(ConexaoFactory conexoes){this.conexoes=Objects.requireNonNull(conexoes);}
 public void registrarEntrada(long produtoId, int quantidade) {
    if (quantidade <= 0) {
        throw new IllegalArgumentException("A entrada deve ser positiva");
    }
    try (var conexao = conexoes.abrir();
         var comando = conexao.prepareStatement("UPDATE estoque SET quantidade=quantidade+? WHERE produto_id=?")) {
        comando.setInt(1, quantidade);
        comando.setLong(2, produtoId);
        if (comando.executeUpdate() == 0) {
            try (var inserir = conexao.prepareStatement("INSERT INTO estoque(produto_id,quantidade) VALUES (?,?)")) {
                inserir.setLong(1, produtoId);
                inserir.setInt(2, quantidade);
                inserir.executeUpdate();
            } catch (SQLException erro) {
                if (!"23505".equals(erro.getSQLState()) || comando.executeUpdate() != 1) {
                    throw erro;
                }
            }
        }
    } catch (SQLException erro) {
        throw new IllegalStateException("Registrar entrada falhou", erro);
    }
 }

 public boolean baixar(long produtoId, int quantidade) {
    try (var conexao = conexoes.abrir()) {
        return baixar(conexao, produtoId, quantidade);
    } catch (SQLException erro) {
        throw new IllegalStateException("Baixar estoque falhou", erro);
    }
 }

 static boolean baixar(Connection conexao, long produtoId, int quantidade) throws SQLException {
    if (quantidade <= 0) {
        throw new IllegalArgumentException("A baixa deve ser positiva");
    }
    try (var comando = conexao.prepareStatement(
            "UPDATE estoque SET quantidade=quantidade-? WHERE produto_id=? AND quantidade>=?")) {
        comando.setInt(1, quantidade);
        comando.setLong(2, produtoId);
        comando.setInt(3, quantidade);
        return comando.executeUpdate() == 1;
    }
 }
 public int consultar(long produtoId){try(Connection c=conexoes.abrir();PreparedStatement p=c.prepareStatement("SELECT quantidade FROM estoque WHERE produto_id=?")){p.setLong(1,produtoId);try(ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}}catch(SQLException e){throw new IllegalStateException("Consultar estoque falhou",e);}}
}
