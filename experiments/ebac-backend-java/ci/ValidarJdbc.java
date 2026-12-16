import br.com.ebac.modulo29.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class ValidarJdbc {
    public static void main(String[] args) throws Exception {
        try (var connection = Conexao.abrir();
                var statement = connection.createStatement()) {
            for (String sql : Files.readString(Path.of(args[0])).split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }

        var clientes = new ClienteDAO();
        var ana = clientes.cadastrar(new Cliente("Ana", "ana@example.test"));
        var anaAtualizada = new Cliente(ana.id(), "Ana Lima", "ana.lima@example.test");
        exigir(clientes.atualizar(anaAtualizada), "Cliente atualizado");
        exigir(clientes.buscar(ana.id()).orElseThrow().equals(anaAtualizada), "Cliente localizado por ID");
        exigir(clientes.buscarTodos().equals(List.of(anaAtualizada)), "Clientes listados");
        exigir(clientes.excluir(ana.id()) && clientes.buscar(ana.id()).isEmpty()
                && clientes.buscarTodos().isEmpty(), "Cliente excluido");

        IProdutoDAO produtos = new ProdutoDAO();
        var livro = produtos.cadastrar(new Produto("Livro", new BigDecimal("18.90")));
        var livroAtualizado = new Produto(livro.id(), "Livro de Java", new BigDecimal("21.90"));
        exigir(produtos.atualizar(livroAtualizado), "Produto atualizado");
        exigir(produtos.buscar(livro.id()).orElseThrow().equals(livroAtualizado), "Produto localizado por ID");
        exigir(produtos.buscarTodos().equals(List.of(livroAtualizado)), "Produtos listados");
        exigir(produtos.excluir(livro.id()) && produtos.buscar(livro.id()).isEmpty()
                && produtos.buscarTodos().isEmpty(), "Produto excluido");

        System.out.println("PASS CRUD de Cliente e Produto com JDBC e PostgreSQL 16");
    }

    private static void exigir(boolean condicao, String etapa) {
        if (!condicao) {
            throw new AssertionError(etapa);
        }
    }
}
