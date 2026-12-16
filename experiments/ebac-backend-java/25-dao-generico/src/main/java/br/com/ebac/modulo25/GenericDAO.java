package br.com.ebac.modulo25;
import java.util.*;
/** Armazenamento didático em memória, particionado por classe e chave. */
public class GenericDAO {
    private final Map<Class<?>, Map<Object, Entidade>> dados;
    public GenericDAO(){dados=new HashMap<>();dados.put(Cliente.class,new LinkedHashMap<>());dados.put(Produto.class,new LinkedHashMap<>());}
    private Map<Object,Entidade> tabela(Class<?> classe){Map<Object,Entidade> tabela=dados.get(classe);if(tabela==null)throw new IllegalArgumentException("Classe não registrada: "+classe.getName());return tabela;}
    public <T extends Entidade> boolean cadastrar(T entidade){Objects.requireNonNull(entidade);var tabela=tabela(entidade.getClass());Object chave=entidade.getChave();if(tabela.containsKey(chave))return false;tabela.put(chave,entidade);return true;}
    @SuppressWarnings("unchecked") public <T extends Entidade> T consultar(Class<T> classe,Object chave){return (T)tabela(classe).get(chave);}
    public <T extends Entidade> boolean alterar(Class<T> classe,T entidade){Objects.requireNonNull(entidade);var tabela=tabela(classe);Object chave=entidade.getChave();if(!tabela.containsKey(chave))return false;tabela.put(chave,entidade);return true;}
    public <T extends Entidade> boolean excluir(Class<T> classe,Object chave){return tabela(classe).remove(chave)!=null;}
    @SuppressWarnings("unchecked") public <T extends Entidade> List<T> consultarTodos(Class<T> classe){return tabela(classe).values().stream().map(e->(T)e).toList();}
}
