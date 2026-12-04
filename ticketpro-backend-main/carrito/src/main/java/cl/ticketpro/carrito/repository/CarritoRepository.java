package cl.ticketpro.carrito.repository;

import cl.ticketpro.carrito.model.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    Optional<Carrito> findByCorreoUsuarioIgnoreCase(String correoUsuario);
}
