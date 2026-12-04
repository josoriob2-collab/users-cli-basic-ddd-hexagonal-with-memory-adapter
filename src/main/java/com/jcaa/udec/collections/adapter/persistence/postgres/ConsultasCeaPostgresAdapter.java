package com.jcaa.udec.collections.adapter.persistence.postgres;

import com.jcaa.udec.collections.domain.core.exception.ConsultaCeaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.core.valueobject.ConsultaCea;
import com.jcaa.udec.collections.domain.port.out.ConsultasCeaPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConsultasCeaPostgresAdapter implements ConsultasCeaPort {
    private static final int SEGUNDOS_MAXIMOS_CONSULTA = 30;

    private static final String SQL_PROGRAMAS_DE_PRODUCTORA = """
            SELECT p.id AS id, p.nombre AS programa, p.genero AS genero, r.nombre AS radio_consorcio
            FROM programa p
            JOIN compania_productora c ON c.rfc = p.consorcio_productora_rfc
            JOIN radio r ON r.id = p.consorcio_radio_id
            WHERE c.rfc = ?
            ORDER BY p.nombre
            """;

    private static final String SQL_EMISIONES_DE_RADIO = """
            SELECT e.id AS id, p.nombre AS programa, e.fecha AS fecha, e.hora_inicio AS hora_inicio,
                   e.duracion_minutos AS duracion_minutos, e.es_repeticion AS es_repeticion
            FROM emision e
            JOIN programa p ON p.id = e.programa_id
            JOIN radio r ON r.id = e.radio_id
            WHERE r.id = ?
            ORDER BY e.fecha, e.hora_inicio, e.id
            """;

    private static final String SQL_APROBACION_POR_GENERO = """
            SELECT p.genero AS genero,
                   COUNT(*) AS encuestas,
                   SUM(en.total_encuestados) AS total_encuestados,
                   SUM(en.aprobaciones) AS aprobaciones,
                   ROUND(100.0 * SUM(en.aprobaciones) / SUM(en.total_encuestados), 2) AS porcentaje_aprobacion
            FROM encuesta en
            JOIN emision e ON e.id = en.emision_id
            JOIN programa p ON p.id = e.programa_id
            WHERE p.genero = ?
            GROUP BY p.genero
            """;

    private static final String SQL_OPERADOR_CON_MAS_PROGRAMAS = """
            SELECT pe.cedula AS cedula, pe.nombre AS operador,
                   COUNT(DISTINCT pa.programa_id) AS programas
            FROM persona pe
            JOIN participacion pa ON pa.persona_cedula = pe.cedula
            WHERE pe.rol = 'OPERADOR'
            GROUP BY pe.cedula, pe.nombre
            HAVING COUNT(DISTINCT pa.programa_id) = (
                SELECT MAX(t.cantidad)
                FROM (SELECT COUNT(DISTINCT pa2.programa_id) AS cantidad
                      FROM participacion pa2
                      JOIN persona p2 ON p2.cedula = pa2.persona_cedula
                      WHERE p2.rol = 'OPERADOR'
                      GROUP BY p2.cedula) t)
            ORDER BY pe.nombre
            """;

    private static final String SQL_CONDUCTORES_POR_GENERO = """
            SELECT pe.cedula AS cedula, pe.nombre AS conductor, p.nombre AS programa
            FROM persona pe
            JOIN participacion pa ON pa.persona_cedula = pe.cedula
            JOIN programa p ON p.id = pa.programa_id
            WHERE pe.rol = 'CONDUCTOR' AND p.genero = ?
            ORDER BY pe.nombre, p.nombre
            """;

    private final ConexionPostgres conexion;

    public ConsultasCeaPostgresAdapter(ConexionPostgres conexion) {
        this.conexion = conexion;
    }

    @Override
    public ResultadoConsulta programasDeProductora(String rfc) {
        return ejecutar(ConsultaCea.PROGRAMAS_DE_PRODUCTORA, SQL_PROGRAMAS_DE_PRODUCTORA,
                Map.of("rfc", rfc), sentencia -> sentencia.setString(1, rfc));
    }

    @Override
    public ResultadoConsulta emisionesDeRadio(String idRadio) {
        int id = ConversorRadioSql.idAEntero(idRadio);
        return ejecutar(ConsultaCea.EMISIONES_DE_RADIO, SQL_EMISIONES_DE_RADIO,
                Map.of("radio", idRadio), sentencia -> sentencia.setInt(1, id));
    }

    @Override
    public ResultadoConsulta aprobacionPorGenero(String genero) {
        return ejecutar(ConsultaCea.APROBACION_POR_GENERO, SQL_APROBACION_POR_GENERO,
                Map.of("genero", genero), sentencia -> sentencia.setString(1, genero));
    }

    @Override
    public ResultadoConsulta operadorConMasProgramas() {
        return ejecutar(ConsultaCea.OPERADOR_CON_MAS_PROGRAMAS, SQL_OPERADOR_CON_MAS_PROGRAMAS,
                Map.of(), sentencia -> { });
    }

    @Override
    public ResultadoConsulta conductoresPorGenero(String genero) {
        return ejecutar(ConsultaCea.CONDUCTORES_POR_GENERO, SQL_CONDUCTORES_POR_GENERO,
                Map.of("genero", genero), sentencia -> sentencia.setString(1, genero));
    }

    private ResultadoConsulta ejecutar(
            ConsultaCea consulta,
            String sql,
            Map<String, String> parametros,
            AsignadorParametros asignador) {
        try (Connection conn = conexion.obtenerConexion();
                PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setQueryTimeout(SEGUNDOS_MAXIMOS_CONSULTA);
            asignador.asignar(sentencia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return leer(consulta, parametros, resultado);
            }
        } catch (SQLException exception) {
            throw new ConsultaCeaException(exception);
        }
    }

    private static ResultadoConsulta leer(
            ConsultaCea consulta, Map<String, String> parametros, ResultSet resultado)
            throws SQLException {
        ResultSetMetaData metadatos = resultado.getMetaData();
        int totalColumnas = metadatos.getColumnCount();
        List<String> columnas = new ArrayList<>();
        for (int i = 1; i <= totalColumnas; i++) {
            columnas.add(metadatos.getColumnLabel(i));
        }
        List<List<Object>> filas = new ArrayList<>();
        while (resultado.next()) {
            List<Object> fila = new ArrayList<>();
            for (int i = 1; i <= totalColumnas; i++) {
                fila.add(convertir(resultado.getObject(i)));
            }
            filas.add(fila);
        }
        return new ResultadoConsulta(consulta.titulo(), new LinkedHashMap<>(parametros), columnas, filas);
    }

    private static Object convertir(Object valor) {
        if (valor instanceof Timestamp marca) {
            return marca.toLocalDateTime();
        }
        if (valor instanceof java.sql.Date fecha) {
            return fecha.toLocalDate();
        }
        if (valor instanceof Time hora) {
            return hora.toLocalTime();
        }
        return valor;
    }

    @FunctionalInterface
    private interface AsignadorParametros {
        void asignar(PreparedStatement sentencia) throws SQLException;
    }
}
