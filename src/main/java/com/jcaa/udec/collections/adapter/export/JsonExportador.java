package com.jcaa.udec.collections.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.udec.collections.domain.core.exception.ExportacionReporteException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;
import com.jcaa.udec.collections.domain.port.out.ExportadorResultadoPort;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonExportador implements ExportadorResultadoPort {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public FormatoExportacion formato() {
        return FormatoExportacion.JSON;
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        try {
            Path archivo = ArchivoReporte.nueva(directorio, resultado, formato().extension());
            mapper.writerWithDefaultPrettyPrinter().writeValue(archivo.toFile(), documento(resultado));
            return archivo;
        } catch (IOException exception) {
            throw new ExportacionReporteException(exception);
        }
    }

    private static Map<String, Object> documento(ResultadoConsulta resultado) {
        Map<String, Object> documento = new LinkedHashMap<>();
        documento.put("consulta", resultado.consulta());
        documento.put("generadoEn", LocalDateTime.now().withNano(0).toString());
        documento.put("parametros", resultado.parametros());
        documento.put("totalRegistros", resultado.totalRegistros());
        List<Map<String, Object>> registros = new ArrayList<>();
        for (List<Object> fila : resultado.filas()) {
            Map<String, Object> registro = new LinkedHashMap<>();
            for (int i = 0; i < resultado.columnas().size(); i++) {
                registro.put(resultado.columnas().get(i), valorJson(fila.get(i)));
            }
            registros.add(registro);
        }
        documento.put("registros", registros);
        return documento;
    }

    private static Object valorJson(Object valor) {
        if (valor instanceof Temporal) {
            return ValorCelda.texto(valor);
        }
        return valor;
    }
}
