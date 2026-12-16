package br.com.ebac.modulo29;
import java.util.*;
public interface DAO<T> { T cadastrar(T x); boolean atualizar(T x); Optional<T> buscar(long id); List<T> buscarTodos(); boolean excluir(long id); }
