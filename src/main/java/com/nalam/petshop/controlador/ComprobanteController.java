package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ComprobanteDAO;
import com.nalam.petshop.dao.ServicioRealizadoDAO;
import com.nalam.petshop.modelo.Comprobante;
import com.nalam.petshop.modelo.ServicioRealizado;
import com.nalam.petshop.util.ComprobantePDF;
import com.nalam.petshop.vista.ComprobanteView;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Controla la generacion, actualizacion y exportacion de comprobantes.
 */
public class ComprobanteController {

    private static final Pattern PATRON_TOTAL = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final BigDecimal TOTAL_MAXIMO = new BigDecimal("99999999.99");

    private final ComprobanteView vista;
    private final ComprobanteDAO comprobanteDAO;
    private final ServicioRealizadoDAO servicioDAO;
    private final boolean puedeGenerar;
    private final boolean puedeGestionar;

    public ComprobanteController(ComprobanteView vista,
                                 boolean puedeGenerar,
                                 boolean puedeGestionar) {
        this.vista = vista;
        this.comprobanteDAO = new ComprobanteDAO();
        this.servicioDAO = new ServicioRealizadoDAO();
        this.puedeGenerar = puedeGenerar;
        this.puedeGestionar = puedeGestionar;

        vista.setPermisos(puedeGenerar, puedeGestionar);
        vista.alGenerar(e -> generar());
        vista.alActualizarTotal(e -> actualizarTotal());
        vista.alEliminar(e -> eliminar());
        vista.alGuardarPdf(e -> guardarPdf());
        vista.alLimpiar(e -> vista.limpiarFormulario());
        vista.alBuscar(e -> cargarComprobantes());
        vista.alVerTodos(e -> {
            vista.limpiarBusqueda();
            cargarComprobantes();
        });

        cargarPendientes();
        cargarComprobantes();
    }

    private void cargarPendientes() {
        try {
            List<ServicioRealizado> pendientes = servicioDAO.listarSinComprobante();
            vista.setPendientes(pendientes);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar las atenciones pendientes.", true);
            mostrarError("No se pudieron cargar las atenciones pendientes.", e);
        }
    }

    private void cargarComprobantes() {
        try {
            String texto = vista.getTextoBusqueda();
            List<Comprobante> comprobantes = texto.isBlank()
                    ? comprobanteDAO.listar()
                    : comprobanteDAO.buscar(texto);

            vista.setComprobantes(comprobantes);
            vista.mostrarMensaje(
                    comprobantes.size() + (comprobantes.size() == 1
                            ? " comprobante encontrado."
                            : " comprobantes encontrados."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al consultar los comprobantes.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void generar() {
        if (!puedeGenerar) {
            return;
        }

        ServicioRealizado pendiente = vista.getPendienteSeleccionado();

        if (pendiente == null) {
            vista.mostrarMensaje("Selecciona una atención pendiente.", true);
            return;
        }

        BigDecimal total = leerTotal();
        if (total == null) {
            return;
        }

        Comprobante comprobante = new Comprobante();
        comprobante.setIdServicioRealizado(pendiente.getIdServicioRealizado());
        comprobante.setTotalPagado(total);

        try {
            int id = comprobanteDAO.insertar(comprobante);

            cargarPendientes();
            cargarComprobantes();
            vista.seleccionarComprobante(id);
            vista.mostrarMensaje("Comprobante generado correctamente.", false);

        } catch (SQLException e) {
            if (esViolacionIntegridad(e)) {
                vista.mostrarMensaje(
                        "Esta atención ya tiene un comprobante registrado.", true);
            } else {
                vista.mostrarMensaje("Error al generar el comprobante.", true);
                mostrarError("No se pudo generar el comprobante.", e);
            }
        }
    }

    private void actualizarTotal() {
        if (!puedeGestionar) {
            return;
        }

        Comprobante comprobante = vista.getComprobanteSeleccionado();

        if (comprobante == null) {
            vista.mostrarMensaje("Selecciona un comprobante de la tabla.", true);
            return;
        }

        BigDecimal total = leerTotal();
        if (total == null) {
            return;
        }

        try {
            comprobanteDAO.actualizarTotal(comprobante.getIdComprobante(), total);
            cargarComprobantes();
            vista.seleccionarComprobante(comprobante.getIdComprobante());
            vista.mostrarMensaje("Total del comprobante actualizado.", false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al actualizar el total.", true);
            mostrarError("No se pudo actualizar el total del comprobante.", e);
        }
    }

    private void eliminar() {
        if (!puedeGestionar) {
            return;
        }

        Comprobante comprobante = vista.getComprobanteSeleccionado();

        if (comprobante == null) {
            vista.mostrarMensaje("Selecciona un comprobante de la tabla.", true);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar el comprobante #" + comprobante.getIdComprobante() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            comprobanteDAO.eliminar(comprobante.getIdComprobante());
            cargarPendientes();
            cargarComprobantes();
            vista.limpiarFormulario();
            vista.mostrarMensaje("Comprobante eliminado correctamente.", false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al eliminar el comprobante.", true);
            mostrarError("No se pudo eliminar el comprobante.", e);
        }
    }

    private void guardarPdf() {
        Comprobante comprobante = vista.getComprobanteSeleccionado();

        if (comprobante == null) {
            vista.mostrarMensaje("Selecciona un comprobante para exportarlo.", true);
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar comprobante en PDF");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));
        selector.setSelectedFile(new File(String.format(
                "comprobante_%06d.pdf", comprobante.getIdComprobante())));

        if (selector.showSaveDialog(vista) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        Path destino = archivo.toPath();

        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            destino = Path.of(archivo.getAbsolutePath() + ".pdf");
        }

        try {
            ComprobantePDF.generar(comprobante, destino);
            JOptionPane.showMessageDialog(
                    vista,
                    "PDF generado correctamente:\n" + destino.toAbsolutePath(),
                    "Comprobante exportado",
                    JOptionPane.INFORMATION_MESSAGE);
            vista.mostrarMensaje("PDF generado correctamente.", false);

        } catch (IOException e) {
            vista.mostrarMensaje("Error al generar el PDF.", true);
            JOptionPane.showMessageDialog(
                    vista,
                    "No se pudo generar el PDF.\n\nDetalle: " + e.getMessage(),
                    "Error al exportar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal leerTotal() {
        String texto = vista.getTotal();

        if (texto.isBlank()) {
            vista.mostrarMensaje("El total es obligatorio.", true);
            return null;
        }
        if (!PATRON_TOTAL.matcher(texto).matches()) {
            vista.mostrarMensaje(
                    "El total debe ser un número mayor o igual a 0, "
                            + "sin separadores de miles. Ejemplo: 25000.00",
                    true);
            return null;
        }

        try {
            BigDecimal total = new BigDecimal(texto).setScale(2, RoundingMode.HALF_UP);

            if (total.compareTo(BigDecimal.ZERO) < 0) {
                vista.mostrarMensaje("El total no puede ser negativo.", true);
                return null;
            }
            if (total.compareTo(TOTAL_MAXIMO) > 0) {
                vista.mostrarMensaje("El total supera el máximo permitido.", true);
                return null;
            }

            return total;

        } catch (NumberFormatException e) {
            vista.mostrarMensaje("El total no tiene un formato válido.", true);
            return null;
        }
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
