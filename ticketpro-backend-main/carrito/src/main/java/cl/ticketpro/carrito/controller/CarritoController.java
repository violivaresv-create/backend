package cl.ticketpro.carrito.controller;

import cl.ticketpro.carrito.dto.CantidadRequestDTO;
import cl.ticketpro.carrito.dto.ItemCarritoRequestDTO;
import cl.ticketpro.carrito.services.CarritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping("/{correo}")
    public ResponseEntity<?> obtenerCarrito(@PathVariable String correo) {
        try {
            return ResponseEntity.ok(carritoService.obtenerCarrito(correo));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/{correo}/items")
    public ResponseEntity<?> agregarItem(@PathVariable String correo, @RequestBody ItemCarritoRequestDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregarItem(correo, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{correo}/items/{itemId}")
    public ResponseEntity<?> actualizarCantidad(
            @PathVariable String correo,
            @PathVariable Long itemId,
            @RequestBody CantidadRequestDTO dto) {
        try {
            return ResponseEntity.ok(carritoService.actualizarCantidad(correo, itemId, dto.getCantidad()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{correo}/items/{itemId}")
    public ResponseEntity<?> eliminarItem(@PathVariable String correo, @PathVariable Long itemId) {
        try {
            return ResponseEntity.ok(carritoService.eliminarItem(correo, itemId));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{correo}")
    public ResponseEntity<?> vaciarCarrito(@PathVariable String correo) {
        try {
            return ResponseEntity.ok(carritoService.vaciar(correo));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/{correo}/pagar")
    public ResponseEntity<?> pagar(@PathVariable String correo) {
        try {
            return ResponseEntity.ok(carritoService.pagar(correo));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }
}
