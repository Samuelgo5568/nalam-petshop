package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.ConsultaDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.ResumenServicio;
import com.nalam.petshop.modelo.TotalesConsulta;
import com.nalam.petshop.util.ConsultaPDF;
import com.nalam.petshop.vista.ConsultaView;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

/**
 * Controla las consultas de historial y la exportacion del reporte.
 */
public class ConsultaController {

    private final ConsultaView vista;
    private final ConsultaDAO dao;
    private final ClienteDAO clienteDAO;
    private final MascotaDAO mascotaDAO;

    public ConsultaController(ConsultaView vista) {
        this.vista = vista;
        this.dao = new ConsultaDAO();
        this.clienteDAO = new ClienteDAO();
        this.mascotaDAO = new MascotaDAO();

        cargarClientes();
        cargarMascotas();

        vista.alCambiarCliente(e -> {
            cargarMascotas();
            consultar();
        });
        vista.alCambiarMascota(e -> consultar());
        vista.alConsultar(e -> consultar());
        vista.alVerTodo(e -> {
            vista.setFiltroCliente(null);
            vista.setFiltroMascota(null);
            cargarMascotas();
            consultar();
        });
        vista.alExportarPdf(e -> exportarPdf());

        consultar();
    }

    private void cargarClientes() {
        try {
            vista.setClientes(clienteDAO.listar());
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar los clientes.", true);
            mostrarError("No se pudo cargar la lista de clientes.", e);
        }
    }

    private void cargarMascotas() {
        try {
            Integer idCliente = vista.getFiltroClienteId();
            List<Mascota> mascotas = idCliente == null
                    ? mascotaDAO.listar()
                    : mascotaDAO.listarPorCliente(idCliente);

            vista.setMascotas(mascotas);
        } catch (SQLException e) {
            vista.mostrarMensaje("Error al cargar las mascotas.", true);
            mostrarError("No se pudo cargar la lista de mascotas.", e);
        }
    }

    private void consultar() {
        try {
            Integer idCliente = vista.getFiltroClienteId();
            Integer idMascota = vista.getFiltroMascotaId();

            List<RegistroHistorial> historial =
                    dao.listarHistorial(idCliente, idMascota);
            List<ResumenServicio> resumen =
                    dao.listarResumen(idCliente, idMascota);
            TotalesConsulta totales =
                    dao.obtenerTotales(idCliente, idMascota);

            vista.setHistorial(historial);
            vista.setResumen(resumen);
            vista.setTotales(totales);

            vista.mostrarMensaje(
                    historial.size() + (historial.size() == 1
                            ? " atención encontrada."
                            : " atenciones encontradas."),
                    false);

        } catch (SQLException e) {
            vista.mostrarMensaje("Error al ejecutar la consulta.", true);
            mostrarError("No se pudo consultar la base de datos.", e);
        }
    }

    private void exportarPdf() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte de consultas en PDF");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));
        selector.setSelectedFile(new File("reporte_consultas.pdf"));

        if (selector.showSaveDialog(vista) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        Path destino = archivo.toPath();

        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            destino = Path.of(archivo.getAbsolutePath() + ".pdf");
        }

        try {
            ConsultaPDF.generar(
                    destino,
                    vista.getDescripcionFiltros(),
                    vista.getHistorial(),
                    vista.getResumen(),
                    vista.getTotales());

            JOptionPane.showMessageDialog(
                    vista,
                    "Reporte generado correctamente:\n" + destino.toAbsolutePath(),
                    "Reporte exportado",
                    JOptionPane.INFORMATION_MESSAGE);
            vista.mostrarMensaje("Reporte PDF generado correctamente.", false);

        } catch (IOException e) {
            vista.mostrarMensaje("Error al generar el reporte.", true);
            JOptionPane.showMessageDialog(
                    vista,
                    "No se pudo generar el reporte PDF.\n\nDetalle: " + e.getMessage(),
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
