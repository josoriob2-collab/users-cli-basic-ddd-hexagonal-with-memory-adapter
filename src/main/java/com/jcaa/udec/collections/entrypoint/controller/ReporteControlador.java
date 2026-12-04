package com.jcaa.udec.collections.entrypoint.controller;

import com.jcaa.udec.collections.entrypoint.controller.dto.request.ConsultarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.request.ExportarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteGeneradoResponse;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteResponse;

public interface ReporteControlador {
    ReporteResponse consultar(ConsultarReportePeticion peticion);

    ReporteGeneradoResponse exportar(ExportarReportePeticion peticion);

    void notificar(ReporteGeneradoResponse reporte);
}
