package com.nalam.petshop;

import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Rol;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

/**
 * Prueba manual del Paso 10: crea un usuario vinculado a un cliente,
 * valida el login, cambia rol y contraseña, y comprueba la restriccion
 * de eliminacion de usuarios con servicios.
 */
public class PruebaUsuario {

    private static final String CORREO = "prueba.usuario@nalam.com";

    public static void main(String[] args) {
        UsuarioDAO dao = new UsuarioDAO();

        try {
            limpiar(dao);

            int idRolCliente = buscarRol(dao, "Cliente");
            int idRolCajero = buscarRol(dao, "Cajero");

            Usuario usuario = new Usuario();
            usuario.setNombre("Usuario Prueba");
            usuario.setCorreo(CORREO);
            usuario.setContrasena(PasswordUtil.sha256("Prueba123"));
            usuario.setIdRol(idRolCliente);
            usuario.setIdCliente(2);
            dao.insertar(usuario);

            System.out.println("Usuario insertado id=" + usuario.getIdUsuario());

            Optional<Usuario> login = dao.autenticar(CORREO, "Prueba123");
            System.out.println("Login inicial: " + login.isPresent());
            System.out.println("Cliente vinculado: " + login.orElseThrow().getIdCliente());

            Usuario editar = login.orElseThrow();
            editar.setNombre("Usuario Prueba Actualizado");
            editar.setIdRol(idRolCajero);
            editar.setIdCliente(null);
            editar.setContrasena(PasswordUtil.sha256("Nueva123"));
            dao.actualizar(editar, true);

            Optional<Usuario> loginNuevo = dao.autenticar(CORREO, "Nueva123");
            System.out.println("Login con nueva clave: " + loginNuevo.isPresent());
            System.out.println("Rol actualizado: " + loginNuevo.orElseThrow().getNombreRol());
            System.out.println("Cliente tras cambio de rol: "
                    + loginNuevo.orElseThrow().getIdCliente());

            dao.eliminar(usuario.getIdUsuario());
            System.out.println("Usuario eliminado. Login ahora: "
                    + dao.autenticar(CORREO, "Nueva123").isPresent());

            try {
                dao.eliminar(3);
                System.out.println("ERROR: se elimino un usuario con servicios.");
            } catch (SQLException e) {
                System.out.println(
                        "Restriccion OK: no se puede eliminar un usuario con servicios.");
            }

            System.out.println("Gestion de usuarios: OK");

        } catch (SQLException e) {
            System.err.println("ERROR: " + e.getMessage());
        } finally {
            try {
                limpiar(dao);
            } catch (SQLException ignored) {
                // Limpieza final.
            }
        }
    }

    private static int buscarRol(UsuarioDAO dao, String nombre) throws SQLException {
        for (Rol rol : dao.listarRoles()) {
            if (rol.getNombreRol().equalsIgnoreCase(nombre)) {
                return rol.getIdRol();
            }
        }
        throw new IllegalStateException("No existe el rol " + nombre);
    }

    private static void limpiar(UsuarioDAO dao) throws SQLException {
        for (Usuario usuario : dao.buscar(CORREO)) {
            if (usuario.getCorreo().toLowerCase(Locale.ROOT).equals(CORREO)) {
                dao.eliminar(usuario.getIdUsuario());
            }
        }
    }
}
