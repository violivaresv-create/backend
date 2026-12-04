package cl.ticketpro.carrito.dto;

import lombok.Data;

@Data
public class ItemCarritoRequestDTO {
    private Long idEvento;
    private String tituloEvento;
    private Long idSeccion;
    private String nombreSeccion;
    private Integer cantidad;
    private Double precioUnitario;
}
