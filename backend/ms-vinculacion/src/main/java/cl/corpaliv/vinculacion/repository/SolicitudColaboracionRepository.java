package cl.corpaliv.vinculacion.repository;

import cl.corpaliv.vinculacion.model.EstadoSolicitud;
import cl.corpaliv.vinculacion.model.SolicitudColaboracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudColaboracionRepository extends JpaRepository<SolicitudColaboracion, Long> {

    Optional<SolicitudColaboracion> findByCodigoSeguimiento(String codigoSeguimiento);

    List<SolicitudColaboracion> findAllByOrderByFechaCreacionDesc();

    List<SolicitudColaboracion> findByEstadoOrderByFechaCreacionDesc(EstadoSolicitud estado);

    List<SolicitudColaboracion> findByEmailIgnoreCaseOrderByFechaCreacionDesc(String email);

    long countByEstado(EstadoSolicitud estado);
}
