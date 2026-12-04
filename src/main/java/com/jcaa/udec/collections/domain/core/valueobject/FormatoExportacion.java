package com.jcaa.udec.collections.domain.core.valueobject;

import com.jcaa.udec.collections.domain.core.exception.DatoInvalidoException;

import java.util.Locale;
import java.util.Objects;

public enum FormatoExportacion {
    JSON("json", "JSON"),
    EXCEL("xlsx", "Excel"),
    PDF("pdf", "PDF");

    private static final String MENSAJE_ERROR = "El formato debe ser JSON, Excel o PDF.";
    private static final String ALIAS_EXCEL = "XLSX";

    private final String extension;
    private final String etiqueta;

    FormatoExportacion(String extension, String etiqueta) {
        this.extension = extension;
        this.etiqueta = etiqueta;
    }

    public String extension() {
        return extension;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public static FormatoExportacion desde(String valor) {
        if (Objects.isNull(valor) || valor.isBlank()) {
            throw new DatoInvalidoException(MENSAJE_ERROR);
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        if (ALIAS_EXCEL.equals(normalizado)) {
            return EXCEL;
        }
        for (FormatoExportacion formato : values()) {
            if (formato.name().equals(normalizado)) {
                return formato;
            }
        }
        throw new DatoInvalidoException(MENSAJE_ERROR);
    }
}
