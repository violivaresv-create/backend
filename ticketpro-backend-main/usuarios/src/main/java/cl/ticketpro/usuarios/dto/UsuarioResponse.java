package cl.ticketpro.usuarios.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Representación pública del usuario. Nunca incluye la contraseña ni su hash. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        LocalDate fechaNacimiento,
        boolean esMenorDeEdad,
        LocalDateTime fechaCreacion) {
}
