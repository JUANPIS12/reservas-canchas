package co.edu.univalle.canchas.controller;

import co.edu.univalle.canchas.dto.CanchaRequest;
import co.edu.univalle.canchas.dto.CanchaResponse;
import co.edu.univalle.canchas.service.CanchaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/canchas")
public class CanchaController {

    private final CanchaService service;

    public CanchaController(CanchaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CanchaResponse> listar(@RequestParam(required = false) Boolean activa) {
        return service.listar(activa);
    }

    @GetMapping("/{id}")
    public CanchaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<CanchaResponse> crear(@Valid @RequestBody CanchaRequest req) {
        CanchaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/canchas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public CanchaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CanchaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
