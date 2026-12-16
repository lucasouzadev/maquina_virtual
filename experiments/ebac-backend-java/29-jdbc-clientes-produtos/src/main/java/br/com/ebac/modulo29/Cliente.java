package br.com.ebac.modulo29;
public record Cliente(Long id,String nome,String email) { public Cliente { if(nome==null||nome.isBlank()||email==null||email.isBlank()) throw new IllegalArgumentException("Nome e e-mail obrigatórios"); } public Cliente(String nome,String email){this(null,nome,email);} }
