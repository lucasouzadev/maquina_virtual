package br.com.ebac.vendas;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "DB_URL", matches = "jdbc:postgresql:.*")
@EnabledIfEnvironmentVariable(named = "DB2_URL", matches = "jdbc:postgresql:.*")
class BancosVendasTest {
    @Test
    void salvaEmDoisDatabasesPostgresIndependentes() {
        try (var principal = abrir("vendas", "DB_URL", "DB_USER", "DB_PASSWORD");
             var secundario = abrir("vendas-secundario", "DB2_URL", "DB_USER", "DB_PASSWORD")) {
            verificarIsolamento(List.of(new ClientesJpa(principal), new ClientesJpa(secundario)));
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = "jdbc:mysql:.*")
    void conectaDoisDatabasesPostgresEUmaBaseMySql() {
        try (var principal = abrir("vendas", "DB_URL", "DB_USER", "DB_PASSWORD");
             var secundario = abrir("vendas-secundario", "DB2_URL", "DB_USER", "DB_PASSWORD");
             var mysql = abrir("vendas-mysql", "MYSQL_URL", "MYSQL_USER", "MYSQL_PASSWORD")) {
            verificarIsolamento(List.of(new ClientesJpa(principal), new ClientesJpa(secundario),
                    new ClientesJpa(mysql)));
        }
    }

    private void verificarIsolamento(List<ClientesJpa> repositorios) {
        String email = "teste-" + UUID.randomUUID() + "@example.test";
        try {
            for (int i = 0; i < repositorios.size(); i++) {
                String nome = "Cliente da base " + (i + 1);
                repositorios.get(i).cadastrar(nome, email);
            }
            for (int i = 0; i < repositorios.size(); i++) {
                var clientes = repositorios.get(i).listarPorEmail(email);
                assertEquals(1, clientes.size());
                assertEquals("Cliente da base " + (i + 1), clientes.get(0).getNome());
            }
        } finally {
            for (var repositorio : repositorios) {
                repositorio.excluirPorEmail(email);
            }
        }
        for (var repositorio : repositorios) {
            assertTrue(repositorio.listarPorEmail(email).isEmpty());
        }
    }

    private EntityManagerFactory abrir(String unidade, String url, String usuario, String senha) {
        return Persistence.createEntityManagerFactory(unidade, Map.of(
                "jakarta.persistence.jdbc.url", System.getenv(url),
                "jakarta.persistence.jdbc.user", System.getenv().getOrDefault(usuario, "ebac"),
                "jakarta.persistence.jdbc.password", System.getenv().getOrDefault(senha, ""),
                "hibernate.hbm2ddl.auto", "update"));
    }
}
