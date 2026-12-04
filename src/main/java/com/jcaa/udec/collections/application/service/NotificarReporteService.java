package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.dto.command.NotificarReporteComando;
import com.jcaa.udec.collections.application.service.ports.in.NotificarReporteUseCase;
import com.jcaa.udec.collections.domain.core.exception.NotificacionReporteException;
import com.jcaa.udec.collections.domain.core.model.CorreoNotificacion;
import com.jcaa.udec.collections.domain.port.out.EmailSenderPort;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificarReporteService implements NotificarReporteUseCase {
  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final String MENSAJE_SIN_DESTINATARIO =
      "falta configurar el destinatario (variable CEA_REPORTE_DESTINATARIO).";
  private static final String ASUNTO = "Reporte generado: %s";
  private static final String CUERPO =
      """
      Se genero un reporte desde la aplicacion CEA Emisoras.

      Consulta: %s
      Fecha: %s
      Formato: %s
      Cantidad de registros: %d
      """;

  private final EmailSenderPort emailSenderPort;
  private final String destinatario;
  private final Clock reloj;

  public NotificarReporteService(
      EmailSenderPort emailSenderPort, String destinatario, Clock reloj) {
    this.emailSenderPort = emailSenderPort;
    this.destinatario = destinatario;
    this.reloj = reloj;
  }

  public NotificarReporteService(EmailSenderPort emailSenderPort, String destinatario) {
    this(emailSenderPort, destinatario, Clock.systemDefaultZone());
  }

  @Override
  public void notificar(NotificarReporteComando comando) {
    if (destinatario == null || destinatario.isBlank()) {
      throw new NotificacionReporteException(MENSAJE_SIN_DESTINATARIO);
    }
    String fecha = LocalDateTime.now(reloj).format(FORMATO_FECHA);
    String cuerpo = CUERPO.formatted(comando.consulta(), fecha, comando.formato(), comando.registros());
    emailSenderPort.enviar(
        new CorreoNotificacion(destinatario, ASUNTO.formatted(comando.consulta()), cuerpo));
  }
}
