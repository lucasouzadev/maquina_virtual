package br.com.ebac.modulo24;
import java.util.*;
public class ClienteDAOEmMemoria implements ClienteDAO {
 private final Map<String,Cliente> dados=new LinkedHashMap<>();
 public Cliente salvar(Cliente c){if(dados.putIfAbsent(c.cpf(),c)!=null)throw new IllegalArgumentException("CPF já cadastrado");return c;}
 public Optional<Cliente> buscar(String cpf){return Optional.ofNullable(dados.get(cpf));}
 public boolean excluir(String cpf){return dados.remove(cpf)!=null;}
 public boolean atualizar(Cliente c){if(!dados.containsKey(c.cpf()))return false;dados.put(c.cpf(),c);return true;}
}
