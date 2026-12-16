package br.com.ebac.modulo25;
public class ClienteDAO extends BaseDAO<Cliente> {
    public ClienteDAO(GenericDAO dao){super(dao);}
    @Override public Class<Cliente> getTipoClasse(){return Cliente.class;}
    @Override public void atualizarDados(Cliente existente,Cliente atualizado){existente.setNome(atualizado.getNome());existente.setEndereco(atualizado.getEndereco());}
}
