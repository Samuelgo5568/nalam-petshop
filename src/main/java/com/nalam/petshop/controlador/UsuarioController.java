package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Rol;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.PasswordUtil;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.UsuarioView;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Controla el CRUD de usuarios y la asignacion de roles.
 */
public class UsuarioController {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    private final UsuarioView vista;
    private final UsuarioDAO dao;
    private final ClienteDAO clienteDAO;

    public UsuarioController(UsuarioView vista) {
        this.vista = vista;
        this.dao = new UsuarioDAO();
        this.clienteDAO = new ClienteDAO();

        vista.alGuardar(e -> guardar());
        vista.alEliminar(e -> eliminar());
        vista.alLimpiar(e -> vista.limpiarFormulario());
        vista.alBuscar(e -> cargarUsuarios());
        vista.alVerTodos(e -> {
            vista.limpiarBusqueda();
            cargarUsuarios();
        });

        cargarRoles();
        cargarClientes();
        cargarUsuarios();
    }

    private void cargarRoles() {
        try {
            List<Rol> roles = dao.listarRoles();
            vista.setRoles(roles);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar los roles.", true);
            mostrarError("No se pudieron cargar los roles.", e);
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.listar();
            vista.setClientes(clientes);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar los clientes.", true);
            mostrarError("No se pudieron cargar los clientes.", e);
        }
    }

    private void cargarUsuarios() {
        try {
            String texto = vista.getTextoBusqueda();
            List<Usuario> usuarios = texto.isBlank()
                    ? dao.listar()
                    : dao.buscar(texto);

            vista.setUsuarios(usuarios);
            vista.mostrarMensaje(
                    usuarios.size() + (usuarios.size() == 1
                            ? " usuario encontrado."
                            : " usuarios encontrados."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al consultar los usuarios.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void guardar() {
        String nombre = vista.getNombreUsuario();
        String correo = vista.getCorreo();
        String contrasena = vista.getContrasena();
        Rol rol = vista.getRolSeleccionado();
        Cliente cliente = vista.getClienteSeleccionado();

        Usuario seleccionado = vista.getUsuarioSeleccionado();
        boolean esNuevo = seleccionado == null;

        String error = validar(nombre, correo, contrasena, rol, cliente, esNuevo);
        if (error != null) {
            vista.mostrarMensaje(error, true);
            return;
        }

        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        Integer idExcluir = seleccionado == null ? null : seleccionado.getIdUsuario();
        Integer idCliente = "Cliente".equalsIgnoreCase(rol.getNombreRol())
                ? cliente.getIdCliente()
                : null;

        try {
            if (dao.existeCorreo(correoNormalizado, idExcluir)) {
                vista.mostrarMensaje("El correo ya está registrado.", true);
                return;
            }

            if (idCliente != null && dao.existeClienteVinculado(idCliente, idExcluir)) {
                vista.mostrarMensaje(
                        "Ese cliente ya tiene una cuenta de usuario vinculada.", true);
                return;
            }

            Usuario usuario = new Usuario();
            if (seleccionado != null) {
                usuario.setIdUsuario(seleccionado.getIdUsuario());
            }
            usuario.setNombre(nombre);
            usuario.setCorreo(correoNormalizado);
            usuario.setIdRol(rol.getIdRol());
            usuario.setIdCliente(idCliente);

            boolean cambiarContrasena = !contrasena.isBlank();
            if (cambiarContrasena) {
                usuario.setContrasena(PasswordUtil.sha256(contrasena));
            }

            if (esNuevo) {
                dao.insertar(usuario);
            } else {
                dao.actualizar(usuario, cambiarContrasena);
            }

            vista.limpiarFormulario();
            cargarUsuarios();
            vista.mostrarMensaje(
                    esNuevo
                            ? "Usuario registrado correctamente."
                            : "Usuario actualizado correctamente.",
                    false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se pudo guardar: el correo o el cliente ya están vinculados.", true);
            } else {
                vista.mostrarMensaje("Error al guardar el usuario.", true);
                mostrarError("No se pudo guardar el usuario.", e);
            }
        }
    }

    private void eliminar() {
        Usuario seleccionado = vista.getUsuarioSeleccionado();

        if (seleccionado == null) {
            vista.mostrarMensaje("Selecciona un usuario de la tabla para eliminar.", true);
            return;
        }

        Usuario actual = Sesion.getUsuario();
        if (actual != null && actual.getIdUsuario() == seleccionado.getIdUsuario()) {
            vista.mostrarMensaje("No puedes eliminar el usuario con el que iniciaste sesión.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar al usuario " + seleccionado.getNombre() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getIdUsuario());
            vista.limpiarFormulario();
            cargarUsuarios();
            vista.mostrarMensaje("Usuario eliminado correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se puede eliminar: el usuario tiene servicios registrados.", true);
                JOptionPane.showMessageDialog(
                        vista,
                        "Este usuario registró atenciones en el sistema.\n"
                                + "No es posible eliminarlo mientras conserve ese historial.",
                        "Usuario con servicios",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar el usuario.", true);
                mostrarError("No se pudo eliminar el usuario.", e);
            }
        }
    }

    private String validar(String nombre, String correo, String contrasena,
                           Rol rol, Cliente cliente, boolean esNuevo) {

        if (nombre.isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (nombre.length() > 80) {
            return "El nombre no puede superar 80 caracteres.";
        }
        if (correo.isBlank()) {
            return "El correo es obligatorio.";
        }
        if (correo.length() > 100) {
            return "El correo no puede superar 100 caracteres.";
        }
        if (!PATRON_CORREO.matcher(correo).matches()) {
            return "El correo electrónico no tiene un formato válido.";
        }
        if (esNuevo && contrasena.isBlank()) {
            return "La contraseña es obligatoria para un usuario nuevo.";
        }
        if (!contrasena.isBlank() && contrasena.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        if (rol == null) {
            return "Selecciona un rol.";
        }
        if ("Cliente".equalsIgnoreCase(rol.getNombreRol()) && cliente == null) {
            return "Selecciona el cliente asociado a la cuenta.";
        }

        return null;
    }

    private boolean esViolacionIntegridad(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("23");
    }

    private void mostrarError(String mensaje, SQLException e) {
        JOptionPane.showMessageDialog(
                vista,
                mensaje + "\n\nDetalle: " + e.getMessage(),
                "Error de base de datos",
                JOptionPane.ERROR_MESSAGE);
    }
}
