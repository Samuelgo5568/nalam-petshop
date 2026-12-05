package com.nalam.petshop;

import com.nalam.petshop.dao.ComprobanteDAO;
import com.nalam.petshop.dao.ServicioRealizadoDAO;
import com.nalam.petshop.modelo.Comprobante;
import com.nalam.petshop.modelo.ServicioRealizado;
import com.nalam.petshop.util.ComprobantePDF;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Prueba manual del Paso 8: genera un comprobante, actualiza el total,
 * exporta el PDF y elimina el comprobante para liberar la atencion.
 */
public class PruebaComprobante {

    private static final String OBSERVACION = "Prueba comprobante";

    public static void main(String[] args) {
        ServicioRealizadoDAO servicioDAO = new ServicioRealizadoDAO();
        ComprobanteDAO comprobanteDAO = new ComprobanteDAO();

        try {
            limpiar(servicioDAO, comprobanteDAO);

            ServicioRealizado servicio = new ServicioRealizado();
            servicio.setFechaHora(LocalDateTime.now());
            servicio.setObservaciones(OBSERVACION);
            servicio.setIdMascota(1);
            servicio.setIdUsuario(3);
            servicio.setIdTipoServicio(1);
            servicioDAO.insertar(servicio);

            System.out.println("Servicio temporal id=" + servicio.getIdServicioRealizado());
            System.out.println("Pendiente antes: "
                    + contiene(servicioDAO.listarSinComprobante(),
                    servicio.getIdServicioRealizado()));

            Comprobante comprobante = new Comprobante();
            comprobante.setIdServicioRealizado(servicio.getIdServicioRealizado());
            comprobante.setTotalPagado(new BigDecimal("20000.00"));
            comprobanteDAO.insertar(comprobante);

            System.out.println("Comprobante id=" + comprobante.getIdComprobante());
            System.out.println("Pendiente despues: "
                    + contiene(servicioDAO.listarSinComprobante(),
                    servicio.getIdServicioRealizado()));

            Comprobante guardado = comprobanteDAO
                    .buscarPorId(comprobante.getIdComprobante())
                    .orElseThrow();

            System.out.println("Cliente: " + guardado.getNombreCliente());
            System.out.println("Mascota: " + guardado.getNombreMascota());
            System.out.println("Servicio: " + guardado.getNombreServicio());
            System.out.println("Total: " + guardado.getTotalPagado());

            comprobanteDAO.actualizarTotal(
                    comprobante.getIdComprobante(), new BigDecimal("18000.00"));
            System.out.println("Total actualizado: " + comprobanteDAO
                    .buscarPorId(comprobante.getIdComprobante())
                    .orElseThrow()
                    .getTotalPagado());

            Path pdf = Path.of(System.getProperty("java.io.tmpdir"),
                    "nalam_comprobante_prueba.pdf");
            Files.deleteIfExists(pdf);
            ComprobantePDF.generar(
                    comprobanteDAO.buscarPorId(comprobante.getIdComprobante()).orElseThrow(),
                    pdf);
            System.out.println("PDF generado: " + Files.size(pdf) + " bytes");

            comprobanteDAO.eliminar(comprobante.getIdComprobante());
            System.out.println("Pendiente tras eliminar comprobante: "
                    + contiene(servicioDAO.listarSinComprobante(),
                    servicio.getIdServicioRealizado()));

            servicioDAO.eliminar(servicio.getIdServicioRealizado());
            System.out.println("Comprobante y atencion de prueba eliminados.");
            System.out.println("Generacion de comprobantes: OK");

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        } finally {
            try {
                limpiar(servicioDAO, comprobanteDAO);
            } catch (SQLException ignored) {
                // Limpieza final.
            }
        }
    }

    private static boolean contiene(List<ServicioRealizado> lista, int id) {
        return lista.stream().anyMatch(s -> s.getIdServicioRealizado() == id);
    }

    private static void limpiar(ServicioRealizadoDAO servicioDAO,
                                ComprobanteDAO comprobanteDAO) throws SQLException {

        for (ServicioRealizado servicio : servicioDAO.listarPorMascota(1)) {
            if (!OBSERVACION.equals(servicio.getObservaciones())) {
                continue;
            }

            for (Comprobante comprobante : comprobanteDAO.listar()) {
                if (comprobante.getIdServicioRealizado()
                        == servicio.getIdServicioRealizado()) {
                    comprobanteDAO.eliminar(comprobante.getIdComprobante());
                }
            }

            servicioDAO.eliminar(servicio.getIdServicioRealizado());
        }
    }
}
