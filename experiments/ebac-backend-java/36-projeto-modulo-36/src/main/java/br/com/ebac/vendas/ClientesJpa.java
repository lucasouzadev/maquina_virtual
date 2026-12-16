package br.com.ebac.vendas;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.function.Consumer;

public class ClientesJpa {
    private final EntityManagerFactory banco;

    public ClientesJpa(EntityManagerFactory banco) {
        this.banco = banco;
    }

    public Cliente cadastrar(String nome, String email) {
        var cliente = new Cliente(nome, email);
        gravar(sessao -> sessao.persist(cliente));
        return cliente;
    }

    public List<Cliente> listarPorEmail(String email) {
        try (var sessao = banco.createEntityManager()) {
            return sessao.createQuery("select c from Cliente c where c.email = :email", Cliente.class)
                    .setParameter("email", email)
                    .getResultList();
        }
    }

    public void excluirPorEmail(String email) {
        gravar(sessao -> sessao.createQuery("delete from Cliente c where c.email = :email")
                .setParameter("email", email)
                .executeUpdate());
    }

    private void gravar(Consumer<EntityManager> operacao) {
        try (var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            try {
                operacao.accept(sessao);
                transacao.commit();
            } catch (RuntimeException erro) {
                if (transacao.isActive()) {
                    transacao.rollback();
                }
                throw erro;
            }
        }
    }
}
