package com.jcaa.udec.collections.domain.core.exception;

public class ExportacionReporteException extends RuntimeException {
    private static final String MENSAJE_ERROR = "No fue posible generar el archivo del reporte.";

    public ExportacionReporteException(Throwable causa) {
        super(MENSAJE_ERROR, causa);
    }
}
