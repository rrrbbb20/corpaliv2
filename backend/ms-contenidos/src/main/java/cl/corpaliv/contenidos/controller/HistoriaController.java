package cl.corpaliv.contenidos.controller;

import cl.corpaliv.contenidos.dto.HistoriaRequest;
import cl.corpaliv.contenidos.model.HistoriaImpacto;
import cl.corpaliv.contenidos.security.Roles;
import cl.corpaliv.contenidos.service.HistoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/historias")
public class HistoriaController {

    private final HistoriaService service;

    public HistoriaController(HistoriaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<HistoriaImpacto>> listar(Authentication authentication) {
        return ResponseEntity.ok(service.listar(Roles.esAdmin(authentication)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistoriaImpacto> obtener(@PathVariable Long id,
                                                   Authentication authentication) {
        return ResponseEntity.ok(service.obtener(id, Roles.esAdmin(authentication)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HistoriaImpacto> crear(@Valid @RequestBody HistoriaRequest request) {
        HistoriaImpacto creada = service.crear(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(creada.getId()).toUri())
                .body(creada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HistoriaImpacto> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody HistoriaRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
