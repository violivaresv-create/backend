package cl.ticketpro.usuarios.dto;

import java.time.LocalDate;

/**
 * Cuerpo de POST (crear) y PUT (actualizar).
 * En PUT la contraseña es opcional: si viene vacía o nula se mantiene la actual.
 */
public record UsuarioRequest(
        String nombre,
        String correo,
        String contrasena,
        LocalDate fechaNacimiento) {
}
