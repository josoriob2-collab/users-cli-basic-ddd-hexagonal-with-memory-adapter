package com.jcaa.udec.collections.adapter.export;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Construye la ruta del archivo de un reporte: consulta + fecha y hora + extension. */
final class ArchivoReporte {
    private static final DateTimeFormatter MARCA_TIEMPO =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;

    private ArchivoReporte() {
    }

    static Path nueva(Path directorio, ResultadoConsulta resultado, String extension)
            throws IOException {
        Files.createDirectories(directorio);
        String nombre = nombreSeguro(resultado.consulta()) + "_"
                + LocalDateTime.now().format(MARCA_TIEMPO) + "." + extension;
        return directorio.resolve(nombre);
    }

    static String nombreSeguro(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String seguro = sinTildes.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (seguro.length() > LONGITUD_MAXIMA_NOMBRE) {
            seguro = seguro.substring(0, LONGITUD_MAXIMA_NOMBRE);
        }
        return seguro.isEmpty() ? "reporte" : seguro;
    }
}
