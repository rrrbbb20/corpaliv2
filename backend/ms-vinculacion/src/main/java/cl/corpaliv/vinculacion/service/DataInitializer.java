package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.dto.EstadoRequest;
import cl.corpaliv.vinculacion.dto.SolicitudRequest;
import cl.corpaliv.vinculacion.model.EstadoSolicitud;
import cl.corpaliv.vinculacion.model.SolicitudColaboracion;
import cl.corpaliv.vinculacion.model.TipoColaboracion;
import cl.corpaliv.vinculacion.repository.SolicitudColaboracionRepository;
import cl.corpaliv.vinculacion.repository.TipoColaboracionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TipoColaboracionRepository tipoRepo;
    private final SolicitudColaboracionRepository solicitudRepo;
    private final SolicitudService solicitudService;

    public DataInitializer(TipoColaboracionRepository tipoRepo,
                           SolicitudColaboracionRepository solicitudRepo,
                           SolicitudService solicitudService) {
        this.tipoRepo = tipoRepo;
        this.solicitudRepo = solicitudRepo;
        this.solicitudService = solicitudService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (tipoRepo.count() == 0) {
            tipoRepo.save(new TipoColaboracion("DONACION", "Donación",
                    "Aportes en dinero o especies", true));
            tipoRepo.save(new TipoColaboracion("ALIANZA_RSE", "Alianza RSE",
                    "Convenios de responsabilidad social empresarial", true));
            tipoRepo.save(new TipoColaboracion("VOLUNTARIADO", "Voluntariado",
                    "Horas de trabajo voluntario", true));
            tipoRepo.save(new TipoColaboracion("COMPRA", "Compra",
                    "Adquisición de productos o servicios", true));
            tipoRepo.save(new TipoColaboracion("CAPACITACION", "Capacitación",
                    "Talleres y formación para el equipo", true));
            tipoRepo.save(new TipoColaboracion("OTRO", "Otro",
                    "Otras formas de colaboración", true));
        }

        if (solicitudRepo.count() > 0) {
            return;
        }

        Long donacion = idDe("DONACION");
        Long alianza = idDe("ALIANZA_RSE");
        Long voluntariado = idDe("VOLUNTARIADO");

        solicitudService.crear(new SolicitudRequest(
                "Camila Rojas", "Fundación El Roble", "camila@elroble.cl", "+56911111111",
                donacion, 1L, null,
                "Queremos aportar materiales para el refuerzo escolar.", true));

        SolicitudColaboracion enContacto = solicitudService.crear(new SolicitudRequest(
                "Pedro Salinas", "Constructora Andes", "pedro@andes.cl", null,
                alianza, null, null,
                "Nos interesa una alianza para voluntariado corporativo.", true));
        solicitudService.cambiarEstado(enContacto.getId(),
                new EstadoRequest(EstadoSolicitud.EN_REVISION, "Se revisó el perfil de la empresa"),
                "sistema");
        solicitudService.cambiarEstado(enContacto.getId(),
                new EstadoRequest(EstadoSolicitud.CONTACTADO, "Se agendó reunión para el jueves"),
                "sistema");

        SolicitudColaboracion descartada = solicitudService.crear(new SolicitudRequest(
                "Lucía Méndez", null, "lucia@correo.cl", "+56933333333",
                voluntariado, 3L, null,
                "Quiero sumarme como voluntaria los sábados.", true));
        solicitudService.cambiarEstado(descartada.getId(),
                new EstadoRequest(EstadoSolicitud.DESCARTADO, "No hay cupos en el programa solicitado"),
                "sistema");
    }

    private Long idDe(String codigo) {
        return tipoRepo.findByCodigo(codigo)
                .map(TipoColaboracion::getId)
                .orElseThrow(() -> new IllegalStateException("Falta el tipo " + codigo));
    }
}
