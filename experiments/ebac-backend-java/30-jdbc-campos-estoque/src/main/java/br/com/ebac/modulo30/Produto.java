package br.com.ebac.modulo30;
import java.math.BigDecimal;
public record Produto(Long id,String nome,BigDecimal preco,String descricao) {public Produto{if(nome==null||nome.isBlank()||preco==null||preco.signum()<0)throw new IllegalArgumentException("Produto inválido");}public Produto(String nome,BigDecimal preco,String descricao){this(null,nome,preco,descricao);}}
