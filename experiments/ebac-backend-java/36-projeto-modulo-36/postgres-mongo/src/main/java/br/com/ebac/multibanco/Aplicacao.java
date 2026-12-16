package br.com.ebac.multibanco;

import br.com.ebac.multibanco.clientes.Clientes;
import br.com.ebac.multibanco.pedidos.Pedidos;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackageClasses = Clientes.class)
@EnableMongoRepositories(basePackageClasses = Pedidos.class)
public class Aplicacao {}
