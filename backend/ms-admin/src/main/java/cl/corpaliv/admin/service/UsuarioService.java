package cl.corpaliv.admin.service;

import cl.corpaliv.admin.dto.LoginRequest;
import cl.corpaliv.admin.dto.LoginResponse;
import cl.corpaliv.admin.dto.RegistroRequest;
import cl.corpaliv.admin.dto.UsuarioRequest;
import cl.corpaliv.admin.dto.UsuarioResponse;
import cl.corpaliv.admin.exception.RecursoNoEncontradoException;
import cl.corpaliv.admin.model.Rol;
import cl.corpaliv.admin.model.Usuario;
import cl.corpaliv.admin.repository.UsuarioRepository;
import cl.corpaliv.admin.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = repo.findByEmail(normalizar(request.email()))
                .orElseThrow(UsuarioService::credencialesInvalidas);

        if (!encoder.matches(request.password(), usuario.getPasswordHash())) {
            throw credencialesInvalidas();
        }
        if (!usuario.isActivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta está desactivada");
        }
        return new LoginResponse(jwt.generate(usuario), "Bearer",
                jwt.getExpirationSeconds(), UsuarioResponse.from(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::from).toList();
    }

    /** Registro público: siempre crea un COLABORADOR y devuelve sesión iniciada. */
    public LoginResponse registrar(RegistroRequest request) {
        String email = normalizar(request.email());
        if (repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese email");
        }

        Usuario usuario = new Usuario(request.nombre().trim(), email,
                encoder.encode(request.password()), Rol.COLABORADOR);
        Usuario guardado = repo.save(usuario);

        return new LoginResponse(jwt.generate(guardado), "Bearer",
                jwt.getExpirationSeconds(), UsuarioResponse.from(guardado));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.from(obtener(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorEmail(String email) {
        return repo.findByEmail(normalizar(email))
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    public UsuarioResponse crear(UsuarioRequest request) {
        String email = normalizar(request.email());
        if (repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria al crear");
        }
        Usuario usuario = new Usuario(request.nombre().trim(), email,
                encoder.encode(request.password()), request.rol());
        return UsuarioResponse.from(repo.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = obtener(id);
        String email = normalizar(request.email());
        if (!email.equals(usuario.getEmail()) && repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }

        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setRol(request.rol());
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(encoder.encode(request.password()));
        }
        return UsuarioResponse.from(repo.save(usuario));
    }

    public UsuarioResponse cambiarEstado(Long id, boolean activo, String emailAutenticado) {
        Usuario usuario = obtener(id);
        if (!activo && usuario.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta");
        }
        usuario.setActivo(activo);
        return UsuarioResponse.from(repo.save(usuario));
    }

    public void eliminar(Long id, String emailAutenticado) {
        Usuario usuario = obtener(id);
        if (usuario.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta");
        }
        repo.delete(usuario);
    }

    private Usuario obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private static ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
    }

    private static String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
