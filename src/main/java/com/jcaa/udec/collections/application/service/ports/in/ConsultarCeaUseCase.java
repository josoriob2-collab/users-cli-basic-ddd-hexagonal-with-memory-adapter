package com.jcaa.udec.collections.application.service.ports.in;

import com.jcaa.udec.collections.application.service.dto.command.ConsultarCeaComando;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

public interface ConsultarCeaUseCase {
  ResultadoConsulta ejecutar(ConsultarCeaComando comando);
}
