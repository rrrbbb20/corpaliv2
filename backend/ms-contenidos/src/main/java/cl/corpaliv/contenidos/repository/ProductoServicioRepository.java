package cl.corpaliv.contenidos.repository;

import cl.corpaliv.contenidos.model.ProductoServicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoServicioRepository extends JpaRepository<ProductoServicio, Long> {

    List<ProductoServicio> findByPublicadoTrue();

    List<ProductoServicio> findByCategoriaIdAndPublicadoTrue(Long categoriaId);

    List<ProductoServicio> findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);
}
