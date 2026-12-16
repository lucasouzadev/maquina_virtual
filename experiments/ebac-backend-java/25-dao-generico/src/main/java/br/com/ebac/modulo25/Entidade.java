package br.com.ebac.modulo25;
import java.util.Objects;
public abstract class Entidade {
    public Object getChave() {
        TipoChave anotacao = getClass().getAnnotation(TipoChave.class);
        if (anotacao == null || anotacao.value().isBlank()) {
            throw new TipoChaveNaoEncontradaException("@TipoChave ausente em " + getClass().getName());
        }
        try {
            var metodo = getClass().getMethod(anotacao.value());
            Object chave = metodo.invoke(this);
            if (chave == null) throw new TipoChaveNaoEncontradaException("A chave não pode ser nula: " + anotacao.value());
            return chave;
        } catch (TipoChaveNaoEncontradaException e) {
            throw e;
        } catch (ReflectiveOperationException e) {
            throw new TipoChaveNaoEncontradaException("Não foi possível ler a chave '" + anotacao.value() + "' em " + getClass().getName(), e);
        }
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(getChave(), ((Entidade)o).getChave());
    }
    @Override public int hashCode() { return Objects.hash(getClass(), getChave()); }
}
