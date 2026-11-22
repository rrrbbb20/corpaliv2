package cl.corpaliv.contenidos.repository;

import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.Programa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramaRepository extends JpaRepository<Programa, Long> {

    List<Programa> findByEstadoPublicacion(EstadoPublicacion estado);

    List<Programa> findByCategoriaId(Long categoriaId);

    List<Programa> findByCategoriaIdAndEstadoPublicacion(Long categoriaId, EstadoPublicacion estado);

    boolean existsByCategoriaId(Long categoriaId);
}
