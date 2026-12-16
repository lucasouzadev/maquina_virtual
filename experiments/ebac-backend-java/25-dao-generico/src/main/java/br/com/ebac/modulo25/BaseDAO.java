package br.com.ebac.modulo25;
import java.util.*;
public abstract class BaseDAO<T extends Entidade> {
    protected final GenericDAO dao;
    protected BaseDAO(GenericDAO dao){this.dao=Objects.requireNonNull(dao);}
    public abstract Class<T> getTipoClasse();
    public abstract void atualizarDados(T existente,T atualizado);
    public boolean cadastrar(T entidade){return dao.cadastrar(entidade);}
    public T consultar(Object chave){return dao.consultar(getTipoClasse(),chave);}
    public boolean excluir(Object chave){return dao.excluir(getTipoClasse(),chave);}
    public List<T> consultarTodos(){return dao.consultarTodos(getTipoClasse());}
    public boolean alterar(T entidade){T existente=consultar(entidade.getChave());if(existente==null)return false;atualizarDados(existente,entidade);return dao.alterar(getTipoClasse(),existente);}
}
