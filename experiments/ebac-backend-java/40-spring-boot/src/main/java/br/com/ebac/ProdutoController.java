package br.com.ebac;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final AtomicLong sequencia = new AtomicLong();
    private final Map<Long, String> dados = new ConcurrentHashMap<>();

    @GetMapping
    public Map<Long, String> listar() {
        return new TreeMap<>(dados);
    }

    @PostMapping
    public Map<Long, String> criar(@RequestBody String nome) {
        String nomeValidado = validarNome(nome);
        long id = sequencia.incrementAndGet();
        dados.put(id, nomeValidado);
        return Map.of(id, nomeValidado);
    }

    @PutMapping("/{id}")
    public Map<Long, String> atualizar(@PathVariable("id") Long id, @RequestBody String nome) {
        String nomeValidado = validarNome(nome);
        if (dados.replace(id, nomeValidado) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        return Map.of(id, nomeValidado);
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable("id") Long id) {
        dados.remove(id);
    }

    private String validarNome(String nome) {
        if (nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome obrigatório");
        }
        return nome.strip();
    }
}
