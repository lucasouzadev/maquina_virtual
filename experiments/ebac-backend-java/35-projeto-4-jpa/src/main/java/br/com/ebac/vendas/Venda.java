package br.com.ebac.vendas;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venda")
public class Venda {
    public enum Status { INICIADA, CONCLUIDA, CANCELADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private Instant realizadaEm;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private Status status;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.PERSIST)
    private List<ItemVenda> itens = new ArrayList<>();

    protected Venda() {}

    public Venda(Cliente cliente) {
        this.cliente = cliente;
        this.realizadaEm = Instant.now();
        this.status = Status.INICIADA;
    }

    void adicionar(Produto produto, int quantidade) {
        exigirIniciada();
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva");
        }
        itens.add(new ItemVenda(this, produto, quantidade, produto.getPreco()));
    }

    void exigirIniciada() {
        if (getStatus() != Status.INICIADA) {
            throw new IllegalStateException("A venda já foi concluída ou cancelada");
        }
    }

    void concluir() {
        exigirIniciada();
        status = Status.CONCLUIDA;
    }

    void cancelar() {
        exigirIniciada();
        status = Status.CANCELADA;
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public List<ItemVenda> getItens() { return List.copyOf(itens); }

    public Status getStatus() {
        return status == null ? Status.CONCLUIDA : status;
    }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemVenda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
