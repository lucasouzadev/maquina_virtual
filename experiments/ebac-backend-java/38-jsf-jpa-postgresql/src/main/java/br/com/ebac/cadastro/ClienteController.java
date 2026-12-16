package br.com.ebac.cadastro;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class ClienteController {
    @Inject
    ClienteService servico;

    private String nome;
    private String email;
    private List<Cliente> clientes;

    public void cadastrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        try {
            servico.cadastrar(nome, email);
            nome = "";
            email = "";
            clientes = null;
            contexto.addMessage(null, new FacesMessage("Cliente cadastrado."));
        } catch (IllegalArgumentException erro) {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, erro.getMessage(), null));
        }
    }

    public List<Cliente> getClientes() {
        if (clientes == null) {
            clientes = servico.listar();
        }
        return clientes;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
