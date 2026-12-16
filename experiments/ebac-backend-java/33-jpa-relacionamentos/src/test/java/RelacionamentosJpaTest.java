import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RelacionamentosJpaTest {
    @Test
    void persisteMarcaEAcessorioCompartilhadosEDocumentosIndividuais() {
        try (var banco = abrirBanco(); var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            var marca = new Marca("Fiat");
            var gps = new Acessorio("GPS");
            sessao.persist(marca);
            sessao.persist(gps);

            var argo = new Carro("Argo", marca, new DocumentoCarro("ABC1D23"));
            var mobi = new Carro("Mobi", marca, new DocumentoCarro("DEF4G56"));
            argo.adicionarAcessorio(gps);
            mobi.adicionarAcessorio(gps);
            sessao.persist(argo);
            sessao.persist(mobi);
            sessao.flush();
            sessao.clear();

            Carro primeiro = sessao.find(Carro.class, argo.getId());
            Carro segundo = sessao.find(Carro.class, mobi.getId());
            assertEquals("Fiat", primeiro.getMarca().getNome());
            assertEquals(primeiro.getMarca(), segundo.getMarca());
            assertEquals("ABC1D23", primeiro.getDocumento().getPlaca());
            assertEquals("DEF4G56", segundo.getDocumento().getPlaca());
            assertEquals(primeiro.getAcessorios(), segundo.getAcessorios());
            assertEquals("GPS", primeiro.getAcessorios().iterator().next().getNome());
            transacao.rollback();
        }
    }

    private static EntityManagerFactory abrirBanco() {
        String url = System.getenv("DB_URL");
        if (url != null) {
            return Persistence.createEntityManagerFactory("modulo33", Map.of(
                    "jakarta.persistence.jdbc.url", url,
                    "jakarta.persistence.jdbc.user", System.getenv().getOrDefault("DB_USER", "postgres"),
                    "jakarta.persistence.jdbc.password", System.getenv().getOrDefault("DB_PASSWORD", ""),
                    "hibernate.hbm2ddl.auto", "update"));
        }
        return Persistence.createEntityManagerFactory("modulo33", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:modulo33",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.hbm2ddl.auto", "create-drop"));
    }
}
