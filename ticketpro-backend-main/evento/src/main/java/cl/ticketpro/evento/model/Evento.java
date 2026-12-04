package cl.ticketpro.evento.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "eventos")
@Data
public class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String tipo;
    private LocalDate fecha;
    private LocalTime hora;
    private String lugar;
    private String direccion;
    private Double precio;
    private String categoria; // Conciertos, Teatro, Deportes
    private String duracion;
    private Integer edadMinima;
    private String estado; // Disponible, Agotado, Cancelado
    private String organizador;

    @Column(length = 1000)
    private String descripcion;

    @JsonProperty("imagen")
    private String imagenUrl;

    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SeccionEvento> secciones = new ArrayList<>();
}