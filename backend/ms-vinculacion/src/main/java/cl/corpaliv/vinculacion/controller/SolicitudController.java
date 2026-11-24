package cl.corpaliv.vinculacion.controller;

import cl.corpaliv.vinculacion.dto.EstadoRequest;
import cl.corpaliv.vinculacion.dto.SolicitudRequest;
import cl.corpaliv.vinculacion.model.EstadoSolicitud;
import cl.corpaliv.vinculacion.model.HistorialSolicitud;
import cl.corpaliv.vinculacion.model.SolicitudColaboracion;
import cl.corpaliv.vinculacion.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final SolicitudService service;

    public SolicitudController(SolicitudService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SolicitudColaboracion> crear(@Valid @RequestBody SolicitudRequest request) {
        SolicitudColaboracion creada = service.crear(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(creada.getId()).toUri())
                .body(creada);
    }

    @GetMapping("/seguimiento/{codigo}")
    public ResponseEntity<SolicitudColaboracion> seguimiento(@PathVariable String codigo) {
        return ResponseEntity.ok(service.seguimiento(codigo));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('GESTOR','ADMIN')")
    public ResponseEntity<List<SolicitudColaboracion>> listar(
            @RequestParam(required = false) EstadoSolicitud estado) {
        return ResponseEntity.ok(service.listar(estado));
    }

    @GetMapping("/mias")
    public ResponseEntity<List<SolicitudColaboracion>> mias(Authentication authentication) {
        return ResponseEntity.ok(service.mias(authentication.getName()));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<SolicitudColaboracion> cancelar(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.cancelar(id, authentication.getName()));
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('GESTOR','ADMIN')")
    public ResponseEntity<Map<String, Long>> resumen() {
        return ResponseEntity.ok(service.resumen());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTOR','ADMIN')")
    public ResponseEntity<SolicitudColaboracion> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('GESTOR','ADMIN')")
    public ResponseEntity<SolicitudColaboracion> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(service.cambiarEstado(id, request, authentication.getName()));
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAnyRole('GESTOR','ADMIN')")
    public ResponseEntity<List<HistorialSolicitud>> historial(@PathVariable Long id) {
        return ResponseEntity.ok(service.historial(id));
    }
}
