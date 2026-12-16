package br.com.ebac.cadastro;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class ClienteService {
    @Inject
    ClienteRepositorio repositorio;

    public void cadastrar(String nome, String email) {
        if (nome == null || nome.isBlank() || nome.strip().length() > 120) {
            throw new IllegalArgumentException("Informe um nome de até 120 caracteres.");
        }
        if (email == null || email.strip().length() > 180
                || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        try {
            repositorio.salvar(new Cliente(nome.strip(), email.strip().toLowerCase(Locale.ROOT)));
        } catch (RuntimeException erro) {
            for (Throwable causa = erro; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new IllegalArgumentException("Este e-mail já foi cadastrado.", erro);
                }
            }
            throw erro;
        }
    }

    public List<Cliente> listar() {
        return repositorio.listar();
    }
}
