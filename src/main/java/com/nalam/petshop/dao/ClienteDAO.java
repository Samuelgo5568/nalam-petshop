package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla cliente.
 */
public class ClienteDAO {

    private static final String COLUMNAS =
            "id_cliente, identificacion, nombre, apellidos, telefono, direccion, correo";

    private static final String SQL_LISTAR =
            "SELECT " + COLUMNAS + " FROM cliente ORDER BY apellidos, nombre";

    private static final String SQL_BUSCAR =
            "SELECT " + COLUMNAS + " FROM cliente " +
            "WHERE identificacion LIKE ? OR nombre LIKE ? OR apellidos LIKE ? " +
            "   OR telefono LIKE ? OR correo LIKE ? " +
            "ORDER BY apellidos, nombre";

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (identificacion, nombre, apellidos, telefono, direccion, correo) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET identificacion = ?, nombre = ?, apellidos = ?, " +
            "telefono = ?, direccion = ?, correo = ? WHERE id_cliente = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM cliente WHERE id_cliente = ?";

    private static final String SQL_POR_ID =
            "SELECT " + COLUMNAS + " FROM cliente WHERE id_cliente = ?";

    private static final String SQL_EXISTE_IDENTIFICACION =
            "SELECT 1 FROM cliente WHERE identificacion = ?";

    private static final String SQL_EXISTE_CORREO =
            "SELECT 1 FROM cliente WHERE correo = ?";

    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                clientes.add(mapear(resultado));
            }
        }

        return clientes;
    }

    public List<Cliente> buscar(String texto) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {

            for (int i = 1; i <= 5; i++) {
                sentencia.setString(i, patron);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    clientes.add(mapear(resultado));
                }
            }
        }

        return clientes;
    }

    public Optional<Cliente> buscarPorId(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_ID)) {

            sentencia.setInt(1, idCliente);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
        }

        return Optional.empty();
    }

    public int insertar(Cliente cliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, cliente);
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    cliente.setIdCliente(llaves.getInt(1));
                    return cliente.getIdCliente();
                }
            }
        }

        return 0;
    }

    public void actualizar(Cliente cliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, cliente);
            sentencia.setInt(7, cliente.getIdCliente());
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idCliente);
            sentencia.executeUpdate();
        }
    }

    /**
     * Comprueba si la identificacion ya existe, excluyendo el cliente que se edita.
     */
    public boolean existeIdentificacion(String identificacion, Integer idExcluir) throws SQLException {
        String sql = SQL_EXISTE_IDENTIFICACION
                + (idExcluir == null ? "" : " AND id_cliente <> ?");

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, identificacion);
            if (idExcluir != null) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    /**
     * Comprueba si el correo ya existe, excluyendo el cliente que se edita.
     */
    public boolean existeCorreo(String correo, Integer idExcluir) throws SQLException {
        if (correo == null || correo.isBlank()) {
            return false;
        }

        String sql = SQL_EXISTE_CORREO
                + (idExcluir == null ? "" : " AND id_cliente <> ?");

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo);
            if (idExcluir != null) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Cliente cliente) throws SQLException {
        sentencia.setString(1, cliente.getIdentificacion());
        sentencia.setString(2, cliente.getNombre());
        sentencia.setString(3, cliente.getApellidos());
        sentencia.setString(4, cliente.getTelefono());
        sentencia.setString(5, cliente.getDireccion());
        sentencia.setString(6, cliente.getCorreo());
    }

    private Cliente mapear(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(resultado.getInt("id_cliente"));
        cliente.setIdentificacion(resultado.getString("identificacion"));
        cliente.setNombre(resultado.getString("nombre"));
        cliente.setApellidos(resultado.getString("apellidos"));
        cliente.setTelefono(resultado.getString("telefono"));
        cliente.setDireccion(resultado.getString("direccion"));
        cliente.setCorreo(resultado.getString("correo"));
        return cliente;
    }
}
