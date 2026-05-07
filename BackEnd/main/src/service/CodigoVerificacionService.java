package service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Genera, almacena y valida códigos OTP de 6 dígitos para la verificación
 * en dos pasos. Los códigos viven en memoria, asociados al id del usuario,
 * y expiran tras un tiempo configurable.
 */
@Service
public class CodigoVerificacionService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int LONGITUD = 6;

    private final long expiracionMinutos;
    private final ConcurrentMap<Long, CodigoActivo> codigosActivos = new ConcurrentHashMap<>();

    public CodigoVerificacionService(@Value("${cursoteca.2fa.expiracion-minutos:5}") long expiracionMinutos) {
        this.expiracionMinutos = expiracionMinutos;
    }

    /** Genera un nuevo código de 6 dígitos para el usuario y lo guarda. */
    public String generarParaUsuario(long usuarioId) {
        String codigo = generarCodigo();
        Instant expira = Instant.now().plus(Duration.ofMinutes(expiracionMinutos));
        codigosActivos.put(usuarioId, new CodigoActivo(codigo, expira));
        return codigo;
    }

    /**
     * Comprueba si el código introducido coincide con el activo del usuario
     * y no ha expirado. Si es válido, lo invalida (un solo uso).
     */
    public boolean validar(long usuarioId, String codigoIntroducido) {
        if (codigoIntroducido == null) {
            return false;
        }
        String limpio = codigoIntroducido.trim();
        CodigoActivo activo = codigosActivos.get(usuarioId);
        if (activo == null) {
            return false;
        }
        if (Instant.now().isAfter(activo.expira)) {
            codigosActivos.remove(usuarioId);
            return false;
        }
        if (!activo.codigo.equals(limpio)) {
            return false;
        }
        codigosActivos.remove(usuarioId);
        return true;
    }

    public void invalidar(long usuarioId) {
        codigosActivos.remove(usuarioId);
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }

    private String generarCodigo() {
        StringBuilder sb = new StringBuilder(LONGITUD);
        for (int i = 0; i < LONGITUD; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    private record CodigoActivo(String codigo, Instant expira) {
    }
}
