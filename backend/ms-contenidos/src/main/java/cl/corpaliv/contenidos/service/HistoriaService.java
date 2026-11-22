package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.HistoriaRequest;
import cl.corpaliv.contenidos.exception.RecursoNoEncontradoException;
import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.HistoriaImpacto;
import cl.corpaliv.contenidos.repository.HistoriaImpactoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class HistoriaService {

    private final HistoriaImpactoRepository repo;

    public HistoriaService(HistoriaImpactoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<HistoriaImpacto> listar(boolean esAdmin) {
        return esAdmin
                ? repo.findAll()
                : repo.findByEstadoPublicacion(EstadoPublicacion.PUBLICADO);
    }

    @Transactional(readOnly = true)
    public HistoriaImpacto obtener(Long id, boolean esAdmin) {
        HistoriaImpacto historia = buscar(id);
        if (!esAdmin && historia.getEstadoPublicacion() != EstadoPublicacion.PUBLICADO) {
            throw new RecursoNoEncontradoException("Historia no encontrada: " + id);
        }
        return historia;
    }

    @Transactional
    public HistoriaImpacto crear(HistoriaRequest request) {
        validarPublicacion(request);
        return repo.save(new HistoriaImpacto(
                request.titulo(),
                request.resumen(),
                request.contenido(),
                request.imagenUrl(),
                request.autorizada(),
                request.anonimizada(),
                estado(request.estadoPublicacion())));
    }

    @Transactional
    public HistoriaImpacto actualizar(Long id, HistoriaRequest request) {
        validarPublicacion(request);
        HistoriaImpacto historia = buscar(id);
        historia.setTitulo(request.titulo());
        historia.setResumen(request.resumen());
        historia.setContenido(request.contenido());
        historia.setImagenUrl(request.imagenUrl());
        historia.setAutorizada(request.autorizada());
        historia.setAnonimizada(request.anonimizada());
        historia.setEstadoPublicacion(estado(request.estadoPublicacion()));
        return repo.save(historia);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    private void validarPublicacion(HistoriaRequest request) {
        if (estado(request.estadoPublicacion()) == EstadoPublicacion.PUBLICADO && !request.autorizada()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede publicar una historia sin autorización del participante");
        }
    }

    private HistoriaImpacto buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Historia no encontrada: " + id));
    }

    private static EstadoPublicacion estado(EstadoPublicacion estado) {
        return estado == null ? EstadoPublicacion.BORRADOR : estado;
    }
}
