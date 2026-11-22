package cl.corpaliv.vinculacion.repository;

import cl.corpaliv.vinculacion.model.TipoColaboracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TipoColaboracionRepository extends JpaRepository<TipoColaboracion, Long> {

    List<TipoColaboracion> findAllByOrderByNombreAsc();

    Optional<TipoColaboracion> findByCodigo(String codigo);
}
