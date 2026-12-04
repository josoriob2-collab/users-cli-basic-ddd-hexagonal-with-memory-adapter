package com.jcaa.udec.collections.entrypoint.controller.dto.response;

import java.util.List;

public record ReporteResponse(String consulta, List<String> columnas, List<List<String>> filas) {
    private static final int ANCHO_MAXIMO = 36;
    private static final String SEPARADOR_COLUMNA = " | ";
    private static final String PUNTOS = "...";

    public ReporteResponse {
        columnas = List.copyOf(columnas);
        filas = List.copyOf(filas);
    }

    public boolean estaVacio() {
        return filas.isEmpty();
    }

    @Override
    public String toString() {
        int[] anchos = new int[columnas.size()];
        for (int i = 0; i < anchos.length; i++) {
            anchos[i] = Math.min(ANCHO_MAXIMO, columnas.get(i).length());
        }
        for (List<String> fila : filas) {
            for (int i = 0; i < anchos.length; i++) {
                anchos[i] = Math.max(anchos[i], Math.min(ANCHO_MAXIMO, fila.get(i).length()));
            }
        }
        StringBuilder texto = new StringBuilder();
        texto.append(linea(columnas, anchos)).append(System.lineSeparator());
        texto.append(separador(anchos)).append(System.lineSeparator());
        for (List<String> fila : filas) {
            texto.append(linea(fila, anchos)).append(System.lineSeparator());
        }
        texto.append("(").append(filas.size()).append(" registros)");
        return texto.toString();
    }

    private static String linea(List<String> valores, int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            if (i > 0) {
                linea.append(SEPARADOR_COLUMNA);
            }
            linea.append(String.format("%-" + anchos[i] + "s", recortar(valores.get(i))));
        }
        return linea.toString();
    }

    private static String separador(int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            if (i > 0) {
                linea.append("-+-");
            }
            linea.append("-".repeat(anchos[i]));
        }
        return linea.toString();
    }

    private static String recortar(String valor) {
        if (valor.length() <= ANCHO_MAXIMO) {
            return valor;
        }
        return valor.substring(0, ANCHO_MAXIMO - PUNTOS.length()) + PUNTOS;
    }
}
