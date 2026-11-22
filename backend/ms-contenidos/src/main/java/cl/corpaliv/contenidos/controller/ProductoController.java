package cl.corpaliv.contenidos.controller;

import cl.corpaliv.contenidos.dto.ProductoRequest;
import cl.corpaliv.contenidos.model.ProductoServicio;
import cl.corpaliv.contenidos.security.Roles;
import cl.corpaliv.contenidos.service.ProductoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ProductoServicio>> listar(
            @RequestParam(required = false) Long categoriaId,
            Authentication authentication) {
        return ResponseEntity.ok(service.listar(categoriaId, Roles.esAdmin(authentication)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoServicio> obtener(@PathVariable Long id,
                                                    Authentication authentication) {
        return ResponseEntity.ok(service.obtener(id, Roles.esAdmin(authentication)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoServicio> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoServicio creado = service.crear(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(creado.getId()).toUri())
                .body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoServicio> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
