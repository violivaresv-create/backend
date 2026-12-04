package cl.ticketpro.seguridad.dto;

/** Datos mínimos del usuario que viajan en el token y en la respuesta de login. */
public record UsuarioSesion(Long id, String nombre, String correo, boolean esMenorDeEdad) {
}
