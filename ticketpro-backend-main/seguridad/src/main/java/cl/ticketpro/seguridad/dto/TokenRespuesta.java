package cl.ticketpro.seguridad.dto;

public record TokenRespuesta(
        String accessToken,
        String refreshToken,
        String tipo,
        long expiraEnSegundos,
        UsuarioSesion usuario) {
}
