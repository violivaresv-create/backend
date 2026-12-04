package cl.ticketpro.evento.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "secciones_evento")
@Data
public class SeccionEvento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre; // Ej: "Cancha VIP", "Galería", "Platea"

    @Column(nullable = false)
    @JsonProperty("precioSeccion")
    private Double precio;

    @Column(nullable = false)
    @JsonProperty("capacidad")
    private Integer stockDisponible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    @JsonIgnore
    private Evento evento;
}