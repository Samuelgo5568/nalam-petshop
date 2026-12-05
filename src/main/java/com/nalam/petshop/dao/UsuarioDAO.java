package com.nalam.petshop.dao;

import com.nalam.petshop.modelo.Rol;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Operaciones de acceso a datos de la tabla usuario.
 */
public class UsuarioDAO {

    private static final String SELECT_BASE = """
            SELECT u.id_usuario,
                   u.nombre,
                   u.correo,
                   u.id_rol,
                   u.id_cliente,
                   r.nombre_rol,
                   c.nombre AS nombre_cliente,
                   c.apellidos AS apellidos_cliente
            FROM usuario u
            INNER JOIN rol r ON r.id_rol = u.id_rol
            LEFT JOIN cliente c ON c.id_cliente = u.id_cliente
            """;

    private static final String SQL_AUTENTICAR = SELECT_BASE + """
            WHERE u.correo = ?
              AND u.contrasena = ?
            """;

    private static final String SQL_LISTAR = SELECT_BASE + " ORDER BY u.nombre";

    private static final String SQL_BUSCAR = SELECT_BASE + """
             WHERE u.nombre LIKE ?
                OR u.correo LIKE ?
                OR r.nombre_rol LIKE ?
                OR c.nombre LIKE ?
                OR c.apellidos LIKE ?
             ORDER BY u.nombre
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO usuario (nombre, correo, contrasena, id_rol, id_cliente)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR_CON_CLAVE = """
            UPDATE usuario
            SET nombre = ?, correo = ?, contrasena = ?, id_rol = ?, id_cliente = ?
            WHERE id_usuario = ?
            """;

    private static final String SQL_ACTUALIZAR_SIN_CLAVE = """
            UPDATE usuario
            SET nombre = ?, correo = ?, id_rol = ?, id_cliente = ?
            WHERE id_usuario = ?
            """;

    private static final String SQL_ELIMINAR =
            "DELETE FROM usuario WHERE id_usuario = ?";

    private static final String SQL_EXISTE_CORREO =
            "SELECT 1 FROM usuario WHERE correo = ?";

    private static final String SQL_EXISTE_CLIENTE =
            "SELECT 1 FROM usuario WHERE id_cliente = ?";

    private static final String SQL_ROLES =
            "SELECT id_rol, nombre_rol FROM rol ORDER BY id_rol";

    /**
     * Valida el correo y la contrasena. Devuelve el usuario con su rol
     * cuando las credenciales son correctas.
     */
    public Optional<Usuario> autenticar(String correo, String contrasenaPlano)
            throws SQLException {

        if (correo == null || contrasenaPlano == null
                || correo.isBlank() || contrasenaPlano.isEmpty()) {
            return Optional.empty();
        }

        String hash = PasswordUtil.sha256(contrasenaPlano);

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_AUTENTICAR)) {

            sentencia.setString(1, correo.trim().toLowerCase(Locale.ROOT));
            sentencia.setString(2, hash);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Usuario usuario = mapear(resultado);
                    // La contrasena no se conserva en el objeto de sesion.
                    usuario.setContrasena(null);
                    return Optional.of(usuario);
                }
            }
        }

        return Optional.empty();
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(mapear(resultado));
            }
        }

        return usuarios;
    }

    public List<Usuario> buscar(String texto) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {

            for (int i = 1; i <= 5; i++) {
                sentencia.setString(i, patron);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    usuarios.add(mapear(resultado));
                }
            }
        }

        return usuarios;
    }

    public List<Rol> listarRoles() throws SQLException {
        List<Rol> roles = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ROLES);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                roles.add(new Rol(
                        resultado.getInt("id_rol"),
                        resultado.getString("nombre_rol")));
            }
        }

        return roles;
    }

    public int insertar(Usuario usuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getCorreo());
            sentencia.setString(3, usuario.getContrasena());
            sentencia.setInt(4, usuario.getIdRol());
            asignarCliente(sentencia, 5, usuario.getIdCliente());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    usuario.setIdUsuario(llaves.getInt(1));
                    return usuario.getIdUsuario();
                }
            }
        }

        return 0;
    }

    public void actualizar(Usuario usuario, boolean cambiarContrasena) throws SQLException {
        String sql = cambiarContrasena
                ? SQL_ACTUALIZAR_CON_CLAVE
                : SQL_ACTUALIZAR_SIN_CLAVE;

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getCorreo());

            int indice = 3;
            if (cambiarContrasena) {
                sentencia.setString(indice++, usuario.getContrasena());
            }

            sentencia.setInt(indice++, usuario.getIdRol());
            asignarCliente(sentencia, indice++, usuario.getIdCliente());
            sentencia.setInt(indice, usuario.getIdUsuario());
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int idUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idUsuario);
            sentencia.executeUpdate();
        }
    }

    public boolean existeCorreo(String correo, Integer idExcluir) throws SQLException {
        if (correo == null || correo.isBlank()) {
            return false;
        }

        String sql = SQL_EXISTE_CORREO
                + (idExcluir == null ? "" : " AND id_usuario <> ?");

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim().toLowerCase(Locale.ROOT));
            if (idExcluir != null) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public boolean existeClienteVinculado(int idCliente, Integer idExcluir)
            throws SQLException {

        String sql = SQL_EXISTE_CLIENTE
                + (idExcluir == null ? "" : " AND id_usuario <> ?");

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idCliente);
            if (idExcluir != null) {
                sentencia.setInt(2, idExcluir);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private void asignarCliente(PreparedStatement sentencia, int indice, Integer idCliente)
            throws SQLException {
        if (idCliente == null) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setInt(indice, idCliente);
        }
    }

    private Usuario mapear(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("id_usuario"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setCorreo(resultado.getString("correo"));
        usuario.setIdRol(resultado.getInt("id_rol"));
        usuario.setNombreRol(resultado.getString("nombre_rol"));

        int idCliente = resultado.getInt("id_cliente");
        usuario.setIdCliente(resultado.wasNull() ? null : idCliente);

        String nombreCliente = resultado.getString("nombre_cliente");
        if (nombreCliente != null) {
            usuario.setNombreCliente(nombreCliente + " "
                    + resultado.getString("apellidos_cliente"));
        }

        return usuario;
    }
}
