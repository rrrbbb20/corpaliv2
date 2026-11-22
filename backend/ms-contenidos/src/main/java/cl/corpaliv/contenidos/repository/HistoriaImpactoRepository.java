package cl.corpaliv.contenidos.repository;

import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.HistoriaImpacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriaImpactoRepository extends JpaRepository<HistoriaImpacto, Long> {

    List<HistoriaImpacto> findByEstadoPublicacion(EstadoPublicacion estado);
}
