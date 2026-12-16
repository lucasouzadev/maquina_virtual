package br.com.ebac.modulo24;
import java.util.*;
public class ClienteServiceImpl implements ClienteService {
 private final ClienteDAO dao;public ClienteServiceImpl(ClienteDAO dao){this.dao=Objects.requireNonNull(dao);}
 public Cliente salvar(Cliente c){return dao.salvar(c);}public Optional<Cliente> buscar(String cpf){return dao.buscar(cpf);}public boolean excluir(String cpf){return dao.excluir(cpf);}public boolean atualizar(Cliente c){return dao.atualizar(c);}
}
