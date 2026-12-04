package cl.ticketpro.evento.controller;

import cl.ticketpro.evento.dto.EventoRequestDTO;
import cl.ticketpro.evento.model.Evento;
import cl.ticketpro.evento.services.EventoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;

    @GetMapping
    public ResponseEntity<List<Evento>> listarEventos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String titulo) {

        if (categoria != null && !categoria.isBlank()) {
            return ResponseEntity.ok(eventoService.buscarPorCategoria(categoria));
        }
        if (titulo != null && !titulo.isBlank()) {
            return ResponseEntity.ok(eventoService.buscarPorTitulo(titulo));
        }
        return ResponseEntity.ok(eventoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerEvento(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(eventoService.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<Evento> crearEvento(@RequestBody EventoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crearEvento(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEvento(@PathVariable Long id, @RequestBody EventoRequestDTO dto) {
        try {
            return ResponseEntity.ok(eventoService.actualizarEvento(id, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEvento(@PathVariable Long id) {
        try {
            eventoService.eliminarEvento(id);
            return ResponseEntity.ok(Map.of("mensaje", "Evento eliminado correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PatchMapping("/secciones/{seccionId}/descontar")
    public ResponseEntity<?> descontarStock(
            @PathVariable Long seccionId,
            @RequestParam int cantidad) {
        try {
            return ResponseEntity.ok(eventoService.descontarStock(seccionId, cantidad));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/comprar")
    public ResponseEntity<?> comprarEntradas(@RequestBody Map<String, Object>[] items) {
        try {
            for (Map<String, Object> item : items) {
                if (item.get("idSeccion") == null || item.get("cantidad") == null) {
                    continue;
                }
                Long seccionId = Long.valueOf(item.get("idSeccion").toString());
                int cantidad = Integer.parseInt(item.get("cantidad").toString());
                eventoService.descontarStock(seccionId, cantidad);
            }
            return ResponseEntity.ok(Map.of("mensaje", "Compra registrada y stock actualizado."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }
}