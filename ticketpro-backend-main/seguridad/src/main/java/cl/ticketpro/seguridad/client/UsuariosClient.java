package cl.ticketpro.seguridad.client;

import cl.ticketpro.seguridad.dto.UsuarioSesion;
import cl.ticketpro.seguridad.exception.CredencialesInvalidasException;
import cl.ticketpro.seguridad.exception.ServicioNoDisponibleException;
import cl.ticketpro.seguridad.exception.SolicitudInvalidaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/** Cliente HTTP hacia el MS de usuarios. */
@Component
public class UsuariosClient {

    private static final String BASE = "/api/ticketpro/usuarios";

    private final RestClient cliente;

    public UsuariosClient(@Value("${ticketpro.usuarios.url}") String urlBase,
                          @Value("${ticketpro.usuarios.timeout-ms}") long timeoutMs) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.cliente = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
    }

    /** Devuelve el usuario si las credenciales son correctas; lanza CredencialesInvalidasException si no. */
    public UsuarioSesion verificarCredenciales(String correo, String contrasena) {
        try {
            UsuarioSesion usuario = cliente.post()
                    .uri(BASE + "/verificar-credenciales")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("correo", correo, "contrasena", contrasena))
                    .retrieve()
                    .onStatus(estado -> estado.value() == 401, (req, res) -> {
                        throw new CredencialesInvalidasException();
                    })
                    .onStatus(estado -> estado.is4xxClientError(), (req, res) -> {
                        throw new SolicitudInvalidaException("Datos de acceso inválidos.");
                    })
                    .body(UsuarioSesion.class);
            if (usuario == null) {
                throw new ServicioNoDisponibleException("El servicio de usuarios respondió sin datos.");
            }
            return usuario;
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No se pudo contactar al servicio de usuarios.");
        }
    }

    /** Busca un usuario por id (vacío si ya no existe). */
    public Optional<UsuarioSesion> obtenerPorId(Long id) {
        try {
            UsuarioSesion usuario = cliente.get().uri(BASE + "/{id}", id).retrieve().body(UsuarioSesion.class);
            return Optional.ofNullable(usuario);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No se pudo contactar al servicio de usuarios.");
        }
    }
}
