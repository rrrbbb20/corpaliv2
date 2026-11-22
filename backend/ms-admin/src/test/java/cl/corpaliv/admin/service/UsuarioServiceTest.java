package cl.corpaliv.admin.service;

import cl.corpaliv.admin.dto.LoginRequest;
import cl.corpaliv.admin.dto.LoginResponse;
import cl.corpaliv.admin.dto.UsuarioRequest;
import cl.corpaliv.admin.model.Rol;
import cl.corpaliv.admin.model.Usuario;
import cl.corpaliv.admin.repository.UsuarioRepository;
import cl.corpaliv.admin.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repo;

    @Mock
    private JwtService jwt;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private UsuarioService service;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repo, encoder, jwt);
        usuario = new Usuario("Ana Pérez", "ana@corpaliv.cl",
                encoder.encode("Secreta123!"), Rol.GESTOR);
    }

    @Test
    void loginCorrectoDevuelveToken() {
        when(repo.findByEmail("ana@corpaliv.cl")).thenReturn(Optional.of(usuario));
        when(jwt.generate(usuario)).thenReturn("token-123");
        when(jwt.getExpirationSeconds()).thenReturn(28_800L);

        LoginResponse response = service.login(new LoginRequest("ana@corpaliv.cl", "Secreta123!"));

        assertEquals("token-123", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals("GESTOR", response.usuario().rol());
    }

    @Test
    void passwordIncorrectaDevuelve401() {
        when(repo.findByEmail("ana@corpaliv.cl")).thenReturn(Optional.of(usuario));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("ana@corpaliv.cl", "mala123")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void usuarioInexistenteDevuelve401() {
        when(repo.findByEmail("nadie@corpaliv.cl")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("nadie@corpaliv.cl", "Secreta123!")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void usuarioInactivoDevuelve403() {
        usuario.setActivo(false);
        when(repo.findByEmail("ana@corpaliv.cl")).thenReturn(Optional.of(usuario));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("ana@corpaliv.cl", "Secreta123!")));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void normalizaElEmailAntesDeBuscar() {
        when(repo.findByEmail("ana@corpaliv.cl")).thenReturn(Optional.of(usuario));
        when(jwt.generate(usuario)).thenReturn("token-123");
        when(jwt.getExpirationSeconds()).thenReturn(28_800L);

        service.login(new LoginRequest("  ANA@Corpaliv.CL ", "Secreta123!"));

        verify(repo).findByEmail("ana@corpaliv.cl");
    }

    @Test
    void crearSinPasswordDevuelve400() {
        when(repo.existsByEmail("nuevo@corpaliv.cl")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(new UsuarioRequest("Nuevo", "nuevo@corpaliv.cl", null, Rol.GESTOR)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void crearEmailDuplicadoDevuelve409() {
        when(repo.existsByEmail("ana@corpaliv.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(new UsuarioRequest("Otra", "ana@corpaliv.cl", "Secreta123!", Rol.GESTOR)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
