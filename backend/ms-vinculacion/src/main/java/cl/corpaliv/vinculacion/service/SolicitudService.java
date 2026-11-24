package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.dto.EstadoRequest;
import cl.corpaliv.vinculacion.dto.SolicitudRequest;
import cl.corpaliv.vinculacion.exception.RecursoNoEncontradoException;
import cl.corpaliv.vinculacion.model.EstadoSolicitud;
import cl.corpaliv.vinculacion.model.HistorialSolicitud;
import cl.corpaliv.vinculacion.model.SolicitudColaboracion;
import cl.corpaliv.vinculacion.model.TipoColaboracion;
import cl.corpaliv.vinculacion.repository.HistorialSolicitudRepository;
import cl.corpaliv.vinculacion.repository.SolicitudColaboracionRepository;
import cl.corpaliv.vinculacion.repository.TipoColaboracionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SolicitudService {

    private final SolicitudColaboracionRepository repo;
    private final TipoColaboracionRepository tipoRepo;
    private final HistorialSolicitudRepository historialRepo;

    public SolicitudService(SolicitudColaboracionRepository repo,
                            TipoColaboracionRepository tipoRepo,
                            HistorialSolicitudRepository historialRepo) {
        this.repo = repo;
        this.tipoRepo = tipoRepo;
        this.historialRepo = historialRepo;
    }

    @Transactional
    public SolicitudColaboracion crear(SolicitudRequest request) {
        if (sinTexto(request.email()) && sinTexto(request.telefono())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debes indicar al menos un email o un teléfono de contacto");
        }
        if (!request.aceptaPrivacidad()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debes aceptar la política de privacidad");
        }
        TipoColaboracion tipo = tipoRepo.findById(request.tipoColaboracionId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Tipo de colaboración no encontrado: " + request.tipoColaboracionId()));
        if (!tipo.isActivo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tipo de colaboración no está disponible");
        }

        SolicitudColaboracion solicitud = new SolicitudColaboracion(
                request.nombreContacto(),
                request.organizacion(),
                request.email(),
                request.telefono(),
                tipo,
                request.programaId(),
                request.productoId(),
                request.mensaje(),
                request.aceptaPrivacidad());
        repo.save(solicitud);
        historialRepo.save(new HistorialSolicitud(solicitud, null, EstadoSolicitud.RECIBIDA,
                "Solicitud recibida", "sistema"));
        return solicitud;
    }

    @Transactional(readOnly = true)
    public SolicitudColaboracion seguimiento(String codigoSeguimiento) {
        return repo.findByCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una solicitud con ese código de seguimiento"));
    }

    @Transactional(readOnly = true)
    public List<SolicitudColaboracion> listar(EstadoSolicitud estado) {
        return estado == null
                ? repo.findAllByOrderByFechaCreacionDesc()
                : repo.findByEstadoOrderByFechaCreacionDesc(estado);
    }

    /** Solicitudes del usuario autenticado: se asocian por el email de contacto. */
    @Transactional(readOnly = true)
    public List<SolicitudColaboracion> mias(String email) {
        return repo.findByEmailIgnoreCaseOrderByFechaCreacionDesc(email);
    }

    /** El colaborador cancela su propia solicitud mientras no haya sido contactado. */
    @Transactional
    public SolicitudColaboracion cancelar(Long id, String email) {
        SolicitudColaboracion solicitud = obtener(id);

        if (solicitud.getEmail() == null || !solicitud.getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo puedes cancelar tus propias solicitudes");
        }

        EstadoSolicitud anterior = solicitud.getEstado();
        if (anterior != EstadoSolicitud.RECIBIDA && anterior != EstadoSolicitud.EN_REVISION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La solicitud ya no se puede cancelar porque fue " + anterior.name().toLowerCase());
        }

        solicitud.setEstado(EstadoSolicitud.CANCELADA);
        repo.save(solicitud);
        historialRepo.save(new HistorialSolicitud(solicitud, anterior, EstadoSolicitud.CANCELADA,
                "Cancelada por el colaborador", email));
        return solicitud;
    }

    @Transactional(readOnly = true)
    public SolicitudColaboracion obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada: " + id));
    }

    @Transactional
    public SolicitudColaboracion cambiarEstado(Long id, EstadoRequest request, String usuario) {
        SolicitudColaboracion solicitud = obtener(id);
        EstadoSolicitud anterior = solicitud.getEstado();

        if (!anterior.permitePasarA(request.estadoNuevo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede pasar de " + anterior + " a " + request.estadoNuevo());
        }

        solicitud.setEstado(request.estadoNuevo());
        repo.save(solicitud);
        historialRepo.save(new HistorialSolicitud(solicitud, anterior, request.estadoNuevo(),
                request.observacionInterna(), usuario));
        return solicitud;
    }

    @Transactional(readOnly = true)
    public List<HistorialSolicitud> historial(Long id) {
        obtener(id);
        return historialRepo.findBySolicitudIdOrderByFechaCambioAsc(id);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> resumen() {
        Map<String, Long> resumen = new LinkedHashMap<>();
        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            resumen.put(estado.name(), repo.countByEstado(estado));
        }
        return resumen;
    }

    private static boolean sinTexto(String valor) {
        return valor == null || valor.isBlank();
    }
}
