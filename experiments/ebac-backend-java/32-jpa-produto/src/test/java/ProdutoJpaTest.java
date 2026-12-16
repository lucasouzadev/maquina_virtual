import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProdutoJpaTest {
    @Test
    void criaTabelaEPersisteAsTresPropriedades() {
        try (var banco = abrirBanco(); var sessao = banco.createEntityManager()) {
            var produto = new Produto("Caderno", new BigDecimal("19.90"));
            var transacao = sessao.getTransaction();
            transacao.begin();
            sessao.persist(produto);
            sessao.flush();
            long id = produto.getId();
            sessao.clear();
            Produto salvo = sessao.find(Produto.class, id);
            assertEquals(id, salvo.getId());
            assertEquals("Caderno", salvo.getNome());
            assertEquals(new BigDecimal("19.90"), salvo.getPreco());
            transacao.rollback();
        }
    }

    private static EntityManagerFactory abrirBanco() {
        String url = System.getenv("DB_URL");
        if (url != null) {
            return Persistence.createEntityManagerFactory("modulo32", Map.of(
                    "jakarta.persistence.jdbc.url", url,
                    "jakarta.persistence.jdbc.user", System.getenv().getOrDefault("DB_USER", "postgres"),
                    "jakarta.persistence.jdbc.password", System.getenv().getOrDefault("DB_PASSWORD", ""),
                    "hibernate.hbm2ddl.auto", "update"));
        }
        return Persistence.createEntityManagerFactory("modulo32", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:modulo32",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.hbm2ddl.auto", "create-drop"));
    }
}
