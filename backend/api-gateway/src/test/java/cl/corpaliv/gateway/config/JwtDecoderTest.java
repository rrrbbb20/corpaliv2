package cl.corpaliv.gateway.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtDecoderTest {

    private static final String SECRET = "LJsLp7ZKaxN4+2NNLkGhuNI+XJCQtSXwCINpK1jrrb7xysO1tPBalVOEQkbtBGKj";
    private static final String OTRO_SECRETO = Base64.getEncoder()
            .encodeToString("otro-secreto-de-pruebas-con-48-bytes-1234567890".getBytes(StandardCharsets.UTF_8));
    private static final String ISSUER = "corpaliv-ms-admin";

    @Test
    void aceptaUnTokenFirmadoConHs256YElIssuerCorrecto() throws Exception {
        ReactiveJwtDecoder decoder = SecurityConfig.buildDecoder(SECRET, ISSUER);

        Jwt jwt = decoder.decode(token(SECRET, ISSUER)).block();

        assertEquals(ISSUER, jwt.getClaimAsString("iss"));
        assertEquals("admin@corpaliv.cl", jwt.getSubject());
        assertEquals(List.of("ADMIN"), jwt.getClaimAsStringList("roles"));
    }

    @Test
    void rechazaUnTokenFirmadoConOtroSecreto() throws Exception {
        ReactiveJwtDecoder decoder = SecurityConfig.buildDecoder(SECRET, ISSUER);

        String ajeno = token(OTRO_SECRETO, ISSUER);

        assertThrows(JwtException.class, () -> decoder.decode(ajeno).block());
    }

    @Test
    void rechazaUnTokenDeOtroIssuer() throws Exception {
        ReactiveJwtDecoder decoder = SecurityConfig.buildDecoder(SECRET, ISSUER);

        String ajeno = token(SECRET, "otro-emisor");

        assertThrows(JwtException.class, () -> decoder.decode(ajeno).block());
    }

    @Test
    void rechazaUnSecretoQueNoEsBase64() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> SecurityConfig.buildDecoder("no-es-base64!!", ISSUER));

        assertTrue(ex.getMessage().contains("Base64"));
    }

    @Test
    void rechazaUnSecretoDemasiadoCorto() {
        String corto = Base64.getEncoder().encodeToString("corto".getBytes(StandardCharsets.UTF_8));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> SecurityConfig.buildDecoder(corto, ISSUER));

        assertTrue(ex.getMessage().contains("256 bits"));
    }

    private static String token(String secret, String issuer) throws Exception {
        byte[] decoded = Base64.getDecoder().decode(secret);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("admin@corpaliv.cl")
                .claim("roles", List.of("ADMIN"))
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(3600)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(new SecretKeySpec(decoded, "HmacSHA256")));
        return jwt.serialize();
    }
}
