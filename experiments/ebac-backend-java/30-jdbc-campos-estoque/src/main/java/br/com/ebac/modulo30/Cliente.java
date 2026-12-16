package br.com.ebac.modulo30;
public record Cliente(Long id,String nome,String email,String telefone) {public Cliente{if(nome==null||nome.isBlank()||email==null||email.isBlank())throw new IllegalArgumentException("Nome e e-mail obrigatórios");}public Cliente(String nome,String email,String telefone){this(null,nome,email,telefone);}}
