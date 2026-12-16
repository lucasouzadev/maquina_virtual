package br.com.ebac.modulo29;
import java.math.BigDecimal;
public record Produto(Long id,String nome,BigDecimal preco) { public Produto { if(nome==null||nome.isBlank()||preco==null||preco.signum()<0) throw new IllegalArgumentException("Produto inválido"); } public Produto(String nome,BigDecimal preco){this(null,nome,preco);} }
