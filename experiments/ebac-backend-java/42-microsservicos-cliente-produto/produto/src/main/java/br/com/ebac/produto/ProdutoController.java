package br.com.ebac.produto;

import java.math.BigDecimal;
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
@RequestMapping("/produtos")
public class ProdutoController {
    private final AtomicLong sequencia = new AtomicLong();
    private final Map<Long, Produto> registros = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<Produto> cadastrar(@RequestBody Entrada entrada) {
        validar(entrada);
        long id = sequencia.incrementAndGet();
        Produto registro = new Produto(id, entrada.nome().strip(), entrada.preco().setScale(2));
        registros.put(id, registro);
        var url = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(url).body(registro);
    }

    @PutMapping("/{id}")
    public Produto alterar(@PathVariable("id") long id, @RequestBody Entrada entrada) {
        validar(entrada);
        Produto atualizacao = new Produto(id, entrada.nome().strip(), entrada.preco().setScale(2));
        if (registros.replace(id, atualizacao) == null) {
            throw naoEncontrado();
        }
        return atualizacao;
    }

    @GetMapping("/{id}")
    public Produto buscar(@PathVariable("id") long id) {
        Produto registro = registros.get(id);
        if (registro == null) {
            throw naoEncontrado();
        }
        return registro;
    }

    @GetMapping
    public List<Produto> listar(@RequestParam(name = "nome", defaultValue = "") String nome) {
        return registros.values().stream()
                .filter(registro -> nome.isBlank() || registro.nome().equalsIgnoreCase(nome.strip()))
                .sorted(Comparator.comparingLong(Produto::id))
                .toList();
    }

    private void validar(Entrada entrada) {
        if (entrada.nome() == null || entrada.nome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome obrigatório");
        }
        if (entrada.preco() == null || entrada.preco().signum() < 0
                || entrada.preco().stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preço inválido");
        }
    }

    private ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
    }

    public record Entrada(String nome, BigDecimal preco) {}
    public record Produto(long id, String nome, BigDecimal preco) {}
}
