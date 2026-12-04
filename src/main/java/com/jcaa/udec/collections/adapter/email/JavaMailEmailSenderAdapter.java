package com.jcaa.udec.collections.adapter.email;

import com.jcaa.udec.collections.domain.core.exception.NotificacionReporteException;
import com.jcaa.udec.collections.domain.core.model.CorreoNotificacion;
import com.jcaa.udec.collections.domain.port.out.EmailSenderPort;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

/** Adaptador SMTP con JavaMail, basado en el adaptador de correo del proyecto de referencia. */
public class JavaMailEmailSenderAdapter implements EmailSenderPort {
    private static final String CHARSET = "UTF-8";
    private static final String MILISEGUNDOS_ESPERA = "15000";
    private static final String MENSAJE_SIN_CONFIGURAR =
            "falta configurar el servidor SMTP (variables CEA_SMTP_HOST, CEA_SMTP_USER, "
                    + "CEA_SMTP_PASSWORD y CEA_SMTP_FROM).";

    private final SmtpConfig config;

    public JavaMailEmailSenderAdapter(SmtpConfig config) {
        this.config = config;
    }

    @Override
    public void enviar(CorreoNotificacion correo) {
        if (!config.estaConfigurado()) {
            throw new NotificacionReporteException(MENSAJE_SIN_CONFIGURAR);
        }
        try {
            Transport.send(construirMensaje(correo));
        } catch (MessagingException | UnsupportedEncodingException exception) {
            throw new NotificacionReporteException(describir(exception), exception);
        }
    }

    private MimeMessage construirMensaje(CorreoNotificacion correo)
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mensaje = new MimeMessage(crearSesion());
        mensaje.setFrom(new InternetAddress(config.remitente(), config.nombreRemitente(), CHARSET));
        mensaje.addRecipient(Message.RecipientType.TO, new InternetAddress(correo.destinatario()));
        mensaje.setSubject(correo.asunto(), CHARSET);
        mensaje.setText(correo.cuerpo(), CHARSET);
        return mensaje;
    }

    private Session crearSesion() {
        Properties propiedades = new Properties();
        propiedades.put("mail.smtp.host", config.host());
        propiedades.put("mail.smtp.port", String.valueOf(config.puerto()));
        propiedades.put("mail.smtp.auth", String.valueOf(config.autenticar()));
        propiedades.put("mail.smtp.starttls.enable", String.valueOf(config.starttls()));
        propiedades.put("mail.smtp.connectiontimeout", MILISEGUNDOS_ESPERA);
        propiedades.put("mail.smtp.timeout", MILISEGUNDOS_ESPERA);
        propiedades.put("mail.smtp.writetimeout", MILISEGUNDOS_ESPERA);
        if (!config.autenticar()) {
            return Session.getInstance(propiedades);
        }
        return Session.getInstance(propiedades, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.usuario(), config.clave());
            }
        });
    }

    private static String describir(Exception exception) {
        Throwable causa = exception.getCause() == null ? exception : exception.getCause();
        return exception.getMessage() == null ? causa.getClass().getSimpleName() : exception.getMessage();
    }
}
