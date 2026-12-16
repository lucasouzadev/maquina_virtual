package br.com.ebac.cliente;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final AtomicLong sequencia = new AtomicLong();
    private final Map<Long, Cliente> registros = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody Entrada entrada) {
        validar(entrada);
        long id = sequencia.incrementAndGet();
        Cliente registro = new Cliente(id, entrada.nome().strip(), entrada.email().strip());
        registros.put(id, registro);
        var url = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(url).body(registro);
    }

    @PutMapping("/{id}")
    public Cliente alterar(@PathVariable("id") long id, @RequestBody Entrada entrada) {
        validar(entrada);
        Cliente atualizacao = new Cliente(id, entrada.nome().strip(), entrada.email().strip());
        if (registros.replace(id, atualizacao) == null) {
            throw naoEncontrado();
        }
        return atualizacao;
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable("id") long id) {
        Cliente registro = registros.get(id);
        if (registro == null) {
            throw naoEncontrado();
        }
        return registro;
    }

    @GetMapping
    public List<Cliente> listar(@RequestParam(name = "nome", defaultValue = "") String nome) {
        return registros.values().stream()
                .filter(registro -> nome.isBlank() || registro.nome().equalsIgnoreCase(nome.strip()))
                .sorted(Comparator.comparingLong(Cliente::id))
                .toList();
    }

    private void validar(Entrada entrada) {
        if (entrada.nome() == null || entrada.nome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome obrigatório");
        }
        if (entrada.email() == null || !entrada.email().strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail inválido");
        }
    }

    private ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado");
    }

    public record Entrada(String nome, String email) {}
    public record Cliente(long id, String nome, String email) {}
}
