package com.jcaa.udec.collections.adapter.export;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Convierte los valores de una fila a texto legible para los formatos que no son numericos. */
final class ValorCelda {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private ValorCelda() {
    }

    static String texto(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof Boolean booleano) {
            return booleano ? "Si" : "No";
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (valor instanceof LocalDate fecha) {
            return fecha.toString();
        }
        if (valor instanceof LocalTime hora) {
            return hora.format(FORMATO_HORA);
        }
        if (valor instanceof LocalDateTime fechaHora) {
            return fechaHora.toString();
        }
        return valor.toString();
    }
}
