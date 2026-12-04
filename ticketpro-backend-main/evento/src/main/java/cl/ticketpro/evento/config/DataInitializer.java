package cl.ticketpro.evento.config;

import cl.ticketpro.evento.model.Evento;
import cl.ticketpro.evento.model.SeccionEvento;
import cl.ticketpro.evento.repository.EventoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(EventoRepository eventoRepository) {
        return args -> {
            if (eventoRepository.count() > 0) {
                return;
            }

            // 1. Rock Legends Festival
            Evento e1 = new Evento();
            e1.setTitulo("Rock Legends Festival");
            e1.setTipo("Concierto en Vivo");
            e1.setCategoria("Conciertos");
            e1.setFecha(LocalDate.of(2026, 12, 3));
            e1.setHora(LocalTime.of(21, 0));
            e1.setLugar("Estadio Nacional");
            e1.setDireccion("Av. Grecia 2001, Ñuñoa");
            e1.setPrecio(50000.0);
            e1.setDuracion("3 horas");
            e1.setEdadMinima(18);
            e1.setEstado("Disponible");
            e1.setOrganizador("Ticket Pro Producciones");
            e1.setDescripcion("El festival de rock más grande del año con bandas nacionales e internacionales.");
            e1.setImagenUrl("/img/RockLegends.png");
            e1.setSecciones(List.of(
                crearSeccion("Cancha General", 50000.0, 200, e1),
                crearSeccion("Cancha VIP", 95000.0, 50, e1)
            ));

            // 2. Obra de Teatro: El Gran Drama
            Evento e2 = new Evento();
            e2.setTitulo("Obra de Teatro: El Gran Drama");
            e2.setTipo("Teatro Clásico");
            e2.setCategoria("Teatro");
            e2.setFecha(LocalDate.of(2026, 12, 4));
            e2.setHora(LocalTime.of(19, 30));
            e2.setLugar("Teatro Municipal");
            e2.setDireccion("Agustinas 794, Santiago");
            e2.setPrecio(15000.0);
            e2.setDuracion("2 horas");
            e2.setEdadMinima(14);
            e2.setEstado("Disponible");
            e2.setOrganizador("Compañía Nacional de Teatro");
            e2.setDescripcion("Una conmovedora puesta en escena en el corazón de la ciudad.");
            e2.setImagenUrl("/img/teatro.svg");
            e2.setSecciones(List.of(
                crearSeccion("Platea Baja", 25000.0, 80, e2),
                crearSeccion("Galería", 15000.0, 120, e2)
            ));

            // 3. Clásico Universitario
            Evento e3 = new Evento();
            e3.setTitulo("Clásico Universitario");
            e3.setTipo("Partido Oficial");
            e3.setCategoria("Deportes");
            e3.setFecha(LocalDate.of(2026, 12, 5));
            e3.setHora(LocalTime.of(18, 0));
            e3.setLugar("Estadio Monumental");
            e3.setDireccion("Marathon 5300, Macul");
            e3.setPrecio(20000.0);
            e3.setDuracion("2 horas");
            e3.setEdadMinima(0);
            e3.setEstado("Disponible");
            e3.setOrganizador("ANFP Eventos");
            e3.setDescripcion("El encuentro decisivo del campeonato nacional con los dos mejores equipos de la temporada.");
            e3.setImagenUrl("/img/futbol.svg");
            e3.setSecciones(List.of(
                crearSeccion("Galería Norte", 20000.0, 300, e3),
                crearSeccion("Tribuna Pacífico", 45000.0, 100, e3)
            ));

            // 4. Noche de Stand Up Comedy
            Evento e4 = new Evento();
            e4.setTitulo("Noche de Stand Up Comedy");
            e4.setTipo("Comedia en Vivo");
            e4.setCategoria("Comedia");
            e4.setFecha(LocalDate.of(2026, 12, 10));
            e4.setHora(LocalTime.of(21, 30));
            e4.setLugar("Teatro Nescafé de las Artes");
            e4.setDireccion("Manuel Montt 032, Providencia");
            e4.setPrecio(18000.0);
            e4.setDuracion("1 hora 45 min");
            e4.setEdadMinima(18);
            e4.setEstado("Disponible");
            e4.setOrganizador("Risas Producciones");
            e4.setDescripcion("Una noche cargada de humor con los comediantes más destacados de la escena nacional.");
            e4.setImagenUrl("/img/standup.svg");
            e4.setSecciones(List.of(
                crearSeccion("Platea General", 18000.0, 150, e4),
                crearSeccion("Primera Fila VIP", 32000.0, 40, e4)
            ));

            // 5. Festival Electrónico: Neon Pulse
            Evento e5 = new Evento();
            e5.setTitulo("Festival Electrónico: Neon Pulse");
            e5.setTipo("Festival DJ");
            e5.setCategoria("Conciertos");
            e5.setFecha(LocalDate.of(2026, 12, 18));
            e5.setHora(LocalTime.of(16, 0));
            e5.setLugar("Espacio Riesco");
            e5.setDireccion("Av. El Salto 5000, Huechuraba");
            e5.setPrecio(45000.0);
            e5.setDuracion("8 horas");
            e5.setEdadMinima(18);
            e5.setEstado("Disponible");
            e5.setOrganizador("Beats Chile");
            e5.setDescripcion("Más de 10 DJs internacionales en dos escenarios al aire libre con producción visual de primer nivel.");
            e5.setImagenUrl("/img/neon-pulse.svg");
            e5.setSecciones(List.of(
                crearSeccion("General Dancefloor", 45000.0, 500, e5),
                crearSeccion("Mesa VIP Lounge", 110000.0, 30, e5)
            ));

            // 6. Orquesta Sinfónica: Noche de Gala
            Evento e6 = new Evento();
            e6.setTitulo("Orquesta Sinfónica: Noche de Gala");
            e6.setTipo("Concierto Sinfónico");
            e6.setCategoria("Teatro");
            e6.setFecha(LocalDate.of(2026, 12, 22));
            e6.setHora(LocalTime.of(20, 0));
            e6.setLugar("CorpArtes");
            e6.setDireccion("Rosario Norte 660, Las Condes");
            e6.setPrecio(30000.0);
            e6.setDuracion("2 horas");
            e6.setEdadMinima(6);
            e6.setEstado("Disponible");
            e6.setOrganizador("Orquesta Filarmónica");
            e6.setDescripcion("Interpretación en vivo de las bandas sonoras más icónicas de la historia del cine.");
            e6.setImagenUrl("/img/sinfonica.svg");
            e6.setSecciones(List.of(
                crearSeccion("Platea Alta", 30000.0, 120, e6),
                crearSeccion("Platea Preferencial", 55000.0, 60, e6)
            ));

            // 7. Festival de Comida y Música
            Evento e7 = new Evento();
            e7.setTitulo("Festival de Comida y Música");
            e7.setTipo("Festival");
            e7.setCategoria("Conciertos");
            e7.setFecha(LocalDate.of(2026, 12, 28));
            e7.setHora(LocalTime.of(12, 0));
            e7.setLugar("Parque O'Higgins");
            e7.setDireccion("Parque O'Higgins, Santiago");
            e7.setPrecio(22000.0);
            e7.setDuracion("10 horas");
            e7.setEdadMinima(0);
            e7.setEstado("Disponible");
            e7.setOrganizador("Sabores en Vivo");
            e7.setDescripcion("Food trucks, música en vivo y actividades para toda la familia durante todo el día en pleno parque.");
            e7.setImagenUrl("/img/festival-comida.svg");
            e7.setSecciones(List.of(
                crearSeccion("Entrada General", 22000.0, 90, e7),
                crearSeccion("Pase Degustación", 40000.0, 35, e7)
            ));

            eventoRepository.saveAll(List.of(e1, e2, e3, e4, e5, e6, e7));
        };
    }

    private SeccionEvento crearSeccion(String nombre, Double precio, Integer stock, Evento evento) {
        SeccionEvento s = new SeccionEvento();
        s.setNombre(nombre);
        s.setPrecio(precio);
        s.setStockDisponible(stock);
        s.setEvento(evento);
        return s;
    }
}