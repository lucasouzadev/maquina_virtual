package br.com.ebac.vendas;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private int estoque;

    protected Produto() {}

    public Produto(String nome, BigDecimal preco, int estoque) {
        if (estoque < 0) {
            throw new IllegalArgumentException("Estoque inválido");
        }
        atualizarDados(nome, preco);
        this.estoque = estoque;
    }

    public void atualizarDados(String nome, BigDecimal preco) {
        if (preco == null || preco.signum() < 0 || preco.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Preço inválido");
        }
        this.nome = nome;
        this.preco = preco.setScale(2);
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > estoque) {
            throw new IllegalArgumentException("Quantidade inválida ou estoque insuficiente");
        }
        estoque -= quantidade;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
    public int getEstoque() { return estoque; }
}
