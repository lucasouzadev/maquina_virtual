package br.com.ebac.vendas;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venda")
public class Venda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private Instant realizadaEm;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.PERSIST)
    private List<ItemVenda> itens = new ArrayList<>();

    protected Venda() {}

    public Venda(Cliente cliente) {
        this.cliente = cliente;
        this.realizadaEm = Instant.now();
    }

    void adicionar(Produto produto, int quantidade) {
        itens.add(new ItemVenda(this, produto, quantidade, produto.getPreco()));
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public List<ItemVenda> getItens() { return List.copyOf(itens); }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemVenda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
