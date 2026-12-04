package cl.ticketpro.evento.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class EventoRequestDTO {
    private String titulo;
    private String tipo;
    private LocalDate fecha;
    private LocalTime hora;
    private String lugar;
    private String direccion;
    private Double precio;
    private String categoria;
    private String duracion;
    private Integer edadMinima;
    private String estado;
    private String organizador;
    private String descripcion;
    private String imagenUrl;
    private List<SeccionDTO> secciones;

    @Data
    public static class SeccionDTO {
        private String nombre;
        private Double precio;
        private Integer stockDisponible;
    }
}
