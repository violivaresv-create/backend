package cl.ticketpro.seguridad.service;

import cl.ticketpro.seguridad.dto.UsuarioSesion;
import cl.ticketpro.seguridad.dto.ValidacionRespuesta;
import cl.ticketpro.seguridad.exception.TokenInvalidoException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/** Genera y valida los access tokens (JWT firmados con HS256). */
@Service
public class JwtService {

    private static final String TIPO_ACCESO = "access";

    private final SecretKey clave;
    private final String emisor;
    private final long minutosAcceso;

    public JwtService(@Value("${ticketpro.jwt.secret}") String secreto,
                      @Value("${ticketpro.jwt.issuer}") String emisor,
                      @Value("${ticketpro.jwt.access-minutes}") long minutosAcceso) {
        byte[] bytes = secreto == null ? new byte[0] : secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres (256 bits).");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.emisor = emisor;
        this.minutosAcceso = minutosAcceso;
    }

    public long segundosAcceso() {
        return Duration.ofMinutes(minutosAcceso).toSeconds();
    }

    public String generarAccessToken(UsuarioSesion usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(emisor)
                .subject(String.valueOf(usuario.id()))
                .claim("tipo", TIPO_ACCESO)
                .claim("nombre", usuario.nombre())
                .claim("correo", usuario.correo())
                .claim("menor", usuario.esMenorDeEdad())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(Duration.ofMinutes(minutosAcceso))))
                .signWith(clave)
                .compact();
    }

    /** Valida firma, emisor, tipo y expiración. Lanza TokenInvalidoException si algo falla. */
    public ValidacionRespuesta validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(emisor)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!TIPO_ACCESO.equals(claims.get("tipo", String.class))) {
                throw new TokenInvalidoException("Token inválido.");
            }
            Boolean menor = claims.get("menor", Boolean.class);
            return new ValidacionRespuesta(
                    true,
                    Long.valueOf(claims.getSubject()),
                    claims.get("nombre", String.class),
                    claims.get("correo", String.class),
                    Boolean.TRUE.equals(menor),
                    claims.getExpiration().toInstant());
        } catch (ExpiredJwtException e) {
            throw new TokenInvalidoException("El token ha expirado.");
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("Token inválido.");
        }
    }
}
