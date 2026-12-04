package cl.ticketpro.evento.repository;

import cl.ticketpro.evento.model.SeccionEvento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeccionEventoRepository extends JpaRepository<SeccionEvento, Long> {
}