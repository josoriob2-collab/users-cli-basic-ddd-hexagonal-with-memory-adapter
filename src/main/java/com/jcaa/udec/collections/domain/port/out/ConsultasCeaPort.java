package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

public interface ConsultasCeaPort {
    ResultadoConsulta programasDeProductora(String rfc);

    ResultadoConsulta emisionesDeRadio(String idRadio);

    ResultadoConsulta aprobacionPorGenero(String genero);

    ResultadoConsulta operadorConMasProgramas();

    ResultadoConsulta conductoresPorGenero(String genero);
}
