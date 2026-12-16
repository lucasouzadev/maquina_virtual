package br.com.ebac.modulo25;
import java.util.Objects;
public class ProdutoService {
    private final ProdutoDAO dao;
    public ProdutoService(ProdutoDAO dao){this.dao=Objects.requireNonNull(dao);}
    public Produto buscarPorCodigo(String codigo){return dao.consultar(codigo);}
    public boolean cadastrar(Produto produto){return dao.cadastrar(produto);}
    public boolean atualizar(Produto produto){return dao.alterar(produto);}
    public boolean excluir(String codigo){return dao.excluir(codigo);}
}
