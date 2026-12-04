package cl.ticketpro.evento.services;

import cl.ticketpro.evento.dto.EventoRequestDTO;
import cl.ticketpro.evento.model.Evento;
import cl.ticketpro.evento.model.SeccionEvento;
import cl.ticketpro.evento.repository.EventoRepository;
import cl.ticketpro.evento.repository.SeccionEventoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepository;
    private final SeccionEventoRepository seccionRepository;

    public List<Evento> listarTodos() {
        return eventoRepository.findAll();
    }

    public List<Evento> buscarPorCategoria(String categoria) {
        return eventoRepository.findByCategoriaIgnoreCase(categoria);
    }

    public List<Evento> buscarPorTitulo(String titulo) {
        return eventoRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public Evento obtenerPorId(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado con ID: " + id));
    }

    @Transactional
    public Evento crearEvento(EventoRequestDTO dto) {
        Evento evento = new Evento();
        mapearDatos(evento, dto);
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento actualizarEvento(Long id, EventoRequestDTO dto) {
        Evento evento = obtenerPorId(id);
        evento.getSecciones().clear();
        mapearDatos(evento, dto);
        return eventoRepository.save(evento);
    }

    public void eliminarEvento(Long id) {
        Evento evento = obtenerPorId(id);
        eventoRepository.delete(evento);
    }

    // Endpoint útil para que el módulo de carrito descuente stock al confirmar compra
    @Transactional
    public SeccionEvento descontarStock(Long seccionId, int cantidad) {
        SeccionEvento seccion = seccionRepository.findById(seccionId)
                .orElseThrow(() -> new RuntimeException("Sección no encontrada con ID: " + seccionId));

        if (cantidad <= 0) {
            throw new RuntimeException("La cantidad debe ser mayor a 0.");
        }
        if (seccion.getStockDisponible() < cantidad) {
            throw new RuntimeException("Stock insuficiente en la ubicación: " + seccion.getNombre());
        }

        seccion.setStockDisponible(seccion.getStockDisponible() - cantidad);
        return seccionRepository.save(seccion);
    }

    private void mapearDatos(Evento evento, EventoRequestDTO dto) {
        evento.setTitulo(dto.getTitulo());
        evento.setTipo(dto.getTipo());
        evento.setFecha(dto.getFecha());
        evento.setHora(dto.getHora());
        evento.setLugar(dto.getLugar());
        evento.setDireccion(dto.getDireccion());
        evento.setPrecio(dto.getPrecio());
        evento.setCategoria(dto.getCategoria());
        evento.setDuracion(dto.getDuracion());
        evento.setEdadMinima(dto.getEdadMinima());
        evento.setEstado(dto.getEstado() != null ? dto.getEstado() : "Disponible");
        evento.setOrganizador(dto.getOrganizador());
        evento.setDescripcion(dto.getDescripcion());
        evento.setImagenUrl(dto.getImagenUrl());

        if (dto.getSecciones() != null) {
            for (EventoRequestDTO.SeccionDTO sDto : dto.getSecciones()) {
                SeccionEvento seccion = new SeccionEvento();
                seccion.setNombre(sDto.getNombre());
                seccion.setPrecio(sDto.getPrecio());
                seccion.setStockDisponible(sDto.getStockDisponible());
                seccion.setEvento(evento);
                evento.getSecciones().add(seccion);
            }
        }
    }
}