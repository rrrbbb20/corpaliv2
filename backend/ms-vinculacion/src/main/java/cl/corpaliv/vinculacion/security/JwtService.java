package cl.corpaliv.vinculacion.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.issuer:corpaliv-ms-admin}") String issuer) {
        this.key = buildKey(secret);
        this.issuer = issuer;
    }

    public static SecretKey buildKey(String secret) {
        byte[] decoded;
        try {
            decoded = Decoders.BASE64.decode(secret);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("jwt.secret debe ser Base64 válido", ex);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException("jwt.secret debe decodificar al menos 32 bytes (256 bits)");
        }
        return Keys.hmacShaKeyFor(decoded);
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
