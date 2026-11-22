package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.ProgramaRequest;
import cl.corpaliv.contenidos.exception.RecursoNoEncontradoException;
import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.Programa;
import cl.corpaliv.contenidos.repository.CategoriaRepository;
import cl.corpaliv.contenidos.repository.ProgramaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProgramaService {

    private final ProgramaRepository repo;
    private final CategoriaRepository categoriaRepo;

    public ProgramaService(ProgramaRepository repo, CategoriaRepository categoriaRepo) {
        this.repo = repo;
        this.categoriaRepo = categoriaRepo;
    }

    @Transactional(readOnly = true)
    public List<Programa> listar(Long categoriaId, boolean esAdmin) {
        if (esAdmin) {
            return categoriaId == null ? repo.findAll() : repo.findByCategoriaId(categoriaId);
        }
        return categoriaId == null
                ? repo.findByEstadoPublicacion(EstadoPublicacion.PUBLICADO)
                : repo.findByCategoriaIdAndEstadoPublicacion(categoriaId, EstadoPublicacion.PUBLICADO);
    }

    @Transactional(readOnly = true)
    public Programa obtener(Long id, boolean esAdmin) {
        Programa programa = buscar(id);
        if (!esAdmin && programa.getEstadoPublicacion() != EstadoPublicacion.PUBLICADO) {
            throw new RecursoNoEncontradoException("Programa no encontrado: " + id);
        }
        return programa;
    }

    @Transactional
    public Programa crear(ProgramaRequest request) {
        Programa programa = new Programa(
                request.nombre(),
                request.resumen(),
                request.descripcion(),
                request.imagenUrl(),
                buscarCategoria(request.categoriaId()),
                estado(request.estadoPublicacion()));
        return repo.save(programa);
    }

    @Transactional
    public Programa actualizar(Long id, ProgramaRequest request) {
        Programa programa = buscar(id);
        programa.setNombre(request.nombre());
        programa.setResumen(request.resumen());
        programa.setDescripcion(request.descripcion());
        programa.setImagenUrl(request.imagenUrl());
        programa.setCategoria(buscarCategoria(request.categoriaId()));
        programa.setEstadoPublicacion(estado(request.estadoPublicacion()));
        return repo.save(programa);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    private Programa buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Programa no encontrado: " + id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }

    private static EstadoPublicacion estado(EstadoPublicacion estado) {
        return estado == null ? EstadoPublicacion.BORRADOR : estado;
    }
}
