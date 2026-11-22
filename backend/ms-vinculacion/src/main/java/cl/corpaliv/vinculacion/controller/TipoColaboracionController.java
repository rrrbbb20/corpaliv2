package cl.corpaliv.vinculacion.controller;

import cl.corpaliv.vinculacion.model.TipoColaboracion;
import cl.corpaliv.vinculacion.service.TipoColaboracionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-colaboracion")
public class TipoColaboracionController {

    private final TipoColaboracionService service;

    public TipoColaboracionController(TipoColaboracionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TipoColaboracion>> listar() {
        return ResponseEntity.ok(service.listar());
    }
}
