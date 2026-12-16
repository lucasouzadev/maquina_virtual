import java.util.List;

public class Pessoas {
    public record Pessoa(String nome, String sexo) {}

    public static List<Pessoa> somenteMulheres(List<Pessoa> entrada) {
        return entrada.stream()
                .filter(pessoa -> pessoa.sexo() != null)
                .filter(pessoa -> {
                    String sexo = pessoa.sexo().strip();
                    return sexo.equalsIgnoreCase("F") || sexo.equalsIgnoreCase("Feminino");
                })
                .toList();
    }
}
