package cl.ticketpro.carrito.services;

import cl.ticketpro.carrito.dto.CarritoResponseDTO;
import cl.ticketpro.carrito.dto.ItemCarritoRequestDTO;
import cl.ticketpro.carrito.model.Carrito;
import cl.ticketpro.carrito.model.ItemCarrito;
import cl.ticketpro.carrito.repository.CarritoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final RestClient eventoClient;

    @Transactional
    public CarritoResponseDTO obtenerCarrito(String correo) {
        return aRespuesta(obtenerOCrear(correo));
    }

    @Transactional
    public CarritoResponseDTO agregarItem(String correo, ItemCarritoRequestDTO dto) {
        if (dto.getIdEvento() == null || dto.getIdSeccion() == null) {
            throw new RuntimeException("Debe indicar el evento y la ubicación.");
        }
        if (dto.getCantidad() == null || dto.getCantidad() <= 0) {
            throw new RuntimeException("La cantidad debe ser mayor a 0.");
        }
        if (dto.getPrecioUnitario() == null || dto.getPrecioUnitario() < 0) {
            throw new RuntimeException("El precio unitario no es válido.");
        }

        Carrito carrito = obtenerOCrear(correo);

        // Si la misma ubicación ya está en el carrito, se suma la cantidad
        ItemCarrito existente = carrito.getItems().stream()
                .filter(i -> i.getIdSeccion().equals(dto.getIdSeccion()))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + dto.getCantidad());
            existente.setSubtotal(existente.getPrecioUnitario() * existente.getCantidad());
        } else {
            ItemCarrito item = new ItemCarrito();
            item.setIdEvento(dto.getIdEvento());
            item.setTituloEvento(dto.getTituloEvento());
            item.setIdSeccion(dto.getIdSeccion());
            item.setNombreSeccion(dto.getNombreSeccion());
            item.setCantidad(dto.getCantidad());
            item.setPrecioUnitario(dto.getPrecioUnitario());
            item.setSubtotal(dto.getPrecioUnitario() * dto.getCantidad());
            item.setCarrito(carrito);
            carrito.getItems().add(item);
        }
        return guardar(carrito);
    }

    @Transactional
    public CarritoResponseDTO actualizarCantidad(String correo, Long itemId, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new RuntimeException("La cantidad debe ser mayor a 0.");
        }
        Carrito carrito = obtenerOCrear(correo);
        ItemCarrito item = buscarItem(carrito, itemId);
        item.setCantidad(cantidad);
        item.setSubtotal(item.getPrecioUnitario() * cantidad);
        return guardar(carrito);
    }

    @Transactional
    public CarritoResponseDTO eliminarItem(String correo, Long itemId) {
        Carrito carrito = obtenerOCrear(correo);
        ItemCarrito item = buscarItem(carrito, itemId);
        carrito.getItems().remove(item);
        return guardar(carrito);
    }

    @Transactional
    public CarritoResponseDTO vaciar(String correo) {
        Carrito carrito = obtenerOCrear(correo);
        carrito.getItems().clear();
        return guardar(carrito);
    }

    // Descuenta el stock en el microservicio de eventos y, si todo sale bien, vacía el carrito
    @Transactional
    public Map<String, Object> pagar(String correo) {
        Carrito carrito = obtenerOCrear(correo);
        if (carrito.getItems().isEmpty()) {
            throw new RuntimeException("El carrito está vacío. Agrega entradas antes de pagar.");
        }

        double total = carrito.getItems().stream().mapToDouble(ItemCarrito::getSubtotal).sum();
        int entradas = carrito.getItems().stream().mapToInt(ItemCarrito::getCantidad).sum();

        List<Map<String, Object>> payload = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            payload.add(Map.of("idSeccion", item.getIdSeccion(), "cantidad", item.getCantidad()));
        }

        try {
            eventoClient.post()
                    .uri("/api/eventos/comprar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw new RuntimeException(extraerMensaje(e));
        } catch (ResourceAccessException e) {
            throw new RuntimeException("No se pudo conectar con el servicio de eventos.");
        }

        carrito.getItems().clear();
        guardar(carrito);
        return Map.of(
                "mensaje", "Compra realizada con éxito.",
                "total", total,
                "cantidadTotal", entradas
        );
    }

    private Carrito obtenerOCrear(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new RuntimeException("Debe indicar el correo del usuario.");
        }
        return carritoRepository.findByCorreoUsuarioIgnoreCase(correo.trim())
                .orElseGet(() -> {
                    Carrito nuevo = new Carrito();
                    nuevo.setCorreoUsuario(correo.trim().toLowerCase());
                    nuevo.setFechaActualizacion(LocalDateTime.now());
                    return carritoRepository.save(nuevo);
                });
    }

    private ItemCarrito buscarItem(Carrito carrito, Long itemId) {
        return carrito.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ítem no encontrado en el carrito con ID: " + itemId));
    }

    private CarritoResponseDTO guardar(Carrito carrito) {
        carrito.setFechaActualizacion(LocalDateTime.now());
        return aRespuesta(carritoRepository.save(carrito));
    }

    private CarritoResponseDTO aRespuesta(Carrito carrito) {
        double total = carrito.getItems().stream().mapToDouble(ItemCarrito::getSubtotal).sum();
        int cantidad = carrito.getItems().stream().mapToInt(ItemCarrito::getCantidad).sum();
        return new CarritoResponseDTO(carrito.getId(), carrito.getCorreoUsuario(), carrito.getItems(), total, cantidad);
    }

    // Rescata el "mensaje" que devuelve el servicio de eventos (ej: "Stock insuficiente...")
    @SuppressWarnings("unchecked")
    private String extraerMensaje(RestClientResponseException e) {
        try {
            Map<String, Object> cuerpo = e.getResponseBodyAs(Map.class);
            if (cuerpo != null && cuerpo.get("mensaje") != null) {
                return cuerpo.get("mensaje").toString();
            }
        } catch (Exception ignorada) {
            // se usa el mensaje por defecto
        }
        return "El servicio de eventos rechazó la compra.";
    }
}
