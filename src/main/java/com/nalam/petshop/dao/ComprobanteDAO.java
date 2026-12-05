package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.Comprobante;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones sobre la tabla comprobante y sus consultas completas.
 */
public class ComprobanteDAO {

    private static final String SELECT_BASE = """
            SELECT cp.id_comprobante,
                   cp.fecha_emision,
                   cp.total_pagado,
                   cp.id_servicio_realizado,
                   s.fecha_hora AS fecha_servicio,
                   c.identificacion AS identificacion_cliente,
                   c.nombre AS nombre_cliente,
                   c.apellidos AS apellidos_cliente,
                   m.nombre_mascota,
                   t.nombre_servicio,
                   t.descripcion AS descripcion_servicio,
                   t.precio_base,
                   u.nombre AS nombre_usuario
            FROM comprobante cp
            INNER JOIN servicio_realizado s ON s.id_servicio_realizado = cp.id_servicio_realizado
            INNER JOIN mascota m            ON m.id_mascota = s.id_mascota
            INNER JOIN cliente c            ON c.id_cliente = m.id_cliente
            INNER JOIN tipo_servicio t      ON t.id_tipo_servicio = s.id_tipo_servicio
            INNER JOIN usuario u             ON u.id_usuario = s.id_usuario
            """;

    private static final String SQL_LISTAR =
            SELECT_BASE + " ORDER BY cp.fecha_emision DESC";

    private static final String SQL_LISTAR_POR_CLIENTE =
            SELECT_BASE
                    + " WHERE c.id_cliente = ?"
                    + " ORDER BY cp.fecha_emision DESC";

    private static final String SQL_BUSCAR = SELECT_BASE + """
             WHERE c.nombre LIKE ?
                OR c.apellidos LIKE ?
                OR c.identificacion LIKE ?
                OR m.nombre_mascota LIKE ?
                OR t.nombre_servicio LIKE ?
                OR CAST(cp.id_comprobante AS CHAR) LIKE ?
             ORDER BY cp.fecha_emision DESC
            """;

    private static final String SQL_POR_ID =
            SELECT_BASE + " WHERE cp.id_comprobante = ?";

    private static final String SQL_INSERTAR = """
            INSERT INTO comprobante (fecha_emision, total_pagado, id_servicio_realizado)
            VALUES (CURRENT_TIMESTAMP, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR_TOTAL = """
            UPDATE comprobante
            SET total_pagado = ?
            WHERE id_comprobante = ?
            """;

    private static final String SQL_ELIMINAR =
            "DELETE FROM comprobante WHERE id_comprobante = ?";

    private static final String SQL_EXISTE_POR_SERVICIO =
            "SELECT 1 FROM comprobante WHERE id_servicio_realizado = ?";

    public List<Comprobante> listar() throws SQLException {
        List<Comprobante> comprobantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                comprobantes.add(mapear(resultado));
            }
        }

        return comprobantes;
    }

    public List<Comprobante> listarPorCliente(int idCliente) throws SQLException {
        List<Comprobante> comprobantes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_LISTAR_POR_CLIENTE)) {

            sentencia.setInt(1, idCliente);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    comprobantes.add(mapear(resultado));
                }
            }
        }

        return comprobantes;
    }

    public List<Comprobante> buscar(String texto) throws SQLException {
        List<Comprobante> comprobantes = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {

            for (int i = 1; i <= 6; i++) {
                sentencia.setString(i, patron);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    comprobantes.add(mapear(resultado));
                }
            }
        }

        return comprobantes;
    }

    public Optional<Comprobante> buscarPorId(int idComprobante) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_ID)) {

            sentencia.setInt(1, idComprobante);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
        }

        return Optional.empty();
    }

    public int insertar(Comprobante comprobante) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setBigDecimal(1, comprobante.getTotalPagado());
            sentencia.setInt(2, comprobante.getIdServicioRealizado());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    comprobante.setIdComprobante(llaves.getInt(1));
                    return comprobante.getIdComprobante();
                }
            }
        }

        return 0;
    }

    public void actualizarTotal(int idComprobante, BigDecimal total) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_TOTAL)) {

            sentencia.setBigDecimal(1, total);
            sentencia.setInt(2, idComprobante);
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idComprobante) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idComprobante);
            sentencia.executeUpdate();
        }
    }

    public boolean existeParaServicio(int idServicioRealizado) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_EXISTE_POR_SERVICIO)) {

            sentencia.setInt(1, idServicioRealizado);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private Comprobante mapear(ResultSet resultado) throws SQLException {
        Comprobante comprobante = new Comprobante();
        comprobante.setIdComprobante(resultado.getInt("id_comprobante"));
        comprobante.setFechaEmision(resultado.getTimestamp("fecha_emision").toLocalDateTime());
        comprobante.setTotalPagado(resultado.getBigDecimal("total_pagado"));
        comprobante.setIdServicioRealizado(resultado.getInt("id_servicio_realizado"));

        java.sql.Timestamp fechaServicio = resultado.getTimestamp("fecha_servicio");
        LocalDateTime fecha = fechaServicio == null ? null : fechaServicio.toLocalDateTime();
        comprobante.setFechaServicio(fecha);

        comprobante.setIdentificacionCliente(resultado.getString("identificacion_cliente"));
        comprobante.setNombreCliente(
                resultado.getString("nombre_cliente") + " "
                        + resultado.getString("apellidos_cliente"));
        comprobante.setNombreMascota(resultado.getString("nombre_mascota"));
        comprobante.setNombreServicio(resultado.getString("nombre_servicio"));
        comprobante.setDescripcionServicio(resultado.getString("descripcion_servicio"));
        comprobante.setPrecioBase(resultado.getBigDecimal("precio_base"));
        comprobante.setNombreUsuario(resultado.getString("nombre_usuario"));
        return comprobante;
    }
}
