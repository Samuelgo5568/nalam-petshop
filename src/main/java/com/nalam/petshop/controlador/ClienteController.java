package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.vista.ClienteView;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.regex.Pattern;

/**
 * Controla el CRUD del modulo de clientes.
 */
public class ClienteController {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    private final ClienteView vista;
    private final ClienteDAO dao;
    private final IntConsumer alVerMascotas;

    public ClienteController(ClienteView vista) {
        this(vista, null);
    }

    public ClienteController(ClienteView vista, IntConsumer alVerMascotas) {
        this.vista = vista;
        this.dao = new ClienteDAO();
        this.alVerMascotas = alVerMascotas;

        vista.alGuardar(e -> guardar(false));
        vista.alActualizar(e -> guardar(true));
        vista.alEliminar(e -> eliminar());
        vista.alVerMascotas(e -> verMascotas());
        vista.alLimpiar(e -> vista.limpiarFormulario());
        vista.alBuscar(e -> cargarClientes());
        vista.alVerTodos(e -> {
            vista.limpiarBusqueda();
            cargarClientes();
        });

        cargarClientes();
    }

    private void verMascotas() {
        Cliente seleccionado = vista.getClienteSeleccionado();

        if (seleccionado == null) {
            vista.mostrarMensaje("Selecciona un cliente para ver sus mascotas.", true);
            return;
        }

        if (alVerMascotas != null) {
            alVerMascotas.accept(seleccionado.getIdCliente());
        } else {
            vista.mostrarMensaje("Abre el módulo Mascotas desde el menú lateral.", true);
        }
    }

    private void cargarClientes() {
        try {
            String texto = vista.getTextoBusqueda();
            List<Cliente> clientes = texto.isBlank()
                    ? dao.listar()
                    : dao.buscar(texto);

            vista.setClientes(clientes);
            vista.mostrarMensaje(
                    clientes.size() + (clientes.size() == 1
                            ? " cliente encontrado."
                            : " clientes encontrados."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al consultar los clientes.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void guardar(boolean actualizar) {
        String identificacion = vista.getIdentificacion();
        String nombre = vista.getNombre();
        String apellidos = vista.getApellidos();
        String telefono = vista.getTelefono();
        String direccion = vista.getDireccion();
        String correo = vista.getCorreo();

        String error = validar(identificacion, nombre, apellidos, telefono, direccion, correo);
        if (error != null) {
            vista.mostrarMensaje(error, true);
            return;
        }

        Cliente seleccionado = vista.getClienteSeleccionado();
        if (actualizar && seleccionado == null) {
            vista.mostrarMensaje("Selecciona un cliente de la tabla para actualizar.", true);
            return;
        }

        boolean esNuevo = !actualizar;
        Cliente cliente = new Cliente();

        if (!esNuevo) {
            cliente.setIdCliente(seleccionado.getIdCliente());
        }

        cliente.setIdentificacion(identificacion);
        cliente.setNombre(nombre);
        cliente.setApellidos(apellidos);
        cliente.setTelefono(telefono);
        cliente.setDireccion(direccion);
        cliente.setCorreo(correo);

        try {
            Integer idExcluir = esNuevo ? null : seleccionado.getIdCliente();

            if (dao.existeIdentificacion(identificacion, idExcluir)) {
                vista.mostrarMensaje("La identificación ya está registrada.", true);
                return;
            }

            if (!correo.isBlank() && dao.existeCorreo(correo, idExcluir)) {
                vista.mostrarMensaje("El correo electrónico ya está registrado.", true);
                return;
            }

            if (esNuevo) {
                dao.insertar(cliente);
            } else {
                dao.actualizar(cliente);
            }

            vista.limpiarFormulario();
            cargarClientes();
            vista.mostrarMensaje(
                    esNuevo
                            ? "Cliente registrado correctamente."
                            : "Cliente actualizado correctamente.",
                    false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se pudo guardar: la identificación o el correo ya existen.", true);
            } else {
                vista.mostrarMensaje("Error al guardar el cliente.", true);
                mostrarError("No se pudo guardar el cliente.", e);
            }
        }
    }

    private void eliminar() {
        Cliente seleccionado = vista.getClienteSeleccionado();

        if (seleccionado == null) {
            vista.mostrarMensaje("Selecciona un cliente de la tabla para eliminar.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar al cliente " + seleccionado.getNombreCompleto() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getIdCliente());
            vista.limpiarFormulario();
            cargarClientes();
            vista.mostrarMensaje("Cliente eliminado correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se puede eliminar: el cliente tiene mascotas asociadas.", true);
                JOptionPane.showMessageDialog(
                        vista,
                        "Este cliente tiene mascotas registradas.\n"
                                + "Elimina o reasigna primero sus mascotas.",
                        "Cliente con mascotas",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar el cliente.", true);
                mostrarError("No se pudo eliminar el cliente.", e);
            }
        }
    }

    private String validar(String identificacion, String nombre, String apellidos,
                           String telefono, String direccion, String correo) {

        if (identificacion.isBlank()) {
            return "La identificación es obligatoria.";
        }
        if (identificacion.length() > 20) {
            return "La identificación no puede superar 20 caracteres.";
        }
        if (nombre.isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (nombre.length() > 80) {
            return "El nombre no puede superar 80 caracteres.";
        }
        if (apellidos.isBlank()) {
            return "Los apellidos son obligatorios.";
        }
        if (apellidos.length() > 80) {
            return "Los apellidos no pueden superar 80 caracteres.";
        }
        if (telefono.isBlank()) {
            return "El teléfono es obligatorio.";
        }
        if (telefono.length() > 20) {
            return "El teléfono no puede superar 20 caracteres.";
        }
        if (direccion.length() > 120) {
            return "La dirección no puede superar 120 caracteres.";
        }
        if (correo.length() > 100) {
            return "El correo no puede superar 100 caracteres.";
        }
        if (!correo.isBlank() && !PATRON_CORREO.matcher(correo).matches()) {
            return "El correo electrónico no tiene un formato válido.";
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
