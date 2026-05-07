package service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

/**
 * Servicio responsable del envío de correos electrónicos. Actualmente solo
 * se utiliza para enviar los códigos de verificación en dos pasos.
 */
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String remitente;
    private final long expiracionMinutos;

    public EmailService(JavaMailSender mailSender,
                        @Value("${cursoteca.2fa.remitente:CursoTeca <no-reply@cursoteca.com>}") String remitente,
                        @Value("${cursoteca.2fa.expiracion-minutos:5}") long expiracionMinutos) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.expiracionMinutos = expiracionMinutos;
    }

    /**
     * Envía el código de verificación al destinatario en formato HTML.
     *
     * @throws MessagingException Si hay cualquier problema con el envío.
     */
    public void enviarCodigoVerificacion(String destinatario, String codigo) throws MessagingException {
        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        try {
            String[] nombreYCorreo = parsearRemitente(remitente);
            helper.setFrom(nombreYCorreo[1], nombreYCorreo[0]);
        } catch (UnsupportedEncodingException e) {
            helper.setFrom(remitente);
        }

        helper.setTo(destinatario);
        helper.setSubject("Tu código de verificación de CursoTeca");
        helper.setText(construirCuerpoHtml(codigo), true);

        System.out.println("\n---------------------------------------------------------");
        System.out.println("CÓDIGO 2FA GENERADO PARA " + destinatario + ": " + codigo);
        System.out.println("---------------------------------------------------------\n");

        mailSender.send(mensaje);
    }

    private String construirCuerpoHtml(String codigo) {
        return "<!DOCTYPE html>"
                + "<html><head><meta charset=\"UTF-8\"></head>"
                + "<body style=\"margin:0;padding:0;background-color:#f0f4f8;font-family:Arial,Helvetica,sans-serif;\">"
                + "  <table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color:#f0f4f8;padding:30px 0;\">"
                + "    <tr><td align=\"center\">"
                + "      <table role=\"presentation\" width=\"460\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color:#ffffff;border-radius:14px;overflow:hidden;box-shadow:0 4px 14px rgba(0,0,0,0.08);\">"
                + "        <tr><td style=\"background-color:#28547b;padding:24px;text-align:center;\">"
                + "          <h1 style=\"color:#ffffff;margin:0;font-size:26px;letter-spacing:1px;\">CursoTeca</h1>"
                + "        </td></tr>"
                + "        <tr><td style=\"padding:30px 35px 10px 35px;color:#23313d;\">"
                + "          <h2 style=\"margin:0 0 12px 0;font-size:20px;color:#28547b;\">Verificación en dos pasos</h2>"
                + "          <p style=\"margin:0 0 20px 0;font-size:15px;line-height:1.5;color:#555;\">"
                + "            Has solicitado iniciar sesión en CursoTeca. Introduce el siguiente código en la aplicación para completar el acceso:"
                + "          </p>"
                + "        </td></tr>"
                + "        <tr><td align=\"center\" style=\"padding:10px 35px 25px 35px;\">"
                + "          <div style=\"display:inline-block;background-color:#f0f4f8;border:2px dashed #28547b;border-radius:10px;padding:18px 32px;font-size:34px;font-weight:bold;letter-spacing:10px;color:#28547b;\">"
                + codigo
                + "          </div>"
                + "        </td></tr>"
                + "        <tr><td style=\"padding:0 35px 30px 35px;color:#666;font-size:13px;line-height:1.5;\">"
                + "          <p style=\"margin:0 0 10px 0;\">Este código expira en <strong>" + expiracionMinutos + " minutos</strong> y solo puede usarse una vez.</p>"
                + "          <p style=\"margin:0;\">Si no has intentado iniciar sesión, puedes ignorar este correo. Tu cuenta sigue protegida.</p>"
                + "        </td></tr>"
                + "        <tr><td style=\"background-color:#f0f4f8;padding:14px;text-align:center;color:#7f8b96;font-size:11px;\">"
                + "          CursoTeca · Mensaje automático, por favor no respondas a este correo."
                + "        </td></tr>"
                + "      </table>"
                + "    </td></tr>"
                + "  </table>"
                + "</body></html>";
    }

    private String[] parsearRemitente(String valor) {
        if (valor == null || valor.isBlank()) {
            return new String[] { "CursoTeca", "no-reply@cursoteca.com" };
        }
        int abre = valor.indexOf('<');
        int cierra = valor.indexOf('>');
        if (abre > 0 && cierra > abre) {
            String nombre = valor.substring(0, abre).trim();
            String correo = valor.substring(abre + 1, cierra).trim();
            return new String[] { nombre.isEmpty() ? "CursoTeca" : nombre, correo };
        }
        return new String[] { "CursoTeca", valor.trim() };
    }
}
