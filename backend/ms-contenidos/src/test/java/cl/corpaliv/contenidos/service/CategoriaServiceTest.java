package cl.corpaliv.contenidos.service;

import cl.corpaliv.contenidos.model.Categoria;
import cl.corpaliv.contenidos.model.TipoCategoria;
import cl.corpaliv.contenidos.repository.CategoriaRepository;
import cl.corpaliv.contenidos.repository.ProductoServicioRepository;
import cl.corpaliv.contenidos.repository.ProgramaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repo;

    @Mock
    private ProgramaRepository programaRepo;

    @Mock
    private ProductoServicioRepository productoRepo;

    @InjectMocks
    private CategoriaService service;

    @Test
    void noEliminaUnaCategoriaUsadaPorUnPrograma() {
        Categoria categoria = new Categoria("Educación", "desc", TipoCategoria.PROGRAMA);
        when(repo.findById(1L)).thenReturn(Optional.of(categoria));
        when(programaRepo.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.eliminar(1L));
        verify(repo, never()).delete(categoria);
    }

    @Test
    void noEliminaUnaCategoriaUsadaPorUnProducto() {
        Categoria categoria = new Categoria("Capacitación", "desc", TipoCategoria.PRODUCTO);
        when(repo.findById(2L)).thenReturn(Optional.of(categoria));
        when(programaRepo.existsByCategoriaId(2L)).thenReturn(false);
        when(productoRepo.existsByCategoriaId(2L)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.eliminar(2L));
        verify(repo, never()).delete(categoria);
    }

    @Test
    void eliminaUnaCategoriaSinUso() {
        Categoria categoria = new Categoria("Libre", "desc", TipoCategoria.PROGRAMA);
        when(repo.findById(3L)).thenReturn(Optional.of(categoria));
        when(programaRepo.existsByCategoriaId(3L)).thenReturn(false);
        when(productoRepo.existsByCategoriaId(3L)).thenReturn(false);

        service.eliminar(3L);

        verify(repo).delete(categoria);
    }
}
