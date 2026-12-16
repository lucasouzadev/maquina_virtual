package br.com.ebac.modulo25;
import java.util.Objects;
@TipoChave("getCpf")
public class Cliente extends Entidade {
    private String cpf;
    private String nome;
    private String endereco;
    public Cliente(String cpf, String nome, String endereco) { this.cpf=Objects.requireNonNull(cpf);this.nome=Objects.requireNonNull(nome);this.endereco=endereco; }
    public String getCpf(){return cpf;} public String getNome(){return nome;} public String getEndereco(){return endereco;}
    public void setNome(String nome){this.nome=Objects.requireNonNull(nome);} public void setEndereco(String endereco){this.endereco=endereco;}
}
