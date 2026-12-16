package br.com.ebac.modulo25;
import java.util.Objects;
public class ClienteService {
    private final ClienteDAO dao;
    public ClienteService(ClienteDAO dao){this.dao=Objects.requireNonNull(dao);}
    public Cliente buscarPorCpf(String cpf){return dao.consultar(cpf);}
    public boolean cadastrar(Cliente cliente){return dao.cadastrar(cliente);}
    public boolean atualizar(Cliente cliente){return dao.alterar(cliente);}
    public boolean excluir(String cpf){return dao.excluir(cpf);}
}
