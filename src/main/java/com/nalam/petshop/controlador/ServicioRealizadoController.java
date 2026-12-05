package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.dao.ServicioRealizadoDAO;
import com.nalam.petshop.dao.TipoServicioDAO;
import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.ServicioRealizado;
import com.nalam.petshop.modelo.TipoServicio;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.ServicioRealizadoView;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controla el registro de servicios y el historial por mascota.
 */
public class ServicioRealizadoController {

    private final ServicioRealizadoView vista;
    private final ServicioRealizadoDAO dao;
    private final ClienteDAO clienteDAO;
    private final MascotaDAO mascotaDAO;
    private final TipoServicioDAO tipoServicioDAO;
    private final boolean puedeEditar;
    private final boolean puedeEliminar;
    private final Runnable alGenerarComprobante;

    public ServicioRealizadoController(ServicioRealizadoView vista) {
        this(vista, true, true, null);
    }

    public ServicioRealizadoController(ServicioRealizadoView vista,
                                       boolean puedeEditar,
                                       boolean puedeEliminar) {
        this(vista, puedeEditar, puedeEliminar, null);
    }

    public ServicioRealizadoController(ServicioRealizadoView vista,
                                       boolean puedeEditar,
                                       boolean puedeEliminar,
                                       Runnable alGenerarComprobante) {
        this.vista = vista;
        this.dao = new ServicioRealizadoDAO();
        this.clienteDAO = new ClienteDAO();
        this.mascotaDAO = new MascotaDAO();
        this.tipoServicioDAO = new TipoServicioDAO();
        this.puedeEditar = puedeEditar;
        this.puedeEliminar = puedeEliminar;
        this.alGenerarComprobante = alGenerarComprobante;

        vista.setPermisos(puedeEditar, puedeEliminar);

        cargarClientes();
        cargarTiposServicio();
        cargarMascotasDelCliente();

        vista.alCambiarCliente(e -> {
            cargarMascotasDelCliente();
            vista.setModoNuevo();
            cargarHistorial();
        });
        vista.alCambiarMascota(e -> {
            vista.setModoNuevo();
            cargarHistorial();
        });
        vista.alCambiarTipoServicio(e -> actualizarPrecio());
        vista.alGuardar(e -> guardar());
        vista.alEliminar(e -> eliminar());
        vista.alNuevo(e -> {
            vista.setModoNuevo();
            cargarHistorial();
        });
        vista.alGenerarComprobante(e -> {
            if (this.alGenerarComprobante != null) {
                this.alGenerarComprobante.run();
            }
        });

        cargarHistorial();
        actualizarPrecio();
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

    private void cargarTiposServicio() {
        try {
            List<TipoServicio> tipos = tipoServicioDAO.listar();
            vista.setTiposServicio(tipos);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar los tipos de servicio.", true);
            mostrarError("No se pudo cargar el catálogo de servicios.", e);
        }
    }

    private void cargarMascotasDelCliente() {
        Cliente cliente = vista.getClienteSeleccionado();

        if (cliente == null) {
            vista.setMascotas(List.of());
            return;
        }

        try {
            List<Mascota> mascotas = mascotaDAO.listarPorCliente(cliente.getIdCliente());
            vista.setMascotas(mascotas);
        } catch (SQLException e) {
            vista.setMascotas(List.of());
            vista.mostrarMensaje("Error al cargar las mascotas.", true);
            mostrarError("No se pudieron cargar las mascotas del cliente.", e);
        }
    }

    private void cargarHistorial() {
        Mascota mascota = vista.getMascotaSeleccionada();

        if (mascota == null) {
            vista.setHistorial(List.of());
            return;
        }

        try {
            List<ServicioRealizado> servicios =
                    dao.listarPorMascota(mascota.getIdMascota());
            vista.setHistorial(servicios);
        } catch (SQLException e) {
            vista.setHistorial(List.of());
            vista.mostrarMensaje("Error al consultar el historial.", true);
            mostrarError("No se pudo consultar el historial de la mascota.", e);
        }
    }

    private void actualizarPrecio() {
        TipoServicio tipo = vista.getTipoServicioSeleccionado();
        vista.setPrecio(tipo == null ? null : tipo.getPrecioBase());
    }

    private void guardar() {
        if (!puedeEditar) {
            return;
        }

        String observaciones = vista.getObservaciones();

        if (observaciones.length() > 255) {
            vista.mostrarMensaje(
                    "Las observaciones no pueden superar 255 caracteres.", true);
            return;
        }

        ServicioRealizado seleccionado = vista.getServicioSeleccionado();

        if (seleccionado != null) {
            actualizarObservaciones(seleccionado, observaciones);
            return;
        }

        Cliente cliente = vista.getClienteSeleccionado();
        Mascota mascota = vista.getMascotaSeleccionada();
        TipoServicio tipo = vista.getTipoServicioSeleccionado();

        if (cliente == null) {
            vista.mostrarMensaje("Selecciona el cliente de la atención.", true);
            return;
        }
        if (mascota == null) {
            vista.mostrarMensaje("Selecciona la mascota atendida.", true);
            return;
        }
        if (tipo == null) {
            vista.mostrarMensaje("Selecciona el tipo de servicio.", true);
            return;
        }

        Usuario usuario = Sesion.getUsuario();
        if (usuario == null) {
            vista.mostrarMensaje("No hay una sesión activa.", true);
            return;
        }

        ServicioRealizado servicio = new ServicioRealizado();
        servicio.setFechaHora(LocalDateTime.now());
        servicio.setObservaciones(observaciones.isBlank() ? null : observaciones);
        servicio.setIdMascota(mascota.getIdMascota());
        servicio.setIdUsuario(usuario.getIdUsuario());
        servicio.setIdTipoServicio(tipo.getIdTipoServicio());

        try {
            dao.insertar(servicio);
            vista.setModoNuevo();
            cargarHistorial();
            vista.mostrarMensaje("Servicio registrado correctamente.", false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al registrar el servicio.", true);
            mostrarError("No se pudo registrar el servicio.", e);
        }
    }

    private void actualizarObservaciones(ServicioRealizado servicio, String observaciones) {
        try {
            dao.actualizarObservaciones(
                    servicio.getIdServicioRealizado(),
                    observaciones.isBlank() ? null : observaciones);

            vista.setModoNuevo();
            cargarHistorial();
            vista.mostrarMensaje("Observaciones actualizadas correctamente.", false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al actualizar las observaciones.", true);
            mostrarError("No se pudieron actualizar las observaciones.", e);
        }
    }

    private void eliminar() {
        if (!puedeEliminar) {
            return;
        }

        ServicioRealizado seleccionado = vista.getServicioSeleccionado();

        if (seleccionado == null) {
            vista.mostrarMensaje("Selecciona una atención del historial para eliminar.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar la atención #" + seleccionado.getIdServicioRealizado()
                        + " del " + formatearFecha(seleccionado.getFechaHora()) + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getIdServicioRealizado());
            vista.setModoNuevo();
            cargarHistorial();
            vista.mostrarMensaje("Servicio eliminado correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se puede eliminar: la atención tiene un comprobante.", true);
                JOptionPane.showMessageDialog(
                        vista,
                        "Esta atención ya tiene un comprobante emitido.\n"
                                + "Elimina primero el comprobante si necesitas corregirla.",
                        "Servicio con comprobante",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar el servicio.", true);
                mostrarError("No se pudo eliminar el servicio.", e);
            }
        }
    }

    private String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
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
