package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.ResumenServicio;
import com.nalam.petshop.modelo.TotalesConsulta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas de historial, resumen por servicio y totales.
 */
public class ConsultaDAO {

    private static final String SQL_HISTORIAL_BASE = """
            SELECT s.id_servicio_realizado,
                   s.fecha_hora,
                   s.observaciones,
                   c.nombre AS nombre_cliente,
                   c.apellidos AS apellidos_cliente,
                   m.nombre_mascota,
                   t.nombre_servicio,
                   t.precio_base,
                   cp.id_comprobante,
                   cp.total_pagado,
                   u.nombre AS nombre_usuario
            FROM servicio_realizado s
            INNER JOIN mascota m       ON m.id_mascota = s.id_mascota
            INNER JOIN cliente c       ON c.id_cliente = m.id_cliente
            INNER JOIN tipo_servicio t ON t.id_tipo_servicio = s.id_tipo_servicio
            INNER JOIN usuario u       ON u.id_usuario = s.id_usuario
            LEFT JOIN comprobante cp   ON cp.id_servicio_realizado = s.id_servicio_realizado
            """;

    private static final String SQL_RESUMEN_BASE = """
            SELECT t.nombre_servicio,
                   COUNT(DISTINCT s.id_servicio_realizado) AS atenciones,
                   COALESCE(SUM(cp.total_pagado), 0) AS facturado
            FROM tipo_servicio t
            LEFT JOIN servicio_realizado s ON s.id_tipo_servicio = t.id_tipo_servicio
            LEFT JOIN mascota m            ON m.id_mascota = s.id_mascota
            LEFT JOIN comprobante cp       ON cp.id_servicio_realizado = s.id_servicio_realizado
            """;

    private static final String SQL_TOTALES_BASE = """
            SELECT COUNT(DISTINCT s.id_servicio_realizado) AS atenciones,
                   COUNT(DISTINCT cp.id_comprobante) AS comprobantes,
                   COALESCE(SUM(cp.total_pagado), 0) AS facturado
            FROM servicio_realizado s
            INNER JOIN mascota m     ON m.id_mascota = s.id_mascota
            LEFT JOIN comprobante cp ON cp.id_servicio_realizado = s.id_servicio_realizado
            """;

    public List<RegistroHistorial> listarHistorial(Integer idCliente, Integer idMascota)
            throws SQLException {

        StringBuilder sql = new StringBuilder(SQL_HISTORIAL_BASE);
        sql.append(" WHERE 1 = 1");

        if (idCliente != null) {
            sql.append(" AND m.id_cliente = ?");
        }
        if (idMascota != null) {
            sql.append(" AND s.id_mascota = ?");
        }
        sql.append(" ORDER BY s.fecha_hora DESC, s.id_servicio_realizado DESC");

        List<RegistroHistorial> historial = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            int indice = 1;
            if (idCliente != null) {
                sentencia.setInt(indice++, idCliente);
            }
            if (idMascota != null) {
                sentencia.setInt(indice++, idMascota);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    historial.add(mapearHistorial(resultado));
                }
            }
        }

        return historial;
    }

    public List<ResumenServicio> listarResumen(Integer idCliente, Integer idMascota)
            throws SQLException {

        StringBuilder sql = new StringBuilder(SQL_RESUMEN_BASE);

        if (idMascota != null) {
            sql.append(" WHERE s.id_mascota = ?");
        } else if (idCliente != null) {
            sql.append(" WHERE m.id_cliente = ?");
        }

        sql.append("""
                 GROUP BY t.id_tipo_servicio, t.nombre_servicio
                 ORDER BY facturado DESC, t.nombre_servicio
                """);

        List<ResumenServicio> resumen = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            int indice = 1;
            if (idMascota != null) {
                sentencia.setInt(indice++, idMascota);
            } else if (idCliente != null) {
                sentencia.setInt(indice, idCliente);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    ResumenServicio item = new ResumenServicio();
                    item.setNombreServicio(resultado.getString("nombre_servicio"));
                    item.setCantidadAtenciones(resultado.getInt("atenciones"));
                    item.setTotalFacturado(resultado.getBigDecimal("facturado"));
                    resumen.add(item);
                }
            }
        }

        return resumen;
    }

    public TotalesConsulta obtenerTotales(Integer idCliente, Integer idMascota)
            throws SQLException {

        StringBuilder sql = new StringBuilder(SQL_TOTALES_BASE);
        sql.append(" WHERE 1 = 1");

        if (idCliente != null) {
            sql.append(" AND m.id_cliente = ?");
        }
        if (idMascota != null) {
            sql.append(" AND s.id_mascota = ?");
        }

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            int indice = 1;
            if (idCliente != null) {
                sentencia.setInt(indice++, idCliente);
            }
            if (idMascota != null) {
                sentencia.setInt(indice, idMascota);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    BigDecimal facturado = resultado.getBigDecimal("facturado");
                    return new TotalesConsulta(
                            resultado.getInt("atenciones"),
                            resultado.getInt("comprobantes"),
                            facturado == null ? BigDecimal.ZERO : facturado);
                }
            }
        }

        return new TotalesConsulta();
    }

    private RegistroHistorial mapearHistorial(ResultSet resultado) throws SQLException {
        RegistroHistorial registro = new RegistroHistorial();
        registro.setIdServicioRealizado(resultado.getInt("id_servicio_realizado"));
        registro.setFechaHora(resultado.getTimestamp("fecha_hora").toLocalDateTime());
        registro.setObservaciones(resultado.getString("observaciones"));
        registro.setNombreCliente(
                resultado.getString("nombre_cliente") + " "
                        + resultado.getString("apellidos_cliente"));
        registro.setNombreMascota(resultado.getString("nombre_mascota"));
        registro.setNombreServicio(resultado.getString("nombre_servicio"));
        registro.setPrecioBase(resultado.getBigDecimal("precio_base"));
        registro.setNombreUsuario(resultado.getString("nombre_usuario"));

        int idComprobante = resultado.getInt("id_comprobante");
        registro.setIdComprobante(resultado.wasNull() ? null : idComprobante);
        registro.setTotalPagado(resultado.getBigDecimal("total_pagado"));
        return registro;
    }
}
