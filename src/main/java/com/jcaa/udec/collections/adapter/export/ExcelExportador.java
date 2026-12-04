package com.jcaa.udec.collections.adapter.export;

import com.jcaa.udec.collections.domain.core.exception.ExportacionReporteException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;
import com.jcaa.udec.collections.domain.port.out.ExportadorResultadoPort;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ExcelExportador implements ExportadorResultadoPort {
    private static final int LONGITUD_MAXIMA_HOJA = 31;
    private static final int ANCHO_MAXIMO_COLUMNA = 60;
    private static final int UNIDADES_POR_CARACTER = 256;

    @Override
    public FormatoExportacion formato() {
        return FormatoExportacion.EXCEL;
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        try (Workbook libro = new XSSFWorkbook()) {
            Path archivo = ArchivoReporte.nueva(directorio, resultado, formato().extension());
            CellStyle estiloEncabezado = estiloEncabezado(libro);
            escribirDatos(libro, resultado, estiloEncabezado);
            escribirInformacion(libro, resultado, estiloEncabezado);
            try (OutputStream salida = Files.newOutputStream(archivo)) {
                libro.write(salida);
            }
            return archivo;
        } catch (IOException exception) {
            throw new ExportacionReporteException(exception);
        }
    }

    private static void escribirDatos(Workbook libro, ResultadoConsulta resultado, CellStyle estilo) {
        String titulo = resultado.consulta();
        if (titulo.length() > LONGITUD_MAXIMA_HOJA) {
            titulo = titulo.substring(0, LONGITUD_MAXIMA_HOJA);
        }
        Sheet hoja = libro.createSheet(WorkbookUtil.createSafeSheetName(titulo));
        int totalColumnas = resultado.columnas().size();
        int[] anchos = new int[totalColumnas];

        Row encabezado = hoja.createRow(0);
        for (int i = 0; i < totalColumnas; i++) {
            Cell celda = encabezado.createCell(i);
            celda.setCellValue(resultado.columnas().get(i));
            celda.setCellStyle(estilo);
            anchos[i] = resultado.columnas().get(i).length();
        }
        int numeroFila = 1;
        for (List<Object> fila : resultado.filas()) {
            Row filaExcel = hoja.createRow(numeroFila++);
            for (int i = 0; i < totalColumnas; i++) {
                Object valor = fila.get(i);
                escribirCelda(filaExcel.createCell(i), valor);
                anchos[i] = Math.max(anchos[i], ValorCelda.texto(valor).length());
            }
        }
        for (int i = 0; i < totalColumnas; i++) {
            int caracteres = Math.min(anchos[i] + 2, ANCHO_MAXIMO_COLUMNA);
            hoja.setColumnWidth(i, caracteres * UNIDADES_POR_CARACTER);
        }
        hoja.createFreezePane(0, 1);
    }

    private static void escribirCelda(Cell celda, Object valor) {
        if (valor instanceof BigDecimal decimal) {
            celda.setCellValue(decimal.doubleValue());
        } else if (valor instanceof Number numero) {
            celda.setCellValue(numero.doubleValue());
        } else if (valor instanceof Boolean booleano) {
            celda.setCellValue(booleano);
        } else {
            celda.setCellValue(ValorCelda.texto(valor));
        }
    }

    private static void escribirInformacion(Workbook libro, ResultadoConsulta resultado, CellStyle estilo) {
        Sheet hoja = libro.createSheet("Informacion");
        int fila = 0;
        fila = escribirPar(hoja, fila, "Consulta", resultado.consulta(), estilo);
        fila = escribirPar(hoja, fila, "Generado", LocalDateTime.now().withNano(0).toString(), estilo);
        for (Map.Entry<String, String> parametro : resultado.parametros().entrySet()) {
            fila = escribirPar(hoja, fila, "Parametro " + parametro.getKey(), parametro.getValue(), estilo);
        }
        escribirPar(hoja, fila, "Total de registros", String.valueOf(resultado.totalRegistros()), estilo);
        hoja.setColumnWidth(0, 28 * UNIDADES_POR_CARACTER);
        hoja.setColumnWidth(1, 60 * UNIDADES_POR_CARACTER);
    }

    private static int escribirPar(Sheet hoja, int numeroFila, String etiqueta, String valor, CellStyle estilo) {
        Row fila = hoja.createRow(numeroFila);
        Cell celdaEtiqueta = fila.createCell(0);
        celdaEtiqueta.setCellValue(etiqueta);
        celdaEtiqueta.setCellStyle(estilo);
        fila.createCell(1).setCellValue(valor);
        return numeroFila + 1;
    }

    private static CellStyle estiloEncabezado(Workbook libro) {
        Font fuente = libro.createFont();
        fuente.setBold(true);
        CellStyle estilo = libro.createCellStyle();
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }
}
