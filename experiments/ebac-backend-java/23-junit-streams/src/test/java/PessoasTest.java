import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PessoasTest {
    @Test
    void retornaSomenteAsMulheresNaOrdemDeEntrada() {
        var ana = new Pessoas.Pessoa("Ana", "F");
        var bia = new Pessoas.Pessoa("Bia", " Feminino ");
        var entrada = List.of(ana, new Pessoas.Pessoa("Caio", "M"), bia, new Pessoas.Pessoa("Leo", null));
        assertEquals(List.of(ana, bia), Pessoas.somenteMulheres(entrada));
    }
}
