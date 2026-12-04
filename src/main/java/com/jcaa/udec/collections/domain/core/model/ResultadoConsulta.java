package com.jcaa.udec.collections.domain.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resultado tabular de una consulta del CEA. Es el contrato comun que reciben todos los
 * exportadores (Strategy), por eso no depende de ningun formato de salida.
 */
public record ResultadoConsulta(
        String consulta,
        Map<String, String> parametros,
        List<String> columnas,
        List<List<Object>> filas) {

    public ResultadoConsulta {
        parametros = Collections.unmodifiableMap(new LinkedHashMap<>(parametros));
        columnas = List.copyOf(columnas);
        List<List<Object>> copiaFilas = new ArrayList<>();
        for (List<Object> fila : filas) {
            copiaFilas.add(List.copyOf(fila));
        }
        filas = Collections.unmodifiableList(copiaFilas);
    }

    public int totalRegistros() {
        return filas.size();
    }
}
