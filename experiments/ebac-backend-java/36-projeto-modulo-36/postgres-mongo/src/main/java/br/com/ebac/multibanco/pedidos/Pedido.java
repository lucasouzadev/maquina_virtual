package br.com.ebac.multibanco.pedidos;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("pedidos")
public record Pedido(@Id String id, long clienteId, List<Item> itens) {
    public Pedido {
        itens = List.copyOf(itens);
    }

    public record Item(String produto, int quantidade) {}
}
