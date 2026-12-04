package cl.ticketpro.evento.repository;

import cl.ticketpro.evento.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByCategoriaIgnoreCase(String categoria);
    List<Evento> findByEstadoIgnoreCase(String estado);
    List<Evento> findByTituloContainingIgnoreCase(String titulo);
}