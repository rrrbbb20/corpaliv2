package cl.corpaliv.admin.service;

import cl.corpaliv.admin.model.Rol;
import cl.corpaliv.admin.model.Usuario;
import cl.corpaliv.admin.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("Seed omitido: la tabla usuario_gestor ya tiene datos");
            return;
        }

        usuarioRepository.save(new Usuario(
                "Administrador CORPALIV",
                "admin@corpaliv.cl",
                passwordEncoder.encode("Admin123!"),
                Rol.ADMIN));

        usuarioRepository.save(new Usuario(
                "Gestor Alba Lab",
                "gestor@corpaliv.cl",
                passwordEncoder.encode("Gestor123!"),
                Rol.GESTOR));

        log.info("Seed creado: admin@corpaliv.cl / gestor@corpaliv.cl (solo demo)");
    }
}
