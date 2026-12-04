package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.dto.command.ConsultarCeaComando;
import com.jcaa.udec.collections.application.service.ports.in.ConsultarCeaUseCase;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.ConsultaCea;
import com.jcaa.udec.collections.domain.core.valueobject.GeneroPrograma;
import com.jcaa.udec.collections.domain.core.valueobject.RadioId;
import com.jcaa.udec.collections.domain.core.valueobject.Rfc;
import com.jcaa.udec.collections.domain.port.out.ConsultasCeaPort;

public class ConsultarCeaService implements ConsultarCeaUseCase {
  private final ConsultasCeaPort consultasCeaPort;

  public ConsultarCeaService(ConsultasCeaPort consultasCeaPort) {
    this.consultasCeaPort = consultasCeaPort;
  }

  @Override
  public ResultadoConsulta ejecutar(ConsultarCeaComando comando) {
    ConsultaCea consulta = ConsultaCea.desde(comando.consulta());
    return switch (consulta) {
      case PROGRAMAS_DE_PRODUCTORA ->
          consultasCeaPort.programasDeProductora(new Rfc(comando.parametro()).valor());
      case EMISIONES_DE_RADIO ->
          consultasCeaPort.emisionesDeRadio(new RadioId(comando.parametro()).valor());
      case APROBACION_POR_GENERO ->
          consultasCeaPort.aprobacionPorGenero(GeneroPrograma.desde(comando.parametro()).name());
      case OPERADOR_CON_MAS_PROGRAMAS -> consultasCeaPort.operadorConMasProgramas();
      case CONDUCTORES_POR_GENERO ->
          consultasCeaPort.conductoresPorGenero(GeneroPrograma.desde(comando.parametro()).name());
    };
  }
}
