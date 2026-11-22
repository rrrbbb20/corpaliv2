package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.ProductoRequest;
import cl.corpaliv.contenidos.exception.RecursoNoEncontradoException;
import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.ProductoServicio;
import cl.corpaliv.contenidos.repository.CategoriaRepository;
import cl.corpaliv.contenidos.repository.ProductoServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoServicioRepository repo;
    private final CategoriaRepository categoriaRepo;

    public ProductoService(ProductoServicioRepository repo, CategoriaRepository categoriaRepo) {
        this.repo = repo;
        this.categoriaRepo = categoriaRepo;
    }

    @Transactional(readOnly = true)
    public List<ProductoServicio> listar(Long categoriaId, boolean esAdmin) {
        if (esAdmin) {
            return categoriaId == null ? repo.findAll() : repo.findByCategoriaId(categoriaId);
        }
        return categoriaId == null
                ? repo.findByPublicadoTrue()
                : repo.findByCategoriaIdAndPublicadoTrue(categoriaId);
    }

    @Transactional(readOnly = true)
    public ProductoServicio obtener(Long id, boolean esAdmin) {
        ProductoServicio producto = buscar(id);
        if (!esAdmin && !producto.isPublicado()) {
            throw new RecursoNoEncontradoException("Producto no encontrado: " + id);
        }
        return producto;
    }

    @Transactional
    public ProductoServicio crear(ProductoRequest request) {
        return repo.save(new ProductoServicio(
                request.nombre(),
                request.descripcion(),
                request.imagenUrl(),
                request.modalidadConsulta(),
                request.disponible(),
                request.publicado(),
                buscarCategoria(request.categoriaId())));
    }

    @Transactional
    public ProductoServicio actualizar(Long id, ProductoRequest request) {
        ProductoServicio producto = buscar(id);
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setImagenUrl(request.imagenUrl());
        producto.setModalidadConsulta(request.modalidadConsulta());
        producto.setDisponible(request.disponible());
        producto.setPublicado(request.publicado());
        producto.setCategoria(buscarCategoria(request.categoriaId()));
        return repo.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    private ProductoServicio buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
}
