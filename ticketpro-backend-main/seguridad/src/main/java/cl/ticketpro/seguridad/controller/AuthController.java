package cl.ticketpro.seguridad.controller;

import cl.ticketpro.seguridad.dto.LoginRequest;
import cl.ticketpro.seguridad.dto.RefreshRequest;
import cl.ticketpro.seguridad.dto.TokenRespuesta;
import cl.ticketpro.seguridad.dto.ValidacionRespuesta;
import cl.ticketpro.seguridad.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ticketpro/auth")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/login")
    public TokenRespuesta login(@RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }

    @PostMapping("/refresh")
    public TokenRespuesta refrescar(@RequestBody RefreshRequest datos) {
        return servicio.refrescar(datos);
    }

    @GetMapping("/validar")
    public ValidacionRespuesta validar(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return servicio.validar(authorization);
    }
}
