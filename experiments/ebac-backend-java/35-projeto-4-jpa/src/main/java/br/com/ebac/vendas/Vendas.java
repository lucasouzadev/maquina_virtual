package br.com.ebac.vendas;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class Vendas {
    private final EntityManagerFactory banco;

    public Vendas(EntityManagerFactory banco) {
        this.banco = banco;
    }

    public long registrar(long clienteId, Map<Long, Integer> quantidades) {
        return CadastroJpa.transacionar(banco, sessao -> {
            var venda = criar(sessao, clienteId, quantidades);
            concluir(sessao, venda);
            return venda.getId();
        });
    }

    public long iniciar(long clienteId, Map<Long, Integer> quantidades) {
        return CadastroJpa.transacionar(banco, sessao -> criar(sessao, clienteId, quantidades).getId());
    }

    public void finalizar(long vendaId) {
        CadastroJpa.transacionar(banco, sessao -> {
            concluir(sessao, buscarParaAlteracao(sessao, vendaId));
            return null;
        });
    }

    public void cancelar(long vendaId) {
        CadastroJpa.transacionar(banco, sessao -> {
            buscarParaAlteracao(sessao, vendaId).cancelar();
            return null;
        });
    }

    public Optional<Venda> buscar(long vendaId) {
        try (var sessao = banco.createEntityManager()) {
            return sessao.createQuery("""
                    select distinct v from Venda v join fetch v.cliente
                    left join fetch v.itens where v.id = :id
                    """, Venda.class)
                    .setParameter("id", vendaId)
                    .getResultList()
                    .stream()
                    .findFirst();
        }
    }

    private Venda criar(EntityManager sessao, long clienteId, Map<Long, Integer> quantidades) {
        if (quantidades.isEmpty()) {
            throw new IllegalArgumentException("Inclua pelo menos um produto");
        }

        Cliente cliente = sessao.find(Cliente.class, clienteId);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado");
        }

        Venda venda = new Venda(cliente);
        for (var item : new TreeMap<>(quantidades).entrySet()) {
            Produto produto = sessao.find(Produto.class, item.getKey());
            if (produto == null) {
                throw new IllegalArgumentException("Produto não encontrado");
            }
            venda.adicionar(produto, item.getValue());
        }
        sessao.persist(venda);
        return venda;
    }

    private Venda buscarParaAlteracao(EntityManager sessao, long vendaId) {
        Venda venda = sessao.find(Venda.class, vendaId, LockModeType.PESSIMISTIC_WRITE);
        if (venda == null) {
            throw new IllegalArgumentException("Venda não encontrada");
        }
        return venda;
    }

    private void concluir(EntityManager sessao, Venda venda) {
        venda.exigirIniciada();
        var itens = venda.getItens().stream().sorted(Comparator.comparingLong(ItemVenda::getProdutoId)).toList();
        for (var item : itens) {
            Produto produto = item.getProduto();
            sessao.refresh(produto, LockModeType.PESSIMISTIC_WRITE);
            produto.baixarEstoque(item.getQuantidade());
        }
        venda.concluir();
    }
}
