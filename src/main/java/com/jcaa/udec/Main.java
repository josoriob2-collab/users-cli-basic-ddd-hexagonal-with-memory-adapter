package com.jcaa.udec;

import com.jcaa.udec.collections.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.udec.collections.adapter.email.SmtpConfig;
import com.jcaa.udec.collections.adapter.export.ExcelExportador;
import com.jcaa.udec.collections.adapter.export.JsonExportador;
import com.jcaa.udec.collections.adapter.export.PdfExportador;
import com.jcaa.udec.collections.adapter.persistence.memory.GuardarUsuarioAdapter;
import com.jcaa.udec.collections.adapter.persistence.memory.ObtenerUsuariosAdapter;
import com.jcaa.udec.collections.adapter.persistence.postgres.ActualizarRadioPostgresAdapter;
import com.jcaa.udec.collections.adapter.persistence.postgres.ConexionPostgres;
import com.jcaa.udec.collections.adapter.persistence.postgres.ConsultasCeaPostgresAdapter;
import com.jcaa.udec.collections.adapter.persistence.postgres.EliminarRadioPostgresAdapter;
import com.jcaa.udec.collections.adapter.persistence.postgres.GuardarRadioPostgresAdapter;
import com.jcaa.udec.collections.adapter.persistence.postgres.ObtenerRadiosPostgresAdapter;
import com.jcaa.udec.collections.application.service.ActualizarRadioService;
import com.jcaa.udec.collections.application.service.AgregarRadioService;
import com.jcaa.udec.collections.application.service.AgregarUsuarioService;
import com.jcaa.udec.collections.application.service.ConsultarCeaService;
import com.jcaa.udec.collections.application.service.EliminarRadioService;
import com.jcaa.udec.collections.application.service.ExportarReporteService;
import com.jcaa.udec.collections.application.service.NotificarReporteService;
import com.jcaa.udec.collections.application.service.ObtenerRadiosService;
import com.jcaa.udec.collections.application.service.ObtenerUsuariosService;
import com.jcaa.udec.collections.application.service.ports.in.ActualizarRadioUseCase;
import com.jcaa.udec.collections.application.service.ports.in.AgregarRadioUseCase;
import com.jcaa.udec.collections.application.service.ports.in.AgregarUsuarioUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ConsultarCeaUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ExportarReporteUseCase;
import com.jcaa.udec.collections.application.service.ports.in.NotificarReporteUseCase;
import com.jcaa.udec.collections.application.service.ports.in.EliminarRadioUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ObtenerRadioUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ObtenerUsuarioUseCase;
import com.jcaa.udec.collections.domain.port.out.ActualizarRadioPort;
import com.jcaa.udec.collections.domain.port.out.ConsultasCeaPort;
import com.jcaa.udec.collections.domain.port.out.EmailSenderPort;
import com.jcaa.udec.collections.domain.port.out.EliminarRadioPort;
import com.jcaa.udec.collections.domain.port.out.GuardarRadioPort;
import com.jcaa.udec.collections.domain.port.out.GuardarUsuarioPort;
import com.jcaa.udec.collections.domain.port.out.ObtenerRadiosPort;
import com.jcaa.udec.collections.domain.port.out.ObtenerUsuariosPort;
import com.jcaa.udec.collections.entrypoint.cli.GuiCli;
import com.jcaa.udec.collections.entrypoint.cli.ReportesCli;
import com.jcaa.udec.collections.entrypoint.controller.RadioControlador;
import com.jcaa.udec.collections.entrypoint.controller.RadioControladorImpl;
import com.jcaa.udec.collections.entrypoint.controller.ReporteControlador;
import com.jcaa.udec.collections.entrypoint.controller.ReporteControladorImpl;
import com.jcaa.udec.collections.entrypoint.controller.UsuarioControlador;
import com.jcaa.udec.collections.entrypoint.controller.UsuarioControladorImpl;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final String VARIABLE_DESTINATARIO = "CEA_REPORTE_DESTINATARIO";
    private static final String VARIABLE_DIRECTORIO = "CEA_REPORTES_DIR";
    private static final String DIRECTORIO_POR_DEFECTO = "reportes";

    public static void main(String[] args) {
        GuardarUsuarioPort guardarUsuarioPort = new GuardarUsuarioAdapter();
        ObtenerUsuariosPort obtenerUsuariosPort = new ObtenerUsuariosAdapter();
        AgregarUsuarioUseCase agregarUsuarioUseCase = new AgregarUsuarioService(guardarUsuarioPort);
        ObtenerUsuarioUseCase obtenerUsuarioUseCase = new ObtenerUsuariosService(obtenerUsuariosPort);
        UsuarioControlador usuarioControlador =
                new UsuarioControladorImpl(agregarUsuarioUseCase, obtenerUsuarioUseCase);

        ConexionPostgres conexionPostgres = ConexionPostgres.desdeEntorno();
        GuardarRadioPort guardarRadioPort = new GuardarRadioPostgresAdapter(conexionPostgres);
        ObtenerRadiosPort obtenerRadiosPort = new ObtenerRadiosPostgresAdapter(conexionPostgres);
        ActualizarRadioPort actualizarRadioPort = new ActualizarRadioPostgresAdapter(conexionPostgres);
        EliminarRadioPort eliminarRadioPort = new EliminarRadioPostgresAdapter(conexionPostgres);
        AgregarRadioUseCase agregarRadioUseCase = new AgregarRadioService(guardarRadioPort);
        ObtenerRadioUseCase obtenerRadioUseCase = new ObtenerRadiosService(obtenerRadiosPort);
        ActualizarRadioUseCase actualizarRadioUseCase = new ActualizarRadioService(actualizarRadioPort);
        EliminarRadioUseCase eliminarRadioUseCase = new EliminarRadioService(eliminarRadioPort);
        RadioControlador radioControlador = new RadioControladorImpl(
                agregarRadioUseCase, obtenerRadioUseCase, actualizarRadioUseCase, eliminarRadioUseCase);

        ConsultasCeaPort consultasCeaPort = new ConsultasCeaPostgresAdapter(conexionPostgres);
        ConsultarCeaUseCase consultarCeaUseCase = new ConsultarCeaService(consultasCeaPort);
        ExportarReporteUseCase exportarReporteUseCase = new ExportarReporteService(
                consultarCeaUseCase,
                List.of(new JsonExportador(), new ExcelExportador(), new PdfExportador()),
                Path.of(leerVariable(VARIABLE_DIRECTORIO, DIRECTORIO_POR_DEFECTO)));
        EmailSenderPort emailSenderPort = new JavaMailEmailSenderAdapter(SmtpConfig.desdeEntorno());
        NotificarReporteUseCase notificarReporteUseCase =
                new NotificarReporteService(emailSenderPort, leerVariable(VARIABLE_DESTINATARIO, ""));
        ReporteControlador reporteControlador = new ReporteControladorImpl(
                consultarCeaUseCase, exportarReporteUseCase, notificarReporteUseCase);

        Scanner entrada = new Scanner(System.in);
        ReportesCli reportesCli = new ReportesCli(reporteControlador, entrada);
        GuiCli guiCli = new GuiCli(usuarioControlador, radioControlador, reportesCli, entrada);
        guiCli.ejecutarAccion();
    }

    private static String leerVariable(String nombre, String valorPorDefecto) {
        return Optional.ofNullable(System.getenv(nombre)).orElse(valorPorDefecto);
    }
}
