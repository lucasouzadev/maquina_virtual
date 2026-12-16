package br.com.ebac.modulo25;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class ProjetoModulo25Test {
    private GenericDAO armazenamento; private ClienteDAO clienteDAO; private ProdutoDAO produtoDAO;
    @BeforeEach void configurar(){armazenamento=new GenericDAO();clienteDAO=new ClienteDAO(armazenamento);produtoDAO=new ProdutoDAO(armazenamento);}
    @Test void daosReaisConsultamPorChavesESeparamTipos(){clienteDAO.cadastrar(new Cliente("111","Ana","Rua A"));produtoDAO.cadastrar(new Produto("P1","Caneta",new BigDecimal("3.50")));assertEquals("Ana",clienteDAO.consultar("111").getNome());assertEquals("Caneta",produtoDAO.consultar("P1").getNome());assertNull(clienteDAO.consultar("P1"));}
    @Test void atualizaOsDadosSemTrocarAChave(){clienteDAO.cadastrar(new Cliente("111","Ana","Rua A"));assertTrue(clienteDAO.alterar(new Cliente("111","Ana Lima","Rua B")));assertEquals("Rua B",clienteDAO.consultar("111").getEndereco());assertFalse(clienteDAO.alterar(new Cliente("999","Ninguém","Rua")));}
    @Test void servicosDelegamConsultaEOperacoes(){var cs=new ClienteService(clienteDAO);var ps=new ProdutoService(produtoDAO);assertTrue(cs.cadastrar(new Cliente("222","Bia",null)));assertTrue(ps.cadastrar(new Produto("P2","Livro",BigDecimal.TEN)));assertEquals("Bia",cs.buscarPorCpf("222").getNome());assertEquals("Livro",ps.buscarPorCodigo("P2").getNome());}
    @Test void excluirRemoveRegistro(){produtoDAO.cadastrar(new Produto("P3","Lápis",BigDecimal.ONE));assertTrue(produtoDAO.excluir("P3"));assertNull(produtoDAO.consultar("P3"));}
    @Test void chaveSemAnotacaoGeraExcecao(){class SemAnotacao extends Entidade{};assertThrows(TipoChaveNaoEncontradaException.class,()->new SemAnotacao().getChave());}
}
