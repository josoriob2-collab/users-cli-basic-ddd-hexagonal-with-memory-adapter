package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.dto.command.ConsultarCeaComando;
import com.jcaa.udec.collections.application.service.dto.command.ExportarReporteComando;
import com.jcaa.udec.collections.application.service.dto.result.ReporteGenerado;
import com.jcaa.udec.collections.application.service.ports.in.ConsultarCeaUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ExportarReporteUseCase;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;
import com.jcaa.udec.collections.domain.port.out.ExportadorResultadoPort;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Contexto del patron Strategy: elige el exportador segun el formato pedido.
 */
public class ExportarReporteService implements ExportarReporteUseCase {
  private final ConsultarCeaUseCase consultarCeaUseCase;
  private final Map<FormatoExportacion, ExportadorResultadoPort> exportadores =
      new EnumMap<>(FormatoExportacion.class);
  private final Path directorioSalida;

  public ExportarReporteService(
      ConsultarCeaUseCase consultarCeaUseCase,
      List<ExportadorResultadoPort> estrategias,
      Path directorioSalida) {
    this.consultarCeaUseCase = consultarCeaUseCase;
    this.directorioSalida = directorioSalida;
    for (ExportadorResultadoPort estrategia : estrategias) {
      exportadores.put(estrategia.formato(), estrategia);
    }
  }

  @Override
  public ReporteGenerado exportar(ExportarReporteComando comando) {
    FormatoExportacion formato = FormatoExportacion.desde(comando.formato());
    ExportadorResultadoPort exportador = exportadores.get(formato);
    if (exportador == null) {
      throw new IllegalStateException("No hay exportador configurado para " + formato.etiqueta());
    }
    ResultadoConsulta resultado =
        consultarCeaUseCase.ejecutar(new ConsultarCeaComando(comando.consulta(), comando.parametro()));
    Path archivo = exportador.exportar(resultado, directorioSalida);
    return new ReporteGenerado(resultado.consulta(), formato, resultado.totalRegistros(), archivo);
  }
}
