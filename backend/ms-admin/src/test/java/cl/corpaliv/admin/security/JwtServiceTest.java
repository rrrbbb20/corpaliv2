package cl.corpaliv.admin.security;

import cl.corpaliv.admin.model.Rol;
import cl.corpaliv.admin.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET =
            "Y29ycGFsaXYtZGV2LXNlY3JldC1rZXktcGFyYS1kZXNhcnJvbGxvLWxvY2FsLTIwMjYtb2s=";

    @Test
    void generaTokenConLosClaimsEsperados() {
        JwtService jwtService = new JwtService(SECRET, "corpaliv-ms-admin", 8);
        Usuario usuario = new Usuario("Ana Pérez", "ana@corpaliv.cl", "hash", Rol.GESTOR);

        String token = jwtService.generate(usuario);

        Claims claims = jwtService.parse(token);

        assertEquals("ana@corpaliv.cl", claims.getSubject());
        assertEquals("Ana Pérez", claims.get("nombre"));
        assertEquals(List.of("GESTOR"), claims.get("roles", List.class));
        assertEquals("corpaliv-ms-admin", claims.getIssuer());
        assertEquals(28800L, jwtService.getExpirationSeconds());

        long duracion = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertTrue(Math.abs(duracion - 28_800_000L) < 5_000L,
                "la vigencia debe ser cercana a 8 horas");
    }

    @Test
    void firmaSiempreConHs256() {
        JwtService jwtService = new JwtService(SECRET, "corpaliv-ms-admin", 8);
        Usuario usuario = new Usuario("Ana Pérez", "ana@corpaliv.cl", "hash", Rol.GESTOR);

        String token = jwtService.generate(usuario);
        SecretKey key = JwtService.buildKey(SECRET);

        Jws<Claims> jws = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);

        assertEquals("HS256", jws.getHeader().getAlgorithm(),
                "jjwt elegiría HS384 con una clave de 53 bytes si no se fija el algoritmo");
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        JwtService emisor = new JwtService(SECRET, "corpaliv-ms-admin", 8);
        Usuario usuario = new Usuario("Ana Pérez", "ana@corpaliv.cl", "hash", Rol.GESTOR);
        String token = emisor.generate(usuario);

        String otroSecreto = Base64.getEncoder().encodeToString(
                "otro-secreto-de-pruebas-de-32-bytes-minimo".getBytes(StandardCharsets.UTF_8));
        JwtService validador = new JwtService(otroSecreto, "corpaliv-ms-admin", 8);

        assertThrows(RuntimeException.class, () -> validador.parse(token));
    }

    @Test
    void rechazaUnSecretoDeMenosDe32Bytes() {
        String corto = Base64.getEncoder().encodeToString("corto".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalStateException.class,
                () -> new JwtService(corto, "corpaliv-ms-admin", 8));
    }

    @Test
    void rechazaUnSecretoQueNoEsBase64() {
        assertThrows(IllegalStateException.class,
                () -> new JwtService("esto-no-es-base64-###", "corpaliv-ms-admin", 8));
    }
}
