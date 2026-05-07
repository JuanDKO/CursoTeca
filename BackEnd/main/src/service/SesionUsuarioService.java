package service;

import DTOs.Usuario.UsuarioDTO;
import Mappers.UsuarioMapper;
import clases.PermisoUsuario;
import clases.Usuario;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import repositorios.UsuarioRepository;

/**
 * Servicio encargado de manejar el ciclo de vida del inicio de sesión (Login).
 * Controla la verificación de credenciales y la segunda fase (2FA) con envío de correos,
 * así como la obtención del usuario logueado actual y sus permisos correspondientes.
 */
@Service
@RequiredArgsConstructor
public class SesionUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final CodigoVerificacionService codigoVerificacionService;
    private final EmailService emailService;

    /** Id del usuario al que pertenece la sesión efectivamente abierta (post-2FA). */
    private Long usuarioActualId;

    /** Id del usuario que ha pasado la fase 1 (credenciales) y espera el código. */
    private Long usuarioPendiente2faId;

    /** Resultado de la primera fase del inicio de sesión. */
    public enum ResultadoLogin {
        CREDENCIALES_INVALIDAS,
        CODIGO_ENVIADO,
        ERROR_ENVIO_CODIGO
    }

    /**
     * Obtiene el DTO del usuario actual si hay una sesión válida activa.
     * @return El {@link UsuarioDTO} del usuario logueado o null si no hay sesión.
     */
    public synchronized UsuarioDTO getUsuarioActual() {
        Usuario usuario = obtenerUsuarioActualEntidad();
        return usuario == null ? null : usuarioMapper.toDTO(usuario);
    }

    /**
     * Comprueba de manera rápida si existe una sesión completamente verificada.
     * @return true si hay sesión activa, false en caso contrario.
     */
    public synchronized boolean haySesionActiva() {
        return obtenerUsuarioActualEntidad() != null;
    }

    public synchronized String getDescripcionUsuarioActual() {
        UsuarioDTO usuarioActual = getUsuarioActual();
        return usuarioActual == null ? "Sin sesion activa" : usuarioActual.getCorreoElectronico();
    }

    /**
     * Fase 1 del inicio de sesión. Valida correo + contraseña; si son correctos
     * genera y envía un código de 6 dígitos al correo del usuario, y deja la
     * sesión "pendiente de verificar el segundo factor".
     */
    public synchronized ResultadoLogin iniciarSesion(String correo, String contrasena) {
        String correoNormalizado = correo == null ? "" : correo.trim();
        String contrasenaNormalizada = contrasena == null ? "" : contrasena;

        Usuario usuario = usuarioRepository.findByCorreoElectronicoIgnoreCase(correoNormalizado).orElse(null);
        if (usuario == null) {
            return ResultadoLogin.CREDENCIALES_INVALIDAS;
        }

        if (!contrasenaNormalizada.equals(usuario.getContraseña())) {
            return ResultadoLogin.CREDENCIALES_INVALIDAS;
        }

        usuarioActualId = null;
        usuarioPendiente2faId = usuario.getId();

        try {
            String codigo = codigoVerificacionService.generarParaUsuario(usuario.getId());
            emailService.enviarCodigoVerificacion(usuario.getCorreoElectronico(), codigo);
            return ResultadoLogin.CODIGO_ENVIADO;
        } catch (MessagingException | RuntimeException e) {
            e.printStackTrace();
            codigoVerificacionService.invalidar(usuario.getId());
            usuarioPendiente2faId = null;
            return ResultadoLogin.ERROR_ENVIO_CODIGO;
        }
    }

    /**
     * Fase 2 del inicio de sesión. Si el código coincide con el último generado
     * para el usuario que pasó la fase 1, abre la sesión definitivamente.
     */
    public synchronized boolean verificarCodigo(String codigo) {
        if (usuarioPendiente2faId == null) {
            return false;
        }

        boolean valido = codigoVerificacionService.validar(usuarioPendiente2faId, codigo);
        if (!valido) {
            return false;
        }

        usuarioActualId = usuarioPendiente2faId;
        usuarioPendiente2faId = null;
        return true;
    }

    /** Genera un nuevo código y lo reenvía al usuario que está en mitad del 2FA. */
    public synchronized boolean reenviarCodigo() {
        if (usuarioPendiente2faId == null) {
            return false;
        }
        Usuario usuario = usuarioRepository.findById(usuarioPendiente2faId).orElse(null);
        if (usuario == null) {
            usuarioPendiente2faId = null;
            return false;
        }
        try {
            String codigo = codigoVerificacionService.generarParaUsuario(usuario.getId());
            emailService.enviarCodigoVerificacion(usuario.getCorreoElectronico(), codigo);
            return true;
        } catch (MessagingException | RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Cancela una verificación 2FA en curso (p. ej. al cerrar el modal). */
    public synchronized void cancelarVerificacionPendiente() {
        if (usuarioPendiente2faId != null) {
            codigoVerificacionService.invalidar(usuarioPendiente2faId);
            usuarioPendiente2faId = null;
        }
    }

    /** Devuelve el correo del usuario que está esperando a verificar el código. */
    public synchronized String getCorreoPendiente2fa() {
        if (usuarioPendiente2faId == null) {
            return null;
        }
        return usuarioRepository.findById(usuarioPendiente2faId)
                .map(Usuario::getCorreoElectronico)
                .orElse(null);
    }

    public synchronized boolean hayVerificacionPendiente() {
        return usuarioPendiente2faId != null;
    }

    /**
     * Cierra la sesión activa actual y limpia cualquier proceso de 2FA pendiente.
     */
    public synchronized void cerrarSesion() {
        usuarioActualId = null;
        cancelarVerificacionPendiente();
    }

    public synchronized boolean esUsuarioActual(long usuarioId) {
        Usuario usuario = obtenerUsuarioActualEntidad();
        return usuario != null && usuario.getId() == usuarioId;
    }

    /**
     * Comprueba si el usuario logueado actualmente posee un permiso específico.
     * @param permiso Permiso a comprobar.
     * @return true si el usuario posee dicho permiso.
     */
    public synchronized boolean tienePermiso(PermisoUsuario permiso) {
        Usuario usuario = obtenerUsuarioActualEntidad();
        return usuario != null && usuario.getPermisos() != null && usuario.getPermisos().contains(permiso);
    }

    public synchronized void refrescarUsuarioActual() {
        Usuario usuario = obtenerUsuarioActualEntidad();
        usuarioActualId = usuario == null ? null : usuario.getId();
    }

    private Usuario obtenerUsuarioActualEntidad() {
        if (usuarioActualId == null) {
            return null;
        }

        return usuarioRepository.findById(usuarioActualId).orElse(null);
    }
}
