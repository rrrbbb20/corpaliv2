package cl.corpaliv.contenidos.repository;

import cl.corpaliv.contenidos.model.IndicadorImpacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IndicadorImpactoRepository extends JpaRepository<IndicadorImpacto, Long> {

    List<IndicadorImpacto> findByPublicadoTrue();
}
