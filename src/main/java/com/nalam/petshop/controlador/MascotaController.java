package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.vista.MascotaView;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.List;

/**
 * Controla el CRUD del modulo de mascotas.
 */
public class MascotaController {

    private final MascotaView vista;
    private final MascotaDAO dao;
    private final ClienteDAO clienteDAO;

    public MascotaController(MascotaView vista) {
        this.vista = vista;
        this.dao = new MascotaDAO();
        this.clienteDAO = new ClienteDAO();

        vista.alGuardar(e -> guardar());
        vista.alEliminar(e -> eliminar());
        vista.alLimpiar(e -> vista.limpiarFormulario());
        vista.alBuscar(e -> cargarMascotas());
        vista.alVerTodos(e -> {
            vista.limpiarBusqueda();
            vista.setFiltroCliente(null);
            cargarMascotas();
        });

        cargarClientes();
        vista.alCambiarFiltro(e -> cargarMascotas());
        cargarMascotas();
    }

    /**
     * Abre el modulo mostrando solo las mascotas del cliente indicado.
     */
    public void filtrarPorCliente(int idCliente) {
        vista.setFiltroCliente(idCliente);
        cargarMascotas();
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.listar();
            vista.setClientes(clientes);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar los clientes.", true);
            mostrarError("No se pudo cargar la lista de clientes.", e);
        }
    }

    private void cargarMascotas() {
        try {
            String texto = vista.getTextoBusqueda();
            Integer idCliente = vista.getFiltroClienteId();

            List<Mascota> mascotas = dao.buscar(texto, idCliente);
            vista.setMascotas(mascotas);
            vista.mostrarMensaje(
                    mascotas.size() + (mascotas.size() == 1
                            ? " mascota encontrada."
                            : " mascotas encontradas."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al consultar las mascotas.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void guardar() {
        Cliente cliente = vista.getClienteSeleccionado();
        String nombre = vista.getNombreMascota();
        String especie = vista.getEspecie();
        String raza = vista.getRaza();
        String edadTexto = vista.getEdad();

        String error = validar(cliente, nombre, especie, raza, edadTexto);
        if (error != null) {
            vista.mostrarMensaje(error, true);
            return;
        }

        Integer edad = null;
        if (!edadTexto.isBlank()) {
            edad = Integer.parseInt(edadTexto);
        }

        Mascota seleccionada = vista.getMascotaSeleccionada();
        Mascota mascota = new Mascota();

        if (seleccionada != null) {
            mascota.setIdMascota(seleccionada.getIdMascota());
        }

        mascota.setNombreMascota(nombre);
        mascota.setEspecie(especie);
        mascota.setRaza(raza.isBlank() ? null : raza);
        mascota.setEdad(edad);
        mascota.setIdCliente(cliente.getIdCliente());

        try {
            boolean esNueva = seleccionada == null;

            if (esNueva) {
                dao.insertar(mascota);
            } else {
                dao.actualizar(mascota);
            }

            vista.limpiarFormulario();
            cargarMascotas();
            vista.mostrarMensaje(
                    esNueva
                            ? "Mascota registrada correctamente."
                            : "Mascota actualizada correctamente.",
                    false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se pudo guardar: revisa el cliente seleccionado.", true);
            } else {
                vista.mostrarMensaje("Error al guardar la mascota.", true);
                mostrarError("No se pudo guardar la mascota.", e);
            }
        }
    }

    private void eliminar() {
        Mascota seleccionada = vista.getMascotaSeleccionada();

        if (seleccionada == null) {
            vista.mostrarMensaje("Selecciona una mascota de la tabla para eliminar.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar la mascota " + seleccionada.getNombreMascota() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(seleccionada.getIdMascota());
            vista.limpiarFormulario();
            cargarMascotas();
            vista.mostrarMensaje("Mascota eliminada correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se puede eliminar: la mascota tiene servicios registrados.", true);
                JOptionPane.showMessageDialog(
                        vista,
                        "Esta mascota tiene servicios registrados.\n"
                                + "No es posible eliminarla mientras conserve su historial.",
                        "Mascota con servicios",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar la mascota.", true);
                mostrarError("No se pudo eliminar la mascota.", e);
            }
        }
    }

    private String validar(Cliente cliente, String nombre, String especie,
                           String raza, String edadTexto) {

        if (cliente == null) {
            return "Selecciona el cliente dueño de la mascota.";
        }
        if (nombre.isBlank()) {
            return "El nombre de la mascota es obligatorio.";
        }
        if (nombre.length() > 50) {
            return "El nombre no puede superar 50 caracteres.";
        }
        if (especie.isBlank()) {
            return "La especie es obligatoria.";
        }
        if (especie.length() > 30) {
            return "La especie no puede superar 30 caracteres.";
        }
        if (raza.length() > 50) {
            return "La raza no puede superar 50 caracteres.";
        }
        if (!edadTexto.isBlank()) {
            try {
                int edad = Integer.parseInt(edadTexto);
                if (edad < 0) {
                    return "La edad no puede ser negativa.";
                }
            } catch (NumberFormatException e) {
                return "La edad debe ser un número entero.";
            }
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
