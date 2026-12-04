package cl.ticketpro.seguridad.service;

import cl.ticketpro.seguridad.client.UsuariosClient;
import cl.ticketpro.seguridad.dto.LoginRequest;
import cl.ticketpro.seguridad.dto.RefreshRequest;
import cl.ticketpro.seguridad.dto.TokenRespuesta;
import cl.ticketpro.seguridad.dto.UsuarioSesion;
import cl.ticketpro.seguridad.dto.ValidacionRespuesta;
import cl.ticketpro.seguridad.exception.SolicitudInvalidaException;
import cl.ticketpro.seguridad.exception.TokenInvalidoException;
import cl.ticketpro.seguridad.model.RefreshToken;
import cl.ticketpro.seguridad.repository.RefreshTokenRepository;
import cl.ticketpro.seguridad.security.TokenSeguro;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class AuthService {

    private static final String PREFIJO_BEARER = "Bearer ";

    private final UsuariosClient usuarios;
    private final JwtService jwt;
    private final RefreshTokenRepository refreshTokens;
    private final long diasRefresh;

    public AuthService(UsuariosClient usuarios,
                       JwtService jwt,
                       RefreshTokenRepository refreshTokens,
                       @Value("${ticketpro.jwt.refresh-days}") long diasRefresh) {
        this.usuarios = usuarios;
        this.jwt = jwt;
        this.refreshTokens = refreshTokens;
        this.diasRefresh = diasRefresh;
    }

    // ---------- LOGIN ----------

    @Transactional
    public TokenRespuesta login(LoginRequest datos) {
        if (datos == null || datos.correo() == null || datos.correo().isBlank()
                || datos.contrasena() == null || datos.contrasena().isEmpty()) {
            throw new SolicitudInvalidaException("Debe ingresar correo y contraseña.");
        }
        UsuarioSesion usuario = usuarios.verificarCredenciales(datos.correo().trim(), datos.contrasena());
        return emitir(usuario);
    }

    // ---------- REFRESH (con rotación) ----------

    /**
     * Canjea un refresh token por un par nuevo y revoca el usado.
     * Si llega un refresh token que ya estaba revocado (reutilización), se cierran todas
     * las sesiones del usuario por seguridad. noRollbackFor: esa revocación debe persistir
     * aunque después se lance la excepción.
     */
    @Transactional(noRollbackFor = TokenInvalidoException.class)
    public TokenRespuesta refrescar(RefreshRequest datos) {
        if (datos == null || datos.refreshToken() == null || datos.refreshToken().isBlank()) {
            throw new SolicitudInvalidaException("Debe enviar el refresh token.");
        }
        RefreshToken guardado = refreshTokens.findByTokenHash(TokenSeguro.sha256Hex(datos.refreshToken()))
                .orElseThrow(() -> new TokenInvalidoException("Refresh token inválido."));

        if (guardado.isRevocado()) {
            refreshTokens.revocarTodosDelUsuario(guardado.getUsuarioId());
            throw new TokenInvalidoException("Refresh token inválido.");
        }
        if (guardado.getExpiraEn().isBefore(Instant.now())) {
            throw new TokenInvalidoException("El refresh token ha expirado. Inicie sesión nuevamente.");
        }

        // Se vuelve a consultar al usuario: si fue eliminado, la sesión deja de ser válida.
        UsuarioSesion usuario = usuarios.obtenerPorId(guardado.getUsuarioId()).orElse(null);
        guardado.setRevocado(true);
        refreshTokens.save(guardado);
        if (usuario == null) {
            throw new TokenInvalidoException("El usuario ya no existe.");
        }
        return emitir(usuario);
    }

    // ---------- VALIDAR ----------

    /** Valida el access token recibido en el header Authorization: Bearer ... */
    public ValidacionRespuesta validar(String authorization) {
        if (authorization == null || !authorization.startsWith(PREFIJO_BEARER)) {
            throw new TokenInvalidoException("Falta el token en el header Authorization (Bearer).");
        }
        return jwt.validar(authorization.substring(PREFIJO_BEARER.length()).trim());
    }

    // ---------- Auxiliares ----------

    private TokenRespuesta emitir(UsuarioSesion usuario) {
        String refreshPlano = TokenSeguro.generarOpaco();

        RefreshToken refresh = new RefreshToken();
        refresh.setTokenHash(TokenSeguro.sha256Hex(refreshPlano));
        refresh.setUsuarioId(usuario.id());
        refresh.setExpiraEn(Instant.now().plus(Duration.ofDays(diasRefresh)));
        refreshTokens.save(refresh);

        return new TokenRespuesta(jwt.generarAccessToken(usuario), refreshPlano, "Bearer", jwt.segundosAcceso(), usuario);
    }
}
