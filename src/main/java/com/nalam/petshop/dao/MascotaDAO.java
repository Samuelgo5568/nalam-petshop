package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.Mascota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones CRUD sobre la tabla mascota.
 */
public class MascotaDAO {

    private static final String SELECT_BASE = """
            SELECT m.id_mascota,
                   m.nombre_mascota,
                   m.especie,
                   m.raza,
                   m.edad,
                   m.id_cliente,
                   c.nombre AS nombre_cliente,
                   c.apellidos AS apellidos_cliente
            FROM mascota m
            INNER JOIN cliente c ON c.id_cliente = m.id_cliente
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO mascota (nombre_mascota, especie, raza, edad, id_cliente)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE mascota
            SET nombre_mascota = ?, especie = ?, raza = ?, edad = ?, id_cliente = ?
            WHERE id_mascota = ?
            """;

    private static final String SQL_ELIMINAR =
            "DELETE FROM mascota WHERE id_mascota = ?";

    /**
     * Lista todas las mascotas con el nombre completo de su dueño.
     */
    public List<Mascota> listar() throws SQLException {
        return buscar(null, null);
    }

    /**
     * Lista las mascotas de un cliente específico.
     */
    public List<Mascota> listarPorCliente(int idCliente) throws SQLException {
        return buscar(null, idCliente);
    }

    /**
     * Busca mascotas por nombre, especie, raza o datos del dueño.
     * Si idCliente no es nulo, restringe el resultado a ese cliente.
     */
    public List<Mascota> buscar(String texto, Integer idCliente) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        sql.append(" WHERE 1 = 1");

        boolean filtrarTexto = texto != null && !texto.isBlank();
        if (idCliente != null) {
            sql.append(" AND m.id_cliente = ?");
        }
        if (filtrarTexto) {
            sql.append("""
                     AND (m.nombre_mascota LIKE ?
                       OR m.especie LIKE ?
                       OR m.raza LIKE ?
                       OR c.nombre LIKE ?
                       OR c.apellidos LIKE ?
                       OR c.identificacion LIKE ?)
                    """);
        }
        sql.append(" ORDER BY c.apellidos, c.nombre, m.nombre_mascota");

        List<Mascota> mascotas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            int indice = 1;
            if (idCliente != null) {
                sentencia.setInt(indice++, idCliente);
            }
            if (filtrarTexto) {
                String patron = "%" + texto.trim() + "%";
                for (int i = 0; i < 6; i++) {
                    sentencia.setString(indice++, patron);
                }
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    mascotas.add(mapear(resultado));
                }
            }
        }

        return mascotas;
    }

    public int insertar(Mascota mascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, mascota);
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    mascota.setIdMascota(llaves.getInt(1));
                    return mascota.getIdMascota();
                }
            }
        }

        return 0;
    }

    public void actualizar(Mascota mascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, mascota);
            sentencia.setInt(6, mascota.getIdMascota());
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idMascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idMascota);
            sentencia.executeUpdate();
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Mascota mascota)
            throws SQLException {

        sentencia.setString(1, mascota.getNombreMascota());
        sentencia.setString(2, mascota.getEspecie());
        sentencia.setString(3, mascota.getRaza());

        if (mascota.getEdad() == null) {
            sentencia.setNull(4, java.sql.Types.INTEGER);
        } else {
            sentencia.setInt(4, mascota.getEdad());
        }

        sentencia.setInt(5, mascota.getIdCliente());
    }

    private Mascota mapear(ResultSet resultado) throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setIdMascota(resultado.getInt("id_mascota"));
        mascota.setNombreMascota(resultado.getString("nombre_mascota"));
        mascota.setEspecie(resultado.getString("especie"));
        mascota.setRaza(resultado.getString("raza"));

        int edad = resultado.getInt("edad");
        mascota.setEdad(resultado.wasNull() ? null : edad);

        mascota.setIdCliente(resultado.getInt("id_cliente"));
        mascota.setNombreCliente(
                resultado.getString("nombre_cliente") + " "
                        + resultado.getString("apellidos_cliente"));
        return mascota;
    }
}
