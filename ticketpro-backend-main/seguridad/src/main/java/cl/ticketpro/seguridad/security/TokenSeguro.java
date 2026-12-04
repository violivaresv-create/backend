package cl.ticketpro.seguridad.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** Utilidades para refresh tokens opacos (aleatorios) y su hash. */
public final class TokenSeguro {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private TokenSeguro() {
    }

    /** 256 bits aleatorios codificados en Base64 URL (43 caracteres). */
    public static String generarOpaco() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256Hex(String valor) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
