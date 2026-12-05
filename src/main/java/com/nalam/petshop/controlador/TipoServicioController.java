package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.TipoServicioDAO;
import com.nalam.petshop.modelo.TipoServicio;
import com.nalam.petshop.vista.TipoServicioView;

import javax.swing.JOptionPane;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Controla el CRUD del catalogo de tipos de servicio.
 * El modo solo lectura se usa para Recepcionista y Cajero.
 */
public class TipoServicioController {

    private static final Pattern PATRON_PRECIO = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    private final TipoServicioView vista;
    private final TipoServicioDAO dao;
    private final boolean soloLectura;

    public TipoServicioController(TipoServicioView vista, boolean soloLectura) {
        this.vista = vista;
        this.dao = new TipoServicioDAO();
        this.soloLectura = soloLectura;

        vista.setSoloLectura(soloLectura);
        vista.alGuardar(e -> guardar());
        vista.alEliminar(e -> eliminar());
        vista.alLimpiar(e -> vista.limpiarFormulario());
        vista.alBuscar(e -> cargarServicios());
        vista.alVerTodos(e -> {
            vista.limpiarBusqueda();
            cargarServicios();
        });

        cargarServicios();
    }

    private void cargarServicios() {
        try {
            String texto = vista.getTextoBusqueda();
            List<TipoServicio> servicios = texto.isBlank()
                    ? dao.listar()
                    : dao.buscar(texto);

            vista.setServicios(servicios);
            vista.mostrarMensaje(
                    servicios.size() + (servicios.size() == 1
                            ? " servicio encontrado."
                            : " servicios encontrados."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al consultar el catálogo.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void guardar() {
        if (soloLectura) {
            return;
        }

        String nombre = vista.getNombreServicio();
        String descripcion = vista.getDescripcion();
        String precioTexto = vista.getPrecio();

        String error = validar(nombre, descripcion, precioTexto);
        if (error != null) {
            vista.mostrarMensaje(error, true);
            return;
        }

        BigDecimal precio = new BigDecimal(precioTexto).setScale(2, RoundingMode.HALF_UP);

        TipoServicio seleccionado = vista.getServicioSeleccionado();
        TipoServicio servicio = new TipoServicio();

        if (seleccionado != null) {
            servicio.setIdTipoServicio(seleccionado.getIdTipoServicio());
        }

        servicio.setNombreServicio(nombre);
        servicio.setDescripcion(descripcion.isBlank() ? null : descripcion);
        servicio.setPrecioBase(precio);

        try {
            Integer idExcluir = seleccionado == null
                    ? null
                    : seleccionado.getIdTipoServicio();

            if (dao.existeNombre(nombre, idExcluir)) {
                vista.mostrarMensaje("Ya existe un servicio con ese nombre.", true);
                return;
            }

            boolean esNuevo = seleccionado == null;

            if (esNuevo) {
                dao.insertar(servicio);
            } else {
                dao.actualizar(servicio);
            }

            vista.limpiarFormulario();
            cargarServicios();
            vista.mostrarMensaje(
                    esNuevo
                            ? "Servicio registrado correctamente."
                            : "Servicio actualizado correctamente.",
                    false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se pudo guardar: el nombre del servicio ya existe.", true);
            } else {
                vista.mostrarMensaje("Error al guardar el servicio.", true);
                mostrarError("No se pudo guardar el servicio.", e);
            }
        }
    }

    private void eliminar() {
        if (soloLectura) {
            return;
        }

        TipoServicio seleccionado = vista.getServicioSeleccionado();

        if (seleccionado == null) {
            vista.mostrarMensaje("Selecciona un servicio de la tabla para eliminar.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar el servicio " + seleccionado.getNombreServicio() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getIdTipoServicio());
            vista.limpiarFormulario();
            cargarServicios();
            vista.mostrarMensaje("Servicio eliminado correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "No se puede eliminar: el servicio tiene atenciones registradas.", true);
                JOptionPane.showMessageDialog(
                        vista,
                        "Este tipo de servicio ya fue usado en servicios realizados.\n"
                                + "No es posible eliminarlo mientras conserve ese historial.",
                        "Servicio con atenciones",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar el servicio.", true);
                mostrarError("No se pudo eliminar el servicio.", e);
            }
        }
    }

    private String validar(String nombre, String descripcion, String precioTexto) {
        if (nombre.isBlank()) {
            return "El nombre del servicio es obligatorio.";
        }
        if (nombre.length() > 60) {
            return "El nombre no puede superar 60 caracteres.";
        }
        if (descripcion.length() > 255) {
            return "La descripción no puede superar 255 caracteres.";
        }
        if (precioTexto.isBlank()) {
            return "El precio base es obligatorio.";
        }
        if (!PATRON_PRECIO.matcher(precioTexto).matches()) {
            return "El precio debe ser un número mayor o igual a 0, "
                    + "sin separadores de miles. Ejemplo: 25000.00";
        }

        try {
            BigDecimal precio = new BigDecimal(precioTexto);
            if (precio.compareTo(BigDecimal.ZERO) < 0) {
                return "El precio no puede ser negativo.";
            }
        } catch (NumberFormatException e) {
            return "El precio no tiene un formato válido.";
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
