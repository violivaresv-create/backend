package cl.ticketpro.seguridad.dto;

import java.time.Instant;

public record ValidacionRespuesta(
        boolean valido,
        Long usuarioId,
        String nombre,
        String correo,
        boolean esMenorDeEdad,
        Instant expiraEn) {
}
