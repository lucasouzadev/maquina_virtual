package br.com.ebac.multibanco;

import br.com.ebac.multibanco.clientes.Cliente;
import br.com.ebac.multibanco.clientes.Clientes;
import br.com.ebac.multibanco.pedidos.Pedido;
import br.com.ebac.multibanco.pedidos.Pedidos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = "jdbc:postgresql:.*")
@EnabledIfEnvironmentVariable(named = "MONGO_URI", matches = "mongodb(\\+srv)?://.*")
class PersistenciaTest {
    @Autowired
    private Clientes clientes;

    @Autowired
    private Pedidos pedidos;

    @Test
    void salvaClienteRelacionalEPedidoComItensEmDocumento() {
        var cliente = clientes.save(new Cliente("Cliente de teste"));
        try {
            var itens = List.of(new Pedido.Item("Caderno", 2));
            var pedido = pedidos.save(new Pedido(null, cliente.getId(), itens));
            assertNotNull(pedido.id());
            try {
                assertEquals(cliente.getNome(), clientes.findById(cliente.getId()).orElseThrow().getNome());
                var documento = pedidos.findById(pedido.id()).orElseThrow();
                assertEquals(cliente.getId().longValue(), documento.clienteId());
                assertEquals(itens, documento.itens());
            } finally {
                pedidos.deleteById(pedido.id());
            }
        } finally {
            clientes.deleteById(cliente.getId());
        }
    }
}
