package cl.ticketpro.usuarios.dto;

/** Cuerpo de POST /verificar-credenciales (lo usa el MS de seguridad). */
public record CredencialesRequest(String correo, String contrasena) {
}
