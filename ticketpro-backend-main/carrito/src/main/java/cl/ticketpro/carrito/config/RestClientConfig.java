package cl.ticketpro.carrito.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    // Cliente HTTP hacia el microservicio de eventos (puerto 8080)
    @Bean
    RestClient eventoClient(@Value("${ticketpro.eventos.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
