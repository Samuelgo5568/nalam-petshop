package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.TipoServicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones CRUD sobre la tabla tipo_servicio.
 */
public class TipoServicioDAO {

    private static final String COLUMNAS =
            "id_tipo_servicio, nombre_servicio, descripcion, precio_base";

    private static final String SQL_LISTAR =
            "SELECT " + COLUMNAS + " FROM tipo_servicio ORDER BY nombre_servicio";

    private static final String SQL_BUSCAR =
            "SELECT " + COLUMNAS + " FROM tipo_servicio " +
            "WHERE nombre_servicio LIKE ? OR descripcion LIKE ? " +
            "ORDER BY nombre_servicio";

    private static final String SQL_INSERTAR =
            "INSERT INTO tipo_servicio (nombre_servicio, descripcion, precio_base) " +
            "VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE tipo_servicio SET nombre_servicio = ?, descripcion = ?, precio_base = ? " +
            "WHERE id_tipo_servicio = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM tipo_servicio WHERE id_tipo_servicio = ?";

    private static final String SQL_EXISTE_NOMBRE =
            "SELECT 1 FROM tipo_servicio WHERE nombre_servicio = ?";

    public List<TipoServicio> listar() throws SQLException {
        List<TipoServicio> servicios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                servicios.add(mapear(resultado));
            }
        }

        return servicios;
    }

    public List<TipoServicio> buscar(String texto) throws SQLException {
        List<TipoServicio> servicios = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {

            sentencia.setString(1, patron);
            sentencia.setString(2, patron);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    servicios.add(mapear(resultado));
                }
            }
        }

        return servicios;
    }

    public int insertar(TipoServicio servicio) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, servicio);
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    servicio.setIdTipoServicio(llaves.getInt(1));
                    return servicio.getIdTipoServicio();
                }
            }
        }

        return 0;
    }

    public void actualizar(TipoServicio servicio) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, servicio);
            sentencia.setInt(4, servicio.getIdTipoServicio());
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idTipoServicio) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idTipoServicio);
            sentencia.executeUpdate();
        }
    }

    /**
     * Comprueba si el nombre ya existe, excluyendo el servicio que se edita.
     */
    public boolean existeNombre(String nombre, Integer idExcluir) throws SQLException {
        String sql = SQL_EXISTE_NOMBRE
                + (idExcluir == null ? "" : " AND id_tipo_servicio <> ?");

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombre);
            if (idExcluir != null) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private void asignarParametros(PreparedStatement sentencia, TipoServicio servicio)
            throws SQLException {

        sentencia.setString(1, servicio.getNombreServicio());
        sentencia.setString(2, servicio.getDescripcion());
        sentencia.setBigDecimal(3, servicio.getPrecioBase());
    }

    private TipoServicio mapear(ResultSet resultado) throws SQLException {
        TipoServicio servicio = new TipoServicio();
        servicio.setIdTipoServicio(resultado.getInt("id_tipo_servicio"));
        servicio.setNombreServicio(resultado.getString("nombre_servicio"));
        servicio.setDescripcion(resultado.getString("descripcion"));
        servicio.setPrecioBase(resultado.getBigDecimal("precio_base"));
        return servicio;
    }
}
