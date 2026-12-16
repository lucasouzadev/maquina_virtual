package br.com.ebac.multibanco.pedidos;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface Pedidos extends MongoRepository<Pedido, String> {}
