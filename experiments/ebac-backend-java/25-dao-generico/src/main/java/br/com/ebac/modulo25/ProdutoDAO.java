package br.com.ebac.modulo25;
public class ProdutoDAO extends BaseDAO<Produto> {
    public ProdutoDAO(GenericDAO dao){super(dao);}
    @Override public Class<Produto> getTipoClasse(){return Produto.class;}
    @Override public void atualizarDados(Produto existente,Produto atualizado){existente.setNome(atualizado.getNome());existente.setPreco(atualizado.getPreco());}
}
