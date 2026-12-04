package com.jcaa.udec.collections.domain.core.model;

import com.jcaa.udec.collections.domain.core.exception.DatoInvalidoException;

public record CorreoNotificacion(String destinatario, String asunto, String cuerpo) {
    private static final String MENSAJE_ERROR = "El correo requiere destinatario, asunto y cuerpo.";

    public CorreoNotificacion {
        if (esVacio(destinatario) || esVacio(asunto) || esVacio(cuerpo)) {
            throw new DatoInvalidoException(MENSAJE_ERROR);
        }
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
