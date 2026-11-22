package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.dto.HistoriaRequest;
import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.HistoriaImpacto;
import cl.corpaliv.contenidos.repository.HistoriaImpactoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoriaServiceTest {

    @Mock
    private HistoriaImpactoRepository repo;

    @InjectMocks
    private HistoriaService service;

    private static HistoriaRequest request(boolean autorizada, EstadoPublicacion estado) {
        return new HistoriaRequest("Título", "Resumen", "Contenido completo",
                null, autorizada, false, estado);
    }

    @Test
    void noPublicaUnaHistoriaSinAutorizacion() {
        HistoriaRequest request = request(false, EstadoPublicacion.PUBLICADO);

        assertThrows(ResponseStatusException.class, () -> service.crear(request));
        verify(repo, never()).save(any());
    }

    @Test
    void tampocoPublicaAlActualizarSinAutorizacion() {
        assertThrows(ResponseStatusException.class,
                () -> service.actualizar(1L, request(false, EstadoPublicacion.PUBLICADO)));
        verify(repo, never()).save(any());
    }

    @Test
    void publicaUnaHistoriaAutorizada() {
        when(repo.save(any(HistoriaImpacto.class))).thenAnswer(i -> i.getArgument(0));

        HistoriaImpacto response = service.crear(request(true, EstadoPublicacion.PUBLICADO));

        assertEquals(EstadoPublicacion.PUBLICADO, response.getEstadoPublicacion());
        assertEquals(true, response.isAutorizada());
    }

    @Test
    void permiteGuardarUnBorradorSinAutorizacion() {
        when(repo.save(any(HistoriaImpacto.class))).thenAnswer(i -> i.getArgument(0));

        service.crear(request(false, EstadoPublicacion.BORRADOR));

        ArgumentCaptor<HistoriaImpacto> captor = ArgumentCaptor.forClass(HistoriaImpacto.class);
        verify(repo).save(captor.capture());
        assertEquals(EstadoPublicacion.BORRADOR, captor.getValue().getEstadoPublicacion());
    }

    @Test
    void siNoSeIndicaEstadoQuedaEnBorrador() {
        when(repo.save(any(HistoriaImpacto.class))).thenAnswer(i -> i.getArgument(0));

        HistoriaImpacto response = service.crear(request(true, null));

        assertEquals(EstadoPublicacion.BORRADOR, response.getEstadoPublicacion());
    }
}
