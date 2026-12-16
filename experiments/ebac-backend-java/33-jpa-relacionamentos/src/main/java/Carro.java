import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Carro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelo;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @OneToOne(optional = false, cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false, unique = true)
    private DocumentoCarro documento;

    @ManyToMany
    @JoinTable(name = "carro_acessorio",
            joinColumns = @JoinColumn(name = "carro_id"),
            inverseJoinColumns = @JoinColumn(name = "acessorio_id"))
    private Set<Acessorio> acessorios = new HashSet<>();

    protected Carro() {}

    public Carro(String modelo, Marca marca, DocumentoCarro documento) {
        this.modelo = modelo;
        this.marca = marca;
        this.documento = documento;
    }

    public void adicionarAcessorio(Acessorio acessorio) {
        acessorios.add(acessorio);
    }

    public Long getId() { return id; }
    public String getModelo() { return modelo; }
    public Marca getMarca() { return marca; }
    public DocumentoCarro getDocumento() { return documento; }
    public Set<Acessorio> getAcessorios() { return Set.copyOf(acessorios); }
}
