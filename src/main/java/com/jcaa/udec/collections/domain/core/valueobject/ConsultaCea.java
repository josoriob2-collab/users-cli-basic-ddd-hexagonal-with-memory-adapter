package com.jcaa.udec.collections.domain.core.valueobject;

import com.jcaa.udec.collections.domain.core.exception.DatoInvalidoException;

/**
 * Catalogo de consultas del CEA de emisoras que se pueden ejecutar, exportar y notificar.
 * La solicitud del parametro describe el filtro que recibe cada consulta; es null cuando no recibe.
 */
public enum ConsultaCea {
    PROGRAMAS_DE_PRODUCTORA(1, "Programas producidos por una compania productora",
            "RFC de la compania productora"),
    EMISIONES_DE_RADIO(2, "Emisiones de programas realizadas por una radio",
            "ID de la radio"),
    APROBACION_POR_GENERO(3, "Porcentaje de aprobacion de un genero de programa",
            "Genero (periodistico, deportivo, musical, cultural, variedades)"),
    OPERADOR_CON_MAS_PROGRAMAS(4, "Operador que ha participado en mas programas",
            null),
    CONDUCTORES_POR_GENERO(5, "Conductores que han trabajado en programas de un genero",
            "Genero (periodistico, deportivo, musical, cultural, variedades)");

    private static final String MENSAJE_ERROR = "La consulta indicada no existe.";

    private final int codigo;
    private final String titulo;
    private final String solicitudParametro;

    ConsultaCea(int codigo, String titulo, String solicitudParametro) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.solicitudParametro = solicitudParametro;
    }

    public int codigo() {
        return codigo;
    }

    public String titulo() {
        return titulo;
    }

    public boolean requiereParametro() {
        return solicitudParametro != null;
    }

    public String solicitudParametro() {
        return solicitudParametro;
    }

    public static ConsultaCea desde(int codigo) {
        for (ConsultaCea consulta : values()) {
            if (consulta.codigo == codigo) {
                return consulta;
            }
        }
        throw new DatoInvalidoException(MENSAJE_ERROR);
    }
}
