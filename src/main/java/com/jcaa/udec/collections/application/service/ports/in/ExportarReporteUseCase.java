package com.jcaa.udec.collections.application.service.ports.in;

import com.jcaa.udec.collections.application.service.dto.command.ExportarReporteComando;
import com.jcaa.udec.collections.application.service.dto.result.ReporteGenerado;

public interface ExportarReporteUseCase {
  ReporteGenerado exportar(ExportarReporteComando comando);
}
