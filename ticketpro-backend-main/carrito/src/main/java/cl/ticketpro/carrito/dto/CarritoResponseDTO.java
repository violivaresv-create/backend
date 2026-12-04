package cl.ticketpro.carrito.dto;

import cl.ticketpro.carrito.model.ItemCarrito;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CarritoResponseDTO {
    private Long id;
    private String correoUsuario;
    private List<ItemCarrito> items;
    private Double total;          // suma de subtotales
    private Integer cantidadTotal; // suma de entradas
}
