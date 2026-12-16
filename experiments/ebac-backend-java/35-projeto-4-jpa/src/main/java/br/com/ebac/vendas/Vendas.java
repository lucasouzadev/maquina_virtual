package br.com.ebac.vendas;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import java.util.Map;
import java.util.TreeMap;

public class Vendas {
    private final EntityManagerFactory banco;

    public Vendas(EntityManagerFactory banco) {
        this.banco = banco;
    }

    public long registrar(long clienteId, Map<Long, Integer> quantidades) {
        if (quantidades.isEmpty()) {
            throw new IllegalArgumentException("Inclua pelo menos um produto");
        }

        try (var sessao = banco.createEntityManager()) {
            var transacao = sessao.getTransaction();
            transacao.begin();
            try {
                Cliente cliente = sessao.find(Cliente.class, clienteId);
                if (cliente == null) {
                    throw new IllegalArgumentException("Cliente não encontrado");
                }

                Venda venda = new Venda(cliente);
                for (var item : new TreeMap<>(quantidades).entrySet()) {
                    Produto produto = sessao.find(Produto.class, item.getKey(), LockModeType.PESSIMISTIC_WRITE);
                    if (produto == null) {
                        throw new IllegalArgumentException("Produto não encontrado");
                    }
                    produto.baixarEstoque(item.getValue());
                    venda.adicionar(produto, item.getValue());
                }

                sessao.persist(venda);
                transacao.commit();
                return venda.getId();
            } catch (RuntimeException erro) {
                if (transacao.isActive()) {
                    transacao.rollback();
                }
                throw erro;
            }
        }
    }
}
