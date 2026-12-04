package com.jcaa.udec.collections.entrypoint.controller;

import com.jcaa.udec.collections.application.service.dto.command.ConsultarCeaComando;
import com.jcaa.udec.collections.application.service.dto.command.ExportarReporteComando;
import com.jcaa.udec.collections.application.service.dto.command.NotificarReporteComando;
import com.jcaa.udec.collections.application.service.ports.in.ConsultarCeaUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ExportarReporteUseCase;
import com.jcaa.udec.collections.application.service.ports.in.NotificarReporteUseCase;
import com.jcaa.udec.collections.entrypoint.controller.dto.request.ConsultarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.request.ExportarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteGeneradoResponse;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteResponse;
import com.jcaa.udec.collections.entrypoint.controller.mapper.ReporteResponseMapper;

public class ReporteControladorImpl implements ReporteControlador {
    private final ConsultarCeaUseCase consultarCeaUseCase;
    private final ExportarReporteUseCase exportarReporteUseCase;
    private final NotificarReporteUseCase notificarReporteUseCase;

    public ReporteControladorImpl(
            ConsultarCeaUseCase consultarCeaUseCase,
            ExportarReporteUseCase exportarReporteUseCase,
            NotificarReporteUseCase notificarReporteUseCase) {
        this.consultarCeaUseCase = consultarCeaUseCase;
        this.exportarReporteUseCase = exportarReporteUseCase;
        this.notificarReporteUseCase = notificarReporteUseCase;
    }

    @Override
    public ReporteResponse consultar(ConsultarReportePeticion peticion) {
        ConsultarCeaComando comando = new ConsultarCeaComando(peticion.consulta(), peticion.parametro());
        return ReporteResponseMapper.mapearAResponse(consultarCeaUseCase.ejecutar(comando));
    }

    @Override
    public ReporteGeneradoResponse exportar(ExportarReportePeticion peticion) {
        ExportarReporteComando comando =
                new ExportarReporteComando(peticion.consulta(), peticion.parametro(), peticion.formato());
        return ReporteResponseMapper.mapearAResponse(exportarReporteUseCase.exportar(comando));
    }

    @Override
    public void notificar(ReporteGeneradoResponse reporte) {
        notificarReporteUseCase.notificar(
                new NotificarReporteComando(reporte.consulta(), reporte.formato(), reporte.registros()));
    }
}
