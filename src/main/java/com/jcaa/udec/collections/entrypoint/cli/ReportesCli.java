package com.jcaa.udec.collections.entrypoint.cli;

import com.jcaa.udec.collections.domain.core.exception.ConsultaCeaException;
import com.jcaa.udec.collections.domain.core.exception.DatoInvalidoException;
import com.jcaa.udec.collections.domain.core.exception.ExportacionReporteException;
import com.jcaa.udec.collections.domain.core.exception.NotificacionReporteException;
import com.jcaa.udec.collections.domain.core.exception.RadioInvalidaException;
import com.jcaa.udec.collections.domain.core.valueobject.ConsultaCea;
import com.jcaa.udec.collections.domain.core.valueobject.GeneroPrograma;
import com.jcaa.udec.collections.domain.core.valueobject.RadioId;
import com.jcaa.udec.collections.domain.core.valueobject.Rfc;
import com.jcaa.udec.collections.entrypoint.controller.ReporteControlador;
import com.jcaa.udec.collections.entrypoint.controller.dto.request.ConsultarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.request.ExportarReportePeticion;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteGeneradoResponse;
import com.jcaa.udec.collections.entrypoint.controller.dto.response.ReporteResponse;

import java.util.Scanner;

public class ReportesCli {
    private static final int OPCION_NOTIFICAR = 6;
    private static final int OPCION_VOLVER = 7;
    private static final String TITULO = "** REPORTES Y NOTIFICACIONES DEL CEA **";
    private static final String SEPARADOR = "- - - - - - - - - ";
    private static final String TEXTO_NOTIFICAR = "6 - Enviar notificacion por correo del ultimo reporte";
    private static final String TEXTO_VOLVER = "7 - Volver al menu principal";
    private static final String TEXTO_SOLICITUD_OPCION = "Ingrese el numero de la opcion: ";
    private static final String TEXTO_ACCIONES = """

            Que desea hacer con este resultado?
            1 - Exportar a JSON
            2 - Exportar a Excel (.xlsx)
            3 - Exportar a PDF
            4 - Enviar notificacion por correo del ultimo reporte
            5 - Volver a la lista de consultas""";
    private static final String PREGUNTA_NOTIFICAR = "Enviar notificacion por correo de este reporte? (s/n): ";
    private static final String MENSAJE_OPCION_INVALIDA = "Opcion [%s] invalida";
    private static final String MENSAJE_PARAMETRO_INVALIDO = "VALOR INVALIDO: ";
    private static final String MENSAJE_ERROR = "ERROR: ";
    private static final String MENSAJE_SIN_REGISTROS = "La consulta no devolvio registros.";
    private static final String MENSAJE_SIN_REPORTE = "Primero exporte un reporte para poder notificarlo.";
    private static final String MENSAJE_EXPORTACION_OK = "Exportacion: OK. Archivo generado: %s";
    private static final String MENSAJE_EXPORTACION_FALLO = "Exportacion: FALLO. %s";
    private static final String MENSAJE_NOTIFICACION_OK = "Notificacion: enviada correctamente.";
    private static final String MENSAJE_NOTIFICACION_FALLO =
            "Notificacion: FALLO. %s%nEl archivo del reporte se conservo en: %s";
    private static final String MARCA_ORDEN_BYTES = "\uFEFF";
    private static final String TEXTO_VACIO = "";
    private static final String RESPUESTA_SI = "s";

    private final ReporteControlador reporteControlador;
    private final Scanner entrada;
    private ReporteGeneradoResponse ultimoReporte;

    public ReportesCli(ReporteControlador reporteControlador, Scanner entrada) {
        this.reporteControlador = reporteControlador;
        this.entrada = entrada;
    }

    public void ejecutarAccion() {
        boolean continuar = true;
        while (continuar) {
            int opcion = obtenerOpcionMenu();
            try {
                if (opcion == OPCION_VOLVER) {
                    continuar = false;
                } else if (opcion == OPCION_NOTIFICAR) {
                    notificarUltimoReporte();
                } else {
                    ejecutarConsulta(ConsultaCea.desde(opcion));
                }
            } catch (ConsultaCeaException
                    | ExportacionReporteException
                    | NotificacionReporteException
                    | DatoInvalidoException
                    | RadioInvalidaException exception) {
                System.out.println(MENSAJE_ERROR + exception.getMessage());
            }
        }
    }

