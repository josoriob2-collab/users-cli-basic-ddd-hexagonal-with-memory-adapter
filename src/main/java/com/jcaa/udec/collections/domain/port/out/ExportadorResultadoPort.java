package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;

import java.nio.file.Path;

/**
 * Contrato comun del patron Strategy: cada formato (JSON, Excel, PDF) tiene su exportador.
 */
public interface ExportadorResultadoPort {
    FormatoExportacion formato();

    Path exportar(ResultadoConsulta resultado, Path directorio);
}
