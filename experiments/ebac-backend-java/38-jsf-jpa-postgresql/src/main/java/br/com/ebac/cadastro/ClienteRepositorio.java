package br.com.ebac.cadastro;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ClienteRepositorio {
    private EntityManagerFactory banco;

    @PostConstruct
    void conectar() {
        banco = Persistence.createEntityManagerFactory("cadastro", Map.of(
                "jakarta.persistence.jdbc.url", System.getenv().getOrDefault(
                        "DB_URL", "jdbc:postgresql://localhost:5432/ebac_jsf"),
                "jakarta.persistence.jdbc.user", System.getenv().getOrDefault("DB_USER", "postgres"),
                "jakarta.persistence.jdbc.password", System.getenv().getOrDefault("DB_PASSWORD", ""),
                "hibernate.hbm2ddl.auto", "update"
        ));
    }

    void salvar(Cliente cliente) {
        try (var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            try {
                sessao.persist(cliente);
                transacao.commit();
            } catch (RuntimeException erro) {
                if (transacao.isActive()) {
                    transacao.rollback();
                }
                throw erro;
            }
        }
    }

    List<Cliente> listar() {
        try (var sessao = banco.createEntityManager()) {
            return sessao.createQuery("select c from Cliente c order by c.nome, c.id", Cliente.class)
                    .getResultList();
        }
    }

    @PreDestroy
    void desconectar() {
        if (banco != null) {
            banco.close();
        }
    }
}