    public int obtenerOpcionMenu() {
        do {
            mostrarMenu();
            String valorIngresado = limpiarEntrada(entrada.nextLine());
            try {
                int opcion = Integer.parseInt(valorIngresado);
                if (opcion >= 1 && opcion <= OPCION_VOLVER) {
                    return opcion;
                }
            } catch (NumberFormatException exception) {
                // El flujo informa el valor invalido y vuelve a mostrar el menu.
            }
            System.out.printf(MENSAJE_OPCION_INVALIDA + "%n", valorIngresado);
        } while (true);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println(TITULO);
        System.out.println(SEPARADOR);
        for (ConsultaCea consulta : ConsultaCea.values()) {
            System.out.println(consulta.codigo() + " - " + consulta.titulo());
        }
        System.out.println(TEXTO_NOTIFICAR);
        System.out.println(TEXTO_VOLVER);
        System.out.print(TEXTO_SOLICITUD_OPCION);
    }

    private void ejecutarConsulta(ConsultaCea consulta) {
        String parametro = capturarParametro(consulta);
        ReporteResponse resultado =
                reporteControlador.consultar(new ConsultarReportePeticion(consulta.codigo(), parametro));
        System.out.println();
        System.out.println(consulta.titulo());
        if (resultado.estaVacio()) {
            System.out.println(MENSAJE_SIN_REGISTROS);
            return;
        }
        System.out.println(resultado);
        ofrecerAcciones(consulta, parametro);
    }

    private void ofrecerAcciones(ConsultaCea consulta, String parametro) {
        boolean continuar = true;
        while (continuar) {
            System.out.println(TEXTO_ACCIONES);
            System.out.print(TEXTO_SOLICITUD_OPCION);
            String valorIngresado = limpiarEntrada(entrada.nextLine());
            switch (valorIngresado) {
                case "1" -> exportar(consulta, parametro, "JSON");
                case "2" -> exportar(consulta, parametro, "EXCEL");
                case "3" -> exportar(consulta, parametro, "PDF");
                case "4" -> notificarUltimoReporte();
                case "5" -> continuar = false;
                default -> System.out.printf(MENSAJE_OPCION_INVALIDA + "%n", valorIngresado);
            }
        }
    }

    private void exportar(ConsultaCea consulta, String parametro, String formato) {
        try {
            ultimoReporte = reporteControlador.exportar(
                    new ExportarReportePeticion(consulta.codigo(), parametro, formato));
        } catch (ConsultaCeaException | ExportacionReporteException exception) {
            System.out.printf(MENSAJE_EXPORTACION_FALLO + "%n", exception.getMessage());
            return;
        }
        System.out.printf(MENSAJE_EXPORTACION_OK + "%n", ultimoReporte.archivo());
        System.out.print(PREGUNTA_NOTIFICAR);
        if (RESPUESTA_SI.equalsIgnoreCase(limpiarEntrada(entrada.nextLine()))) {
            notificarUltimoReporte();
        }
    }

    private void notificarUltimoReporte() {
        if (ultimoReporte == null) {
            System.out.println(MENSAJE_SIN_REPORTE);
            return;
        }
        try {
            reporteControlador.notificar(ultimoReporte);
            System.out.println(MENSAJE_NOTIFICACION_OK);
        } catch (NotificacionReporteException exception) {
            System.out.printf(
                    MENSAJE_NOTIFICACION_FALLO + "%n", exception.getMessage(), ultimoReporte.archivo());
        }
    }

    private String capturarParametro(ConsultaCea consulta) {
        if (!consulta.requiereParametro()) {
            return TEXTO_VACIO;
        }
        do {
            System.out.print(consulta.solicitudParametro() + ": ");
            String valor = limpiarEntrada(entrada.nextLine());
            try {
                validarParametro(consulta, valor);
                return valor;
            } catch (DatoInvalidoException | RadioInvalidaException exception) {
                System.out.println(MENSAJE_PARAMETRO_INVALIDO + parametroInvalido(consulta));
            }
        } while (true);
    }

    private static void validarParametro(ConsultaCea consulta, String valor) {
        switch (consulta) {
            case PROGRAMAS_DE_PRODUCTORA -> new Rfc(valor);
            case EMISIONES_DE_RADIO -> new RadioId(valor);
            case APROBACION_POR_GENERO, CONDUCTORES_POR_GENERO -> GeneroPrograma.desde(valor);
            case OPERADOR_CON_MAS_PROGRAMAS -> { }
        }
    }

    private static String parametroInvalido(ConsultaCea consulta) {
        return switch (consulta) {
            case PROGRAMAS_DE_PRODUCTORA -> "el RFC debe tener 12 o 13 caracteres, por ejemplo PCA120315AB1";
            case EMISIONES_DE_RADIO -> "el id de la radio debe ser un numero entero positivo";
            default -> "el genero debe ser periodistico, deportivo, musical, cultural o variedades";
        };
    }

    private static String limpiarEntrada(String valor) {
        return valor.replace(MARCA_ORDEN_BYTES, TEXTO_VACIO).trim();
    }
}
