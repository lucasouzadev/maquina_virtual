package br.com.ebac.modulo25;
import java.math.BigDecimal;
import java.util.Objects;
@TipoChave("getCodigo")
public class Produto extends Entidade {
    private String codigo;
    private String nome;
    private BigDecimal preco;
    public Produto(String codigo,String nome,BigDecimal preco){this.codigo=Objects.requireNonNull(codigo);this.nome=Objects.requireNonNull(nome);setPreco(preco);}
    public String getCodigo(){return codigo;} public String getNome(){return nome;} public BigDecimal getPreco(){return preco;}
    public void setNome(String nome){this.nome=Objects.requireNonNull(nome);} public void setPreco(BigDecimal preco){if(preco==null||preco.signum()<0)throw new IllegalArgumentException("preço inválido");this.preco=preco;}
}
