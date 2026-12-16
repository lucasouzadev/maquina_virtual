package br.com.ebac.modulo24;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class ClienteServiceTest {
 private ClienteService service;
 @BeforeEach void iniciar(){service=new ClienteServiceImpl(new ClienteDAOEmMemoria());}
 @Test void salvaBuscaAtualizaEExclui(){service.salvar(new Cliente("1","Ana","ana@example.test"));assertEquals("Ana",service.buscar("1").orElseThrow().nome());assertTrue(service.atualizar(new Cliente("1","Ana Lima","ana@example.test")));assertEquals("Ana Lima",service.buscar("1").orElseThrow().nome());assertTrue(service.excluir("1"));assertTrue(service.buscar("1").isEmpty());}
 @Test void atualizarInexistenteRetornaFalso(){assertFalse(service.atualizar(new Cliente("x","Ninguém","x@example.test")));}
}
