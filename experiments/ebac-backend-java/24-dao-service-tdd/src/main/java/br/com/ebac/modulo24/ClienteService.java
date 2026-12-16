package br.com.ebac.modulo24;
import java.util.*;
public interface ClienteService {Cliente salvar(Cliente cliente);Optional<Cliente> buscar(String cpf);boolean excluir(String cpf);boolean atualizar(Cliente cliente);}
