package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.EstadoPublicacion;
import cl.corpaliv.contenidos.model.Programa;
import cl.corpaliv.contenidos.model.TipoCategoria;
import cl.corpaliv.contenidos.repository.CategoriaRepository;
import cl.corpaliv.contenidos.repository.ProgramaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgramaServiceTest {

    @Mock
    private ProgramaRepository repo;

    @Mock
    private CategoriaRepository categoriaRepo;

    @InjectMocks
    private ProgramaService service;

    private static Programa programa(String nombre, EstadoPublicacion estado) {
        Categoria categoria = new Categoria("Educación", "desc", TipoCategoria.PROGRAMA);
        return new Programa(nombre, "resumen", "desc", null, categoria, estado);
    }

    @Test
    void elPublicoSoloVeLosProgramasPublicados() {
        Programa publicado = programa("Publicado", EstadoPublicacion.PUBLICADO);
        when(repo.findByEstadoPublicacion(EstadoPublicacion.PUBLICADO))
                .thenReturn(List.of(publicado));

        List<Programa> respuesta = service.listar(null, false);

        assertEquals(1, respuesta.size());
        assertEquals(EstadoPublicacion.PUBLICADO, respuesta.get(0).getEstadoPublicacion());
        verify(repo).findByEstadoPublicacion(EstadoPublicacion.PUBLICADO);
    }

    @Test
    void elPublicoFiltraPorCategoriaYEstado() {
        when(repo.findByCategoriaIdAndEstadoPublicacion(5L, EstadoPublicacion.PUBLICADO))
                .thenReturn(List.of(programa("Publicado", EstadoPublicacion.PUBLICADO)));

        List<Programa> respuesta = service.listar(5L, false);

        assertEquals(1, respuesta.size());
        verify(repo).findByCategoriaIdAndEstadoPublicacion(5L, EstadoPublicacion.PUBLICADO);
    }

    @Test
    void elAdminVeTodosLosProgramas() {
        when(repo.findAll()).thenReturn(List.of(
                programa("Publicado", EstadoPublicacion.PUBLICADO),
                programa("Borrador", EstadoPublicacion.BORRADOR)));

        List<Programa> respuesta = service.listar(null, true);

        assertEquals(2, respuesta.size());
        verify(repo).findAll();
    }
}
