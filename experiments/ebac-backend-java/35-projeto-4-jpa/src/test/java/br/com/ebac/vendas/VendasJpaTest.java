package br.com.ebac.vendas;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VendasJpaTest {
    @Test
    void registraVendaComTotalEBaixaDeEstoque() {
        try (var banco = abrirBanco()) {
            Dados dados = cadastrar(banco);
            long vendaId = new Vendas(banco).registrar(dados.cliente(), Map.of(dados.produto(), 2));
            try (var sessao = banco.createEntityManager()) {
                var venda = sessao.find(Venda.class, vendaId);
                var produto = sessao.find(Produto.class, dados.produto());
                assertEquals(dados.cliente(), venda.getCliente().getId());
                assertEquals(1, venda.getItens().size());
                assertEquals(new BigDecimal("39.80"), venda.getTotal());
                assertEquals(3, produto.getEstoque());
                assertEquals(Venda.Status.CONCLUIDA, venda.getStatus());
            }
        }
    }

    @Test
    void cadastraAtualizaConsultaListaEExcluiEntidadesViaJpa() {
        try (var banco = abrirBanco()) {
            var clientes = CadastroJpa.clientes(banco);
            var produtos = CadastroJpa.produtos(banco);
            var cliente = clientes.cadastrar(new Cliente("Ana", "cadastro-" + java.util.UUID.randomUUID() + "@example.test"));
            var produto = produtos.cadastrar(new Produto("Caderno", new BigDecimal("19.90"), 5));
            cliente.atualizarDados("Ana Lima", cliente.getEmail());
            produto.atualizarDados("Caderno revisado", new BigDecimal("21.90"));
            clientes.atualizar(cliente);
            produtos.atualizar(produto);
            assertEquals("Ana Lima", clientes.buscar(cliente.getId()).orElseThrow().getNome());
            assertEquals("Caderno revisado", produtos.buscar(produto.getId()).orElseThrow().getNome());
            assertTrue(clientes.buscarTodos().stream().anyMatch(x -> x.getId().equals(cliente.getId())));
            assertTrue(produtos.buscarTodos().stream().anyMatch(x -> x.getId().equals(produto.getId())));
            assertTrue(clientes.excluir(cliente.getId()));
            assertTrue(produtos.excluir(produto.getId()));
            assertTrue(clientes.buscar(cliente.getId()).isEmpty());
            assertTrue(produtos.buscar(produto.getId()).isEmpty());
        }
    }

    @Test
    void concluiOuCancelaVendaSemBaixarEstoqueDuasVezes() {
        try (var banco = abrirBanco()) {
            Dados dados = cadastrar(banco);
            var vendas = new Vendas(banco);
            var produtos = CadastroJpa.produtos(banco);
            long venda = vendas.iniciar(dados.cliente(), Map.of(dados.produto(), 2));
            var aberta = vendas.buscar(venda).orElseThrow();
            assertEquals(Venda.Status.INICIADA, aberta.getStatus());
            assertEquals(new BigDecimal("39.80"), aberta.getTotal());
            var cadastroAntesDaBaixa = produtos.buscar(dados.produto()).orElseThrow();
            assertEquals(5, cadastroAntesDaBaixa.getEstoque());

            vendas.finalizar(venda);
            assertEquals(Venda.Status.CONCLUIDA, vendas.buscar(venda).orElseThrow().getStatus());
            assertThrows(IllegalStateException.class, () -> vendas.finalizar(venda));
            cadastroAntesDaBaixa.atualizarDados("Caderno atualizado", new BigDecimal("20.90"));
            assertEquals(3, produtos.atualizar(cadastroAntesDaBaixa).getEstoque());

            long outra = vendas.iniciar(dados.cliente(), Map.of(dados.produto(), 1));
            vendas.cancelar(outra);
            assertEquals(Venda.Status.CANCELADA, vendas.buscar(outra).orElseThrow().getStatus());
            assertThrows(IllegalStateException.class, () -> vendas.finalizar(outra));
            assertEquals(3, produtos.buscar(dados.produto()).orElseThrow().getEstoque());
            assertTrue(vendas.buscar(Long.MAX_VALUE).isEmpty());
        }
    }

    @Test
    void finalizacaoComSaldoInsuficienteReverteBaixaERetomaVendaIniciada() {
        try (var banco = abrirBanco()) {
            Dados dados = cadastrar(banco);
            var vendas = new Vendas(banco);
            var produtos = CadastroJpa.produtos(banco);
            long id = vendas.iniciar(dados.cliente(), Map.of(dados.produto(), 2, dados.outroProduto(), 2));
            assertThrows(IllegalArgumentException.class, () -> vendas.finalizar(id));
            assertEquals(Venda.Status.INICIADA, vendas.buscar(id).orElseThrow().getStatus());
            assertEquals(5, produtos.buscar(dados.produto()).orElseThrow().getEstoque());
            assertEquals(1, produtos.buscar(dados.outroProduto()).orElseThrow().getEstoque());
        }
    }

    private Dados cadastrar(EntityManagerFactory banco) {
        try (var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            var cliente = new Cliente("Ana", "ana-" + java.util.UUID.randomUUID() + "@example.test");
            var produto = new Produto("Caderno", new BigDecimal("19.90"), 5);
            var outroProduto = new Produto("Caneta", new BigDecimal("2.50"), 1);
            sessao.persist(cliente);
            sessao.persist(produto);
            sessao.persist(outroProduto);
            transacao.commit();
            return new Dados(cliente.getId(), produto.getId(), outroProduto.getId());
        }
    }

    private record Dados(long cliente, long produto, long outroProduto) {}

    private static EntityManagerFactory abrirBanco() {
        String url = System.getenv("DB_URL");
        if (url != null) {
            return Persistence.createEntityManagerFactory("vendas", Map.of(
                    "jakarta.persistence.jdbc.url", url,
                    "jakarta.persistence.jdbc.user", System.getenv().getOrDefault("DB_USER", "postgres"),
                    "jakarta.persistence.jdbc.password", System.getenv().getOrDefault("DB_PASSWORD", ""),
                    "hibernate.hbm2ddl.auto", "update"));
        }
        return Persistence.createEntityManagerFactory("vendas", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:vendas",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.hbm2ddl.auto", "create-drop"));
    }
}
