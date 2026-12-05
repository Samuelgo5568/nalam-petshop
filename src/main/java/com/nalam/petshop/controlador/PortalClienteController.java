package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.ComprobanteDAO;
import com.nalam.petshop.dao.ConsultaDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Comprobante;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.ComprobantePDF;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.PortalClienteView;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Carga la informacion del cliente autenticado y permite exportar sus
 * comprobantes.
 */
public class PortalClienteController {

    private final PortalClienteView vista;
    private final ClienteDAO clienteDAO;
    private final MascotaDAO mascotaDAO;
    private final ConsultaDAO consultaDAO;
    private final ComprobanteDAO comprobanteDAO;

    public PortalClienteController(PortalClienteView vista) {
        this.vista = vista;
        this.clienteDAO = new ClienteDAO();
        this.mascotaDAO = new MascotaDAO();
        this.consultaDAO = new ConsultaDAO();
        this.comprobanteDAO = new ComprobanteDAO();

        vista.alGuardarPdf(e -> guardarPdf());
        cargarDatos();
    }

    private void cargarDatos() {
        Usuario usuario = Sesion.getUsuario();

        if (usuario == null || usuario.getIdCliente() == null) {
            vista.setCliente(null);
            vista.mostrarMensaje(
                    "Esta cuenta no está vinculada a una ficha de cliente.", true);
            return;
        }

        int idCliente = usuario.getIdCliente();

        try {
            Optional<Cliente> cliente = clienteDAO.buscarPorId(idCliente);

            if (cliente.isEmpty()) {
                vista.setCliente(null);
                vista.mostrarMensaje(
                        "No se encontró la ficha de cliente asociada a la cuenta.", true);
                return;
            }

            vista.setCliente(cliente.get());
            vista.setMascotas(mascotaDAO.listarPorCliente(idCliente));
            vista.setHistorial(consultaDAO.listarHistorial(idCliente, null));
            vista.setComprobantes(comprobanteDAO.listarPorCliente(idCliente));
            vista.mostrarMensaje("Información cargada correctamente.", false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar la información del cliente.", true);
            mostrarError("No se pudo cargar la información del cliente.", e);
        }
    }

    private void guardarPdf() {
        Comprobante comprobante = vista.getComprobanteSeleccionado();

        if (comprobante == null) {
            vista.mostrarMensaje(
                    "Selecciona un comprobante de la tabla para exportarlo.", true);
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

    private void mostrarError(String mensaje, SQLException e) {
        JOptionPane.showMessageDialog(
                vista,
                mensaje + "\n\nDetalle: " + e.getMessage(),
                "Error de base de datos",
                JOptionPane.ERROR_MESSAGE);
    }
}
