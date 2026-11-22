package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.CategoriaRequest;
import cl.corpaliv.contenidos.exception.RecursoNoEncontradoException;
import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.TipoCategoria;
import cl.corpaliv.contenidos.repository.CategoriaRepository;
import cl.corpaliv.contenidos.repository.ProductoServicioRepository;
import cl.corpaliv.contenidos.repository.ProgramaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;
    private final ProgramaRepository programaRepo;
    private final ProductoServicioRepository productoRepo;

    public CategoriaService(CategoriaRepository repo,
                            ProgramaRepository programaRepo,
                            ProductoServicioRepository productoRepo) {
        this.repo = repo;
        this.programaRepo = programaRepo;
        this.productoRepo = productoRepo;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar(TipoCategoria tipo) {
        return tipo == null ? repo.findAll() : repo.findByTipo(tipo);
    }

    @Transactional(readOnly = true)
    public Categoria obtener(Long id) {
        return buscar(id);
    }

    @Transactional
    public Categoria crear(CategoriaRequest request) {
        return repo.save(new Categoria(request.nombre(), request.descripcion(), request.tipo()));
    }

    @Transactional
    public Categoria actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        categoria.setTipo(request.tipo());
        return repo.save(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (programaRepo.existsByCategoriaId(id) || productoRepo.existsByCategoriaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la categoría porque tiene programas o productos asociados");
        }
        repo.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
}
