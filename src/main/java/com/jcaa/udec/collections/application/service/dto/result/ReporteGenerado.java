package com.jcaa.udec.collections.application.service.dto.result;

import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;

import java.nio.file.Path;

public record ReporteGenerado(
    String consulta, FormatoExportacion formato, int registros, Path archivo) {}
