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
            }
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
