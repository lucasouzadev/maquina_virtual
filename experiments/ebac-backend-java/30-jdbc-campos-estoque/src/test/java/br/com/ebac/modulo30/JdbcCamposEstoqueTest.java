package br.com.ebac.modulo30;
import org.junit.jupiter.api.*;
import java.sql.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class JdbcCamposEstoqueTest {
 private final String schema = "teste_m30_" + UUID.randomUUID().toString().replace("-", "");
 private final String url = System.getenv().getOrDefault("DB_URL", "jdbc:h2:mem:" + schema + ";DB_CLOSE_DELAY=-1");
 private final boolean h2 = url.startsWith("jdbc:h2:");
 private final String usuario = h2 ? "sa" : System.getenv().getOrDefault("DB_USER", "postgres");
 private final String senha = h2 ? "" : System.getenv().getOrDefault("DB_PASSWORD", "");
 private boolean schemaCriado;
 private ClienteDAO clientes;private ProdutoDAO produtos;private EstoqueDAO estoque;
 private VendaDAO vendas;
 @BeforeEach
 void preparar() throws Exception {
    try (var conexao = DriverManager.getConnection(url, usuario, senha);
         var comando = conexao.createStatement();
         var recurso = getClass().getResourceAsStream("/schema.sql")) {
        assertNotNull(recurso);
        comando.execute("CREATE SCHEMA \"" + schema + "\"");
        schemaCriado = true;
        conexao.setSchema(schema);
        String sql = new String(recurso.readAllBytes(), StandardCharsets.UTF_8);
        for (String instrucao : sql.split(";")) {
            if (!instrucao.isBlank()) {
                comando.execute(instrucao);
            }
        }
    }
    clientes = new ClienteDAO(this::conectar);
    produtos = new ProdutoDAO(this::conectar);
    estoque = new EstoqueDAO(this::conectar);
    vendas = new VendaDAO(this::conectar);
 }

 @AfterEach
 void limpar() throws SQLException {
    if (schemaCriado) {
        try (var conexao = DriverManager.getConnection(url, usuario, senha);
             var comando = conexao.createStatement()) {
            comando.execute("DROP SCHEMA \"" + schema + "\" CASCADE");
            if (h2) {
                comando.execute("SET DB_CLOSE_DELAY 0");
            }
        }
    }
 }

 private Connection conectar() throws SQLException {
    var conexao = DriverManager.getConnection(url, usuario, senha);
    try {
        conexao.setSchema(schema);
        return conexao;
    } catch (SQLException erro) {
        try {
            conexao.close();
        } catch (SQLException fechamento) {
            erro.addSuppressed(fechamento);
        }
        throw erro;
    }
 }
 @Test void telefoneDeClientePersisteEmInsertEUpdate(){var salvo=clientes.cadastrar(new Cliente("Ana","ana@example.test","11911112222"));assertEquals("11911112222",clientes.buscar(salvo.id()).orElseThrow().telefone());assertTrue(clientes.atualizar(new Cliente(salvo.id(),"Ana","ana@example.test","11933334444")));assertEquals("11933334444",clientes.buscar(salvo.id()).orElseThrow().telefone());}
 @Test void descricaoDeProdutoPersisteNoBanco(){var salvo=produtos.cadastrar(new Produto("Livro",new BigDecimal("20.00"),"Edição inicial"),3);assertEquals("Edição inicial",produtos.buscar(salvo.id()).orElseThrow().descricao());assertTrue(produtos.atualizar(new Produto(salvo.id(),"Livro",new BigDecimal("22.00"),"Edição revisada")));assertEquals("Edição revisada",produtos.buscar(salvo.id()).orElseThrow().descricao());}
 @Test void entradaInicialEBaixaMantemSaldoNaoNegativo(){var p=produtos.cadastrar(new Produto("Caneta",new BigDecimal("2.00"),"Azul"),5);assertEquals(5,estoque.consultar(p.id()));assertTrue(estoque.baixar(p.id(),3));assertEquals(2,estoque.consultar(p.id()));assertFalse(estoque.baixar(p.id(),3));assertEquals(2,estoque.consultar(p.id()));}

 @Test
 void vendaGuardaPrecoEBaixaEstoqueEmUmaTransacao() throws SQLException {
    var cliente = clientes.cadastrar(new Cliente("Ana", "ana@example.test", "11911112222"));
    var produto = produtos.cadastrar(new Produto("Caderno", new BigDecimal("19.90"), "Azul"), 4);
    estoque.registrarEntrada(produto.id(), 1);
    long venda = vendas.registrar(cliente.id(), Map.of(produto.id(), 2));
    produtos.atualizar(new Produto(produto.id(), produto.nome(), new BigDecimal("21.90"), produto.descricao()));
    assertEquals(3, estoque.consultar(produto.id()));
    try (var conexao = conectar();
         var comando = conexao.prepareStatement("""
                 SELECT v.cliente_id, i.quantidade, i.preco_unitario
                 FROM venda v JOIN item_venda i ON i.venda_id=v.id WHERE v.id=?
                 """)) {
        comando.setLong(1, venda);
        try (var resultado = comando.executeQuery()) {
            assertTrue(resultado.next());
            assertEquals(cliente.id().longValue(), resultado.getLong("cliente_id"));
            assertEquals(2, resultado.getInt("quantidade"));
            assertEquals(new BigDecimal("19.90"), resultado.getBigDecimal("preco_unitario"));
            assertFalse(resultado.next());
        }
    }
 }

 @Test
 void falhaEmUmItemReverteTodaAVenda() throws SQLException {
    var cliente = clientes.cadastrar(new Cliente("Ana", "ana@example.test", "11911112222"));
    var caderno = produtos.cadastrar(new Produto("Caderno", new BigDecimal("19.90"), "Azul"), 5);
    var caneta = produtos.cadastrar(new Produto("Caneta", new BigDecimal("2.00"), "Preta"), 1);
    assertThrows(IllegalArgumentException.class,
            () -> vendas.registrar(cliente.id(), Map.of(caderno.id(), 2, caneta.id(), 2)));
    assertEquals(5, estoque.consultar(caderno.id()));
    assertEquals(1, estoque.consultar(caneta.id()));
    try (var conexao = conectar(); var comando = conexao.createStatement();
         var resultado = comando.executeQuery("SELECT COUNT(*) FROM venda")) {
        assertTrue(resultado.next());
        assertEquals(0, resultado.getInt(1));
    }
 }
}
