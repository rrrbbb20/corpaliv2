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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    private SolicitudColaboracionRepository repo;

    @Mock
    private TipoColaboracionRepository tipoRepo;

    @Mock
    private HistorialSolicitudRepository historialRepo;

    @InjectMocks
    private SolicitudService service;

    private static TipoColaboracion tipo(boolean activo) {
        return new TipoColaboracion("DONACION", "Donación", "Aportes", activo);
    }

    private static SolicitudRequest request(String email, String telefono, boolean acepta) {
        return new SolicitudRequest("Camila Rojas", "Fundación El Roble", email, telefono,
                1L, 1L, null, "Queremos colaborar", acepta);
    }

    private static SolicitudColaboracion solicitud(EstadoSolicitud estado) {
        SolicitudColaboracion s = new SolicitudColaboracion("Camila Rojas", "Fundación El Roble",
                "camila@elroble.cl", null, tipo(true), 1L, null, "mensaje", true);
        s.setEstado(estado);
        return s;
    }

    @Test
    void rechazaSolicitudSinEmailNiTelefono() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(request(null, "  ", true)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void rechazaSolicitudSinAceptarPrivacidad() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(request("camila@elroble.cl", null, false)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void rechazaUnTipoDeColaboracionInactivo() {
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipo(false)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(request("camila@elroble.cl", null, true)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void creaLaSolicitudEnEstadoRecibidaConCodigoDeSeguimiento() {
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipo(true)));
        when(repo.save(any(SolicitudColaboracion.class))).thenAnswer(i -> i.getArgument(0));

        SolicitudColaboracion creada = service.crear(request("camila@elroble.cl", null, true));

        assertEquals(EstadoSolicitud.RECIBIDA, creada.getEstado());
        assertNotNull(creada.getCodigoSeguimiento());

        ArgumentCaptor<HistorialSolicitud> captor = ArgumentCaptor.forClass(HistorialSolicitud.class);
        verify(historialRepo).save(captor.capture());
        assertEquals(EstadoSolicitud.RECIBIDA, captor.getValue().getEstadoNuevo());
        assertEquals(null, captor.getValue().getEstadoAnterior());
    }

    @Test
    void registraElHistorialAlCambiarDeEstado() {
        when(repo.findById(7L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.RECIBIDA)));
        when(repo.save(any(SolicitudColaboracion.class))).thenAnswer(i -> i.getArgument(0));

        SolicitudColaboracion actualizada = service.cambiarEstado(7L,
                new EstadoRequest(EstadoSolicitud.EN_REVISION, "Se revisó el caso"), "gestor@corpaliv.cl");

        assertEquals(EstadoSolicitud.EN_REVISION, actualizada.getEstado());

        ArgumentCaptor<HistorialSolicitud> captor = ArgumentCaptor.forClass(HistorialSolicitud.class);
        verify(historialRepo).save(captor.capture());
        assertEquals(EstadoSolicitud.RECIBIDA, captor.getValue().getEstadoAnterior());
        assertEquals(EstadoSolicitud.EN_REVISION, captor.getValue().getEstadoNuevo());
        assertEquals("gestor@corpaliv.cl", captor.getValue().getUsuarioGestor());
    }

    @Test
    void rechazaUnaTransicionInvalidaCon409() {
        when(repo.findById(8L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.CONTACTADO)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.cambiarEstado(8L,
                        new EstadoRequest(EstadoSolicitud.EN_REVISION, null), "gestor@corpaliv.cl"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void noPermiteCambiarUnaSolicitudConcretada() {
        when(repo.findById(9L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.CONCRETADO)));

        assertThrows(ResponseStatusException.class,
                () -> service.cambiarEstado(9L,
                        new EstadoRequest(EstadoSolicitud.DESCARTADO, null), "gestor@corpaliv.cl"));
    }

    @Test
    void seguimientoInexistenteDevuelve404() {
        when(repo.findByCodigoSeguimiento("no-existe")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> service.seguimiento("no-existe"));
    }

    @Test
    void listaSoloLasSolicitudesDelEmailAutenticado() {
        List<SolicitudColaboracion> propias = List.of(solicitud(EstadoSolicitud.RECIBIDA));
        when(repo.findByEmailIgnoreCaseOrderByFechaCreacionDesc("camila@elroble.cl"))
                .thenReturn(propias);

        List<SolicitudColaboracion> resultado = service.mias("camila@elroble.cl");

        assertEquals(1, resultado.size());
        assertEquals("camila@elroble.cl", resultado.get(0).getEmail());
    }

    @Test
    void cancelaUnaSolicitudPropiaYRegistraElHistorial() {
        when(repo.findById(10L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.RECIBIDA)));
        when(repo.save(any(SolicitudColaboracion.class))).thenAnswer(i -> i.getArgument(0));

        SolicitudColaboracion cancelada = service.cancelar(10L, "camila@elroble.cl");

        assertEquals(EstadoSolicitud.CANCELADA, cancelada.getEstado());

        ArgumentCaptor<HistorialSolicitud> captor = ArgumentCaptor.forClass(HistorialSolicitud.class);
        verify(historialRepo).save(captor.capture());
        assertEquals(EstadoSolicitud.RECIBIDA, captor.getValue().getEstadoAnterior());
        assertEquals(EstadoSolicitud.CANCELADA, captor.getValue().getEstadoNuevo());
        assertEquals("camila@elroble.cl", captor.getValue().getUsuarioGestor());
    }

    @Test
    void noPermiteCancelarUnaSolicitudDeOtroUsuario() {
        when(repo.findById(11L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.RECIBIDA)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelar(11L, "otro@corpaliv.cl"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test
    void noPermiteCancelarUnaSolicitudYaContactada() {
        when(repo.findById(12L)).thenReturn(Optional.of(solicitud(EstadoSolicitud.CONTACTADO)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.cancelar(12L, "camila@elroble.cl"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
