package com.jcaa.udec.collections.adapter.email;

import java.util.Optional;

/**
 * Configuracion del servidor SMTP (por ejemplo Brevo). Las credenciales se leen de variables de
 * entorno para que nunca queden guardadas en el repositorio.
 */
public record SmtpConfig(
        String host,
        int puerto,
        String usuario,
        String clave,
        String remitente,
        String nombreRemitente,
        boolean autenticar,
        boolean starttls) {

    private static final String VARIABLE_HOST = "CEA_SMTP_HOST";
    private static final String VARIABLE_PUERTO = "CEA_SMTP_PORT";
    private static final String VARIABLE_USUARIO = "CEA_SMTP_USER";
    private static final String VARIABLE_CLAVE = "CEA_SMTP_PASSWORD";
    private static final String VARIABLE_REMITENTE = "CEA_SMTP_FROM";
    private static final String VARIABLE_NOMBRE = "CEA_SMTP_FROM_NAME";
    private static final String VARIABLE_AUTENTICAR = "CEA_SMTP_AUTH";
    private static final String VARIABLE_STARTTLS = "CEA_SMTP_STARTTLS";
    private static final int PUERTO_POR_DEFECTO = 587;
    private static final String NOMBRE_POR_DEFECTO = "Reportes CEA Emisoras";

    public static SmtpConfig desdeEntorno() {
        return new SmtpConfig(
                leer(VARIABLE_HOST, ""),
                leerPuerto(),
                leer(VARIABLE_USUARIO, ""),
                leer(VARIABLE_CLAVE, ""),
                leer(VARIABLE_REMITENTE, ""),
                leer(VARIABLE_NOMBRE, NOMBRE_POR_DEFECTO),
                Boolean.parseBoolean(leer(VARIABLE_AUTENTICAR, "true")),
                Boolean.parseBoolean(leer(VARIABLE_STARTTLS, "true")));
    }

    public boolean estaConfigurado() {
        boolean credenciales = !autenticar || (!usuario.isBlank() && !clave.isBlank());
        return !host.isBlank() && !remitente.isBlank() && credenciales;
    }

    private static String leer(String variable, String valorPorDefecto) {
        return Optional.ofNullable(System.getenv(variable)).orElse(valorPorDefecto);
    }

    private static int leerPuerto() {
        try {
            return Integer.parseInt(leer(VARIABLE_PUERTO, String.valueOf(PUERTO_POR_DEFECTO)).trim());
        } catch (NumberFormatException exception) {
            return PUERTO_POR_DEFECTO;
        }
    }
}
