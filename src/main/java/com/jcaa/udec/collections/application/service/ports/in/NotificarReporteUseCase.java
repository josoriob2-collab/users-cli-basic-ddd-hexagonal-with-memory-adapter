package com.jcaa.udec.collections.application.service.ports.in;

import com.jcaa.udec.collections.application.service.dto.command.NotificarReporteComando;

public interface NotificarReporteUseCase {
  void notificar(NotificarReporteComando comando);
}
