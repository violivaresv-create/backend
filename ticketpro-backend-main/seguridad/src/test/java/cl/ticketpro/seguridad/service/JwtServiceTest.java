package cl.ticketpro.seguridad.service;

import cl.ticketpro.seguridad.dto.UsuarioSesion;
import cl.ticketpro.seguridad.dto.ValidacionRespuesta;
import cl.ticketpro.seguridad.exception.TokenInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRETO = "secreto-de-prueba-con-al-menos-32-caracteres!!";
    private static final UsuarioSesion USUARIO = new UsuarioSesion(7L, "Juan Perez", "juan@gmail.com", false);

    private JwtService servicio(String secreto, long minutos) {
        return new JwtService(secreto, "ticketpro-test", minutos);
    }

    @Test
    void generaYValidaUnToken() {
        JwtService jwt = servicio(SECRETO, 15);
        ValidacionRespuesta r = jwt.validar(jwt.generarAccessToken(USUARIO));

        assertTrue(r.valido());
        assertEquals(7L, r.usuarioId());
        assertEquals("juan@gmail.com", r.correo());
        assertEquals("Juan Perez", r.nombre());
    }

    @Test
    void rechazaTokenExpirado() {
        JwtService jwt = servicio(SECRETO, -1);
        String token = jwt.generarAccessToken(USUARIO);
        assertThrows(TokenInvalidoException.class, () -> jwt.validar(token));
    }

    @Test
    void rechazaTokenFirmadoConOtraClave() {
        String token = servicio("otro-secreto-distinto-de-32-caracteres-minimo!!", 15).generarAccessToken(USUARIO);
        assertThrows(TokenInvalidoException.class, () -> servicio(SECRETO, 15).validar(token));
    }

    @Test
    void rechazaTokenAdulterado() {
        JwtService jwt = servicio(SECRETO, 15);
        String token = jwt.generarAccessToken(USUARIO);
        String adulterado = token.substring(0, token.length() - 2) + "xx";
        assertThrows(TokenInvalidoException.class, () -> jwt.validar(adulterado));
    }

    @Test
    void rechazaBasura() {
        assertThrows(TokenInvalidoException.class, () -> servicio(SECRETO, 15).validar("no-es-un-jwt"));
    }

    @Test
    void exigeSecretoDeAlMenos32Caracteres() {
        assertThrows(IllegalStateException.class, () -> servicio("corto", 15));
    }
}
