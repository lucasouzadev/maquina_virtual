package br.com.ebac.multibanco.clientes;

import org.springframework.data.jpa.repository.JpaRepository;

public interface Clientes extends JpaRepository<Cliente, Long> {}
