package com.jcaa.udec.collections.domain.core.exception;

public class ConsultaCeaException extends RuntimeException {
    private static final String MENSAJE_ERROR =
            "No fue posible consultar la base de datos. Verifique la conexion e intente de nuevo.";

    public ConsultaCeaException(Throwable causa) {
        super(MENSAJE_ERROR, causa);
    }
}
