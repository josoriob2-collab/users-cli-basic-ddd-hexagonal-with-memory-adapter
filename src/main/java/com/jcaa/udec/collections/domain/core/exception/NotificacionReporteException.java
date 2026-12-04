package com.jcaa.udec.collections.domain.core.exception;

public class NotificacionReporteException extends RuntimeException {
    private static final String MENSAJE_ERROR = "No fue posible enviar la notificacion por correo: %s";

    public NotificacionReporteException(String detalle, Throwable causa) {
        super(MENSAJE_ERROR.formatted(detalle), causa);
    }

    public NotificacionReporteException(String detalle) {
        this(detalle, null);
    }
}
