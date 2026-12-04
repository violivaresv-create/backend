package cl.ticketpro.usuarios.service;

import cl.ticketpro.usuarios.dto.CredencialesRequest;
import cl.ticketpro.usuarios.dto.UsuarioRequest;
import cl.ticketpro.usuarios.dto.UsuarioResponse;
import cl.ticketpro.usuarios.exception.ConflictoException;
import cl.ticketpro.usuarios.exception.CredencialesInvalidasException;
import cl.ticketpro.usuarios.exception.RecursoNoEncontradoException;
import cl.ticketpro.usuarios.exception.SolicitudInvalidaException;
import cl.ticketpro.usuarios.model.Usuario;
import cl.ticketpro.usuarios.repository.UsuarioRepository;
import cl.ticketpro.usuarios.security.HasheadorContrasena;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    // Mismas reglas que el formulario de registro del frontend.
    private static final Pattern CORREO_GMAIL = Pattern.compile("^[A-Za-z0-9._%+\\-]+@gmail\\.com$");
    private static final int LARGO_MINIMO_CONTRASENA = 8;
    private static final int EDAD_MAYORIA = 18;

    private final UsuarioRepository repositorio;
    private final HasheadorContrasena hasheador;
    // Hash de relleno: se compara cuando el correo no existe, para que la respuesta
    // tarde lo mismo y no se pueda averiguar qué correos están registrados.
    private final String hashRelleno;

    public UsuarioService(UsuarioRepository repositorio, HasheadorContrasena hasheador) {
        this.repositorio = repositorio;
        this.hasheador = hasheador;
        this.hashRelleno = hasheador.hashear("relleno-no-es-una-contrasena");
    }

    // ---------- READ ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repositorio.findAll().stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return aRespuesta(buscar(id));
    }

    // ---------- CREATE ----------

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        String nombre = validarNombre(datos.nombre());
        String correo = validarCorreo(datos.correo());
        validarContrasena(datos.contrasena());
        validarFechaNacimiento(datos.fechaNacimiento());

        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ese nombre de usuario ya está en uso.");
        }
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ese correo electrónico ya está registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(hasheador.hashear(datos.contrasena()));
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        return aRespuesta(repositorio.save(usuario));
    }

    // ---------- UPDATE ----------

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = buscar(id);

        String nombre = validarNombre(datos.nombre());
        String correo = validarCorreo(datos.correo());
        validarFechaNacimiento(datos.fechaNacimiento());

        if (repositorio.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ese nombre de usuario ya está en uso.");
        }
        if (repositorio.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ConflictoException("Ese correo electrónico ya está registrado.");
        }

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(datos.fechaNacimiento());

        // La contraseña solo cambia si se envía una nueva.
        if (datos.contrasena() != null && !datos.contrasena().isEmpty()) {
            validarContrasena(datos.contrasena());
            usuario.setContrasenaHash(hasheador.hashear(datos.contrasena()));
        }
        return aRespuesta(repositorio.save(usuario));
    }

    // ---------- DELETE ----------

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(buscar(id));
    }

    // ---------- VERIFICAR CREDENCIALES (uso interno del MS de seguridad) ----------

    @Transactional(readOnly = true)
    public UsuarioResponse verificarCredenciales(CredencialesRequest datos) {
        if (datos == null || datos.correo() == null || datos.contrasena() == null) {
            throw new SolicitudInvalidaException("Debe enviar correo y contraseña.");
        }
        Usuario usuario = repositorio.findByCorreoIgnoreCase(datos.correo().trim()).orElse(null);
        String hash = usuario != null ? usuario.getContrasenaHash() : hashRelleno;
        boolean coincide = hasheador.coincide(datos.contrasena(), hash);
        if (usuario == null || !coincide) {
            throw new CredencialesInvalidasException();
        }
        return aRespuesta(usuario);
    }

    // ---------- Auxiliares ----------

    private Usuario buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con id " + id + "."));
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new SolicitudInvalidaException("El nombre no puede estar vacío.");
        }
        String limpio = capitalizar(nombre);
        if (limpio.length() > 100) {
            throw new SolicitudInvalidaException("El nombre no puede superar los 100 caracteres.");
        }
        return limpio;
    }

    private String validarCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new SolicitudInvalidaException("El correo electrónico no puede estar vacío.");
        }
        String limpio = correo.trim().toLowerCase(Locale.ROOT);
        if (!CORREO_GMAIL.matcher(limpio).matches()) {
            throw new SolicitudInvalidaException("Correo electrónico inválido. Debe terminar en @gmail.com.");
        }
        return limpio;
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < LARGO_MINIMO_CONTRASENA) {
            throw new SolicitudInvalidaException("La contraseña debe tener 8 caracteres o más.");
        }
    }

    private void validarFechaNacimiento(LocalDate fecha) {
        if (fecha == null) {
            throw new SolicitudInvalidaException("Debe ingresar una fecha de nacimiento.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new SolicitudInvalidaException("La fecha de nacimiento no puede ser futura.");
        }
    }

    // Igual que capitalizarNombre() del frontend: "juan  pérez" -> "Juan Pérez".
    private String capitalizar(String nombre) {
        return Arrays.stream(nombre.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(palabra -> !palabra.isEmpty())
                .map(palabra -> palabra.substring(0, 1).toUpperCase(Locale.ROOT) + palabra.substring(1))
                .collect(Collectors.joining(" "));
    }

    private UsuarioResponse aRespuesta(Usuario u) {
        boolean menor = Period.between(u.getFechaNacimiento(), LocalDate.now()).getYears() < EDAD_MAYORIA;
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getFechaNacimiento(), menor, u.getFechaCreacion());
    }
}
