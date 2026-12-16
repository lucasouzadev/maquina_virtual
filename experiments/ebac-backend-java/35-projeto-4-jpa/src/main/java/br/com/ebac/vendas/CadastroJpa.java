package br.com.ebac.vendas;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class CadastroJpa<T> {
    private final EntityManagerFactory banco;
    private final Class<T> tipo;
    private final Function<T, Long> obterId;
    private final BiConsumer<T, T> aplicarDados;

    private CadastroJpa(EntityManagerFactory banco, Class<T> tipo, Function<T, Long> obterId,
            BiConsumer<T, T> aplicarDados) {
        this.banco = banco;
        this.tipo = tipo;
        this.obterId = obterId;
        this.aplicarDados = aplicarDados;
    }

    public static CadastroJpa<Cliente> clientes(EntityManagerFactory banco) {
        return new CadastroJpa<>(banco, Cliente.class, Cliente::getId,
                (atual, dados) -> atual.atualizarDados(dados.getNome(), dados.getEmail()));
    }

    public static CadastroJpa<Produto> produtos(EntityManagerFactory banco) {
        return new CadastroJpa<>(banco, Produto.class, Produto::getId,
                (atual, dados) -> atual.atualizarDados(dados.getNome(), dados.getPreco()));
    }

    public T cadastrar(T entidade) {
        return transacionar(banco, sessao -> {
            sessao.persist(entidade);
            return entidade;
        });
    }

    public T atualizar(T entidade) {
        Long id = obterId.apply(entidade);
        if (id == null) {
            throw new IllegalArgumentException("ID obrigatório");
        }
        return transacionar(banco, sessao -> {
            T atual = sessao.find(tipo, id, LockModeType.PESSIMISTIC_WRITE);
            if (atual == null) {
                throw new IllegalArgumentException("Cadastro não encontrado");
            }
            aplicarDados.accept(atual, entidade);
            return atual;
        });
    }

    public Optional<T> buscar(long id) {
        try (var sessao = banco.createEntityManager()) {
            return Optional.ofNullable(sessao.find(tipo, id));
        }
    }

    public List<T> buscarTodos() {
        try (var sessao = banco.createEntityManager()) {
            var criterios = sessao.getCriteriaBuilder().createQuery(tipo);
            return sessao.createQuery(criterios.select(criterios.from(tipo))).getResultList();
        }
    }

    public boolean excluir(long id) {
        return transacionar(banco, sessao -> {
            var entidade = sessao.find(tipo, id);
            if (entidade == null) {
                return false;
            }
            sessao.remove(entidade);
            return true;
        });
    }

    static <R> R transacionar(EntityManagerFactory banco, Function<EntityManager, R> operacao) {
        try (var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            try {
                R resultado = operacao.apply(sessao);
                transacao.commit();
                return resultado;
            } catch (RuntimeException erro) {
                if (transacao.isActive()) {
                    try {
                        transacao.rollback();
                    } catch (RuntimeException rollback) {
                        erro.addSuppressed(rollback);
                    }
                }
                throw erro;
            }
        }
    }
}
