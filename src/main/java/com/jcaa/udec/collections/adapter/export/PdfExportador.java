package com.jcaa.udec.collections.adapter.export;

import com.jcaa.udec.collections.domain.core.exception.ExportacionReporteException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.FormatoExportacion;
import com.jcaa.udec.collections.domain.port.out.ExportadorResultadoPort;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class PdfExportador implements ExportadorResultadoPort {
    private static final PDRectangle PAGINA =
            new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
    private static final float MARGEN = 36f;
    private static final float TAMANO_TITULO = 14f;
    private static final float TAMANO_TEXTO = 9f;
    private static final float ALTO_FILA = 16f;
    private static final float RELLENO_CELDA = 3f;
    private static final int LONGITUD_MAXIMA_COLUMNA = 40;
    private static final int LONGITUD_MINIMA_COLUMNA = 6;
    private static final String PUNTOS = "...";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    /** PDFBox avisa por consola cuando no encuentra fuentes del sistema; no afecta el reporte. */
    private static final List<Logger> REGISTROS_PDFBOX = List.of(
            Logger.getLogger("org.apache.pdfbox.pdmodel.font.PDType1Font"),
            Logger.getLogger("org.apache.pdfbox.pdmodel.font.FontMapperImpl"));

    static {
        REGISTROS_PDFBOX.forEach(registro -> registro.setLevel(Level.SEVERE));
    }

    @Override
    public FormatoExportacion formato() {
        return FormatoExportacion.PDF;
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        Path archivo;
        try (PDDocument documento = new PDDocument()) {
            archivo = ArchivoReporte.nueva(directorio, resultado, formato().extension());
            new Escritor(documento, resultado).escribir();
            documento.save(archivo.toFile());
        } catch (IOException exception) {
            throw new ExportacionReporteException(exception);
        }
        return archivo;
    }

    /** Dibuja el titulo, los datos generales y la tabla paginando cuando no caben mas filas. */
    private static final class Escritor {
        private final PDDocument documento;
        private final ResultadoConsulta resultado;
        private final float[] anchos;
        private PDPageContentStream contenido;
        private float y;

        Escritor(PDDocument documento, ResultadoConsulta resultado) {
            this.documento = documento;
            this.resultado = resultado;
            this.anchos = calcularAnchos(resultado, PAGINA.getWidth() - 2 * MARGEN);
        }

        void escribir() throws IOException {
            try {
                nuevaPagina();
                escribirCabecera();
                escribirEncabezadoTabla();
                for (List<Object> fila : resultado.filas()) {
                    if (y - ALTO_FILA < MARGEN) {
                        nuevaPagina();
                        escribirEncabezadoTabla();
                    }
                    escribirFila(fila, PDType1Font.HELVETICA, false);
                }
            } finally {
                if (contenido != null) {
                    contenido.close();
                }
            }
        }

        private void nuevaPagina() throws IOException {
            if (contenido != null) {
                contenido.close();
            }
            PDPage pagina = new PDPage(PAGINA);
            documento.addPage(pagina);
            contenido = new PDPageContentStream(documento, pagina);
            y = PAGINA.getHeight() - MARGEN;
        }

        private void escribirCabecera() throws IOException {
            texto("Reporte: " + resultado.consulta(), PDType1Font.HELVETICA_BOLD, TAMANO_TITULO, MARGEN, y);
            y -= 20f;
            String general = "Generado: " + LocalDateTime.now().format(FORMATO_FECHA)
                    + "   |   Registros: " + resultado.totalRegistros();
            texto(general, PDType1Font.HELVETICA, TAMANO_TEXTO, MARGEN, y);
            y -= 14f;
            if (!resultado.parametros().isEmpty()) {
                String parametros = resultado.parametros().entrySet().stream()
                        .map((Map.Entry<String, String> e) -> e.getKey() + " = " + e.getValue())
                        .collect(Collectors.joining(", "));
                texto("Parametros: " + parametros, PDType1Font.HELVETICA, TAMANO_TEXTO, MARGEN, y);
                y -= 14f;
            }
            y -= 8f;
        }

        private void escribirEncabezadoTabla() throws IOException {
            contenido.setNonStrokingColor(0.88f, 0.88f, 0.88f);
            contenido.addRect(MARGEN, y - ALTO_FILA + 4f, PAGINA.getWidth() - 2 * MARGEN, ALTO_FILA);
            contenido.fill();
            contenido.setNonStrokingColor(0f, 0f, 0f);
            escribirFila(List.copyOf(resultado.columnas()), PDType1Font.HELVETICA_BOLD, true);
        }

        private void escribirFila(List<?> valores, PDFont fuente, boolean encabezado) throws IOException {
            float x = MARGEN;
            for (int i = 0; i < valores.size(); i++) {
                String texto = encabezado ? String.valueOf(valores.get(i)) : ValorCelda.texto(valores.get(i));
                texto(ajustar(texto, fuente, anchos[i] - 2 * RELLENO_CELDA),
                        fuente, TAMANO_TEXTO, x + RELLENO_CELDA, y - 7f);
                x += anchos[i];
            }
            contenido.setStrokingColor(0.8f, 0.8f, 0.8f);
            contenido.moveTo(MARGEN, y - ALTO_FILA + 4f);
            contenido.lineTo(PAGINA.getWidth() - MARGEN, y - ALTO_FILA + 4f);
            contenido.stroke();
            y -= ALTO_FILA;
        }

        private void texto(String texto, PDFont fuente, float tamano, float x, float posY) throws IOException {
            contenido.beginText();
            contenido.setFont(fuente, tamano);
            contenido.newLineAtOffset(x, posY);
            contenido.showText(sanear(texto, fuente));
            contenido.endText();
        }
    }

    private static float[] calcularAnchos(ResultadoConsulta resultado, float anchoUtil) {
        int columnas = resultado.columnas().size();
        int[] pesos = new int[columnas];
        for (int i = 0; i < columnas; i++) {
            pesos[i] = Math.max(LONGITUD_MINIMA_COLUMNA, resultado.columnas().get(i).length());
        }
        for (List<Object> fila : resultado.filas()) {
            for (int i = 0; i < columnas; i++) {
                int longitud = Math.min(LONGITUD_MAXIMA_COLUMNA, ValorCelda.texto(fila.get(i)).length());
                pesos[i] = Math.max(pesos[i], longitud);
            }
        }
        int suma = 0;
        for (int peso : pesos) {
            suma += peso;
        }
        float[] anchos = new float[columnas];
        for (int i = 0; i < columnas; i++) {
            anchos[i] = anchoUtil * pesos[i] / suma;
        }
        return anchos;
    }

    private static String ajustar(String texto, PDFont fuente, float anchoMaximo) throws IOException {
        String limpio = sanear(texto, fuente);
        if (anchoTexto(limpio, fuente) <= anchoMaximo) {
            return limpio;
        }
        String recortado = limpio;
        while (!recortado.isEmpty() && anchoTexto(recortado + PUNTOS, fuente) > anchoMaximo) {
            recortado = recortado.substring(0, recortado.length() - 1);
        }
        return recortado + PUNTOS;
    }

    private static float anchoTexto(String texto, PDFont fuente) throws IOException {
        return fuente.getStringWidth(texto) / 1000f * TAMANO_TEXTO;
    }

    /** Reemplaza los caracteres que la fuente estandar no puede dibujar para que el PDF no falle. */
    private static String sanear(String texto, PDFont fuente) {
        StringBuilder limpio = new StringBuilder();
        for (char caracter : texto.replace('\n', ' ').replace('\r', ' ').toCharArray()) {
            try {
                fuente.encode(String.valueOf(caracter));
                limpio.append(caracter);
            } catch (IOException | IllegalArgumentException exception) {
                limpio.append('?');
            }
        }
        return limpio.toString();
    }
}
