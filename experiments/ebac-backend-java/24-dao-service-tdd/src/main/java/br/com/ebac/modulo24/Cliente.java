package br.com.ebac.modulo24;
public record Cliente(String cpf,String nome,String email) {public Cliente{if(cpf==null||cpf.isBlank()||nome==null||nome.isBlank())throw new IllegalArgumentException("CPF e nome são obrigatórios");}}
