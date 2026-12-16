import jakarta.persistence.*;

@Entity
@Table(name = "documento_carro")
public class DocumentoCarro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String placa;

    protected DocumentoCarro() {}

    public DocumentoCarro(String placa) {
        this.placa = placa;
    }

    public String getPlaca() {
        return placa;
    }
}
