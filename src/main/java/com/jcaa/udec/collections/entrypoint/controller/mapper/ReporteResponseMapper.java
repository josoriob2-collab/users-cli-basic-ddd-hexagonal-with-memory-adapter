package com.jcaa.udec.collections.entrypoint.controller.mapper;

import com.jcaa.udec.collections.application.service.dto.result.ReporteGenerado;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteGeneradoResponse;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteResponse;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class ReporteResponseMapper {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private ReporteResponseMapper() {
    }

    public static ReporteResponse mapearAResponse(ResultadoConsulta resultado) {
        List<List<String>> filas = new ArrayList<>();
        for (List<Object> fila : resultado.filas()) {
            List<String> texto = new ArrayList<>();
            for (Object valor : fila) {
                texto.add(aTexto(valor));
            }
            filas.add(texto);
        }
        return new ReporteResponse(resultado.consulta(), resultado.columnas(), filas);
    }

    public static ReporteGeneradoResponse mapearAResponse(ReporteGenerado generado) {
        return new ReporteGeneradoResponse(
                generado.consulta(),
                generado.formato().etiqueta(),
                generado.registros(),
                generado.archivo().toAbsolutePath().toString());
    }

    private static String aTexto(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof Boolean booleano) {
            return booleano ? "Si" : "No";
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (valor instanceof LocalTime hora) {
            return hora.format(FORMATO_HORA);
        }
        return valor.toString();
    }
}
