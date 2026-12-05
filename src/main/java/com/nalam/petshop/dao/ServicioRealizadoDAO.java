package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.ServicioRealizado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones sobre la tabla servicio_realizado y sus consultas de historial.
 */
public class ServicioRealizadoDAO {

    private static final String SELECT_BASE = """
            SELECT s.id_servicio_realizado,
                   s.fecha_hora,
                   s.observaciones,
                   s.id_mascota,
                   s.id_usuario,
                   s.id_tipo_servicio,
                   m.nombre_mascota,
                   c.nombre AS nombre_cliente,
                   c.apellidos AS apellidos_cliente,
                   t.nombre_servicio,
                   t.precio_base,
                   u.nombre AS nombre_usuario
            FROM servicio_realizado s
            INNER JOIN mascota m       ON m.id_mascota = s.id_mascota
            INNER JOIN cliente c       ON c.id_cliente = m.id_cliente
            INNER JOIN tipo_servicio t ON t.id_tipo_servicio = s.id_tipo_servicio
            INNER JOIN usuario u       ON u.id_usuario = s.id_usuario
            """;

    private static final String SQL_LISTAR_POR_MASCOTA =
            SELECT_BASE + " WHERE s.id_mascota = ? ORDER BY s.fecha_hora DESC";

    private static final String SQL_LISTAR_SIN_COMPROBANTE =
            SELECT_BASE
                    + " WHERE NOT EXISTS ("
                    + "   SELECT 1 FROM comprobante cp"
                    + "   WHERE cp.id_servicio_realizado = s.id_servicio_realizado"
                    + " )"
                    + " ORDER BY s.fecha_hora DESC";

    private static final String SQL_INSERTAR = """
            INSERT INTO servicio_realizado
                (fecha_hora, observaciones, id_mascota, id_usuario, id_tipo_servicio)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR_OBSERVACIONES = """
            UPDATE servicio_realizado
            SET observaciones = ?
            WHERE id_servicio_realizado = ?
            """;

    private static final String SQL_ELIMINAR =
            "DELETE FROM servicio_realizado WHERE id_servicio_realizado = ?";

    public List<ServicioRealizado> listarPorMascota(int idMascota) throws SQLException {
        List<ServicioRealizado> servicios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_POR_MASCOTA)) {

            sentencia.setInt(1, idMascota);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    servicios.add(mapear(resultado));
                }
            }
        }

        return servicios;
    }

    /**
     * Lista las atenciones que todavía no tienen comprobante.
     */
    public List<ServicioRealizado> listarSinComprobante() throws SQLException {
        List<ServicioRealizado> servicios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_LISTAR_SIN_COMPROBANTE);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                servicios.add(mapear(resultado));
            }
        }

        return servicios;
    }

    public int contarDelDia() throws SQLException {
        String sql = "SELECT COUNT(*) FROM servicio_realizado "
                + "WHERE DATE(fecha_hora) = CURDATE()";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }

        return 0;
    }

    public int insertar(ServicioRealizado servicio) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            LocalDateTime fecha = servicio.getFechaHora() == null
                    ? LocalDateTime.now()
                    : servicio.getFechaHora();

            sentencia.setTimestamp(1, Timestamp.valueOf(fecha));
            sentencia.setString(2, servicio.getObservaciones());
            sentencia.setInt(3, servicio.getIdMascota());
            sentencia.setInt(4, servicio.getIdUsuario());
            sentencia.setInt(5, servicio.getIdTipoServicio());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    servicio.setIdServicioRealizado(llaves.getInt(1));
                    servicio.setFechaHora(fecha);
                    return servicio.getIdServicioRealizado();
                }
            }
        }

        return 0;
    }

    public void actualizarObservaciones(int idServicioRealizado, String observaciones)
            throws SQLException {

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_ACTUALIZAR_OBSERVACIONES)) {

            sentencia.setString(1, observaciones);
            sentencia.setInt(2, idServicioRealizado);
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idServicioRealizado) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idServicioRealizado);
            sentencia.executeUpdate();
        }
    }

    private ServicioRealizado mapear(ResultSet resultado) throws SQLException {
        ServicioRealizado servicio = new ServicioRealizado();
        servicio.setIdServicioRealizado(resultado.getInt("id_servicio_realizado"));
        servicio.setFechaHora(resultado.getTimestamp("fecha_hora").toLocalDateTime());
        servicio.setObservaciones(resultado.getString("observaciones"));
        servicio.setIdMascota(resultado.getInt("id_mascota"));
        servicio.setIdUsuario(resultado.getInt("id_usuario"));
        servicio.setIdTipoServicio(resultado.getInt("id_tipo_servicio"));
        servicio.setNombreMascota(resultado.getString("nombre_mascota"));
        servicio.setNombreCliente(
                resultado.getString("nombre_cliente") + " "
                        + resultado.getString("apellidos_cliente"));
        servicio.setNombreServicio(resultado.getString("nombre_servicio"));
        servicio.setPrecioBase(resultado.getBigDecimal("precio_base"));
        servicio.setNombreUsuario(resultado.getString("nombre_usuario"));
        return servicio;
    }
}
