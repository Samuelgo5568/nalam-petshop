package com.nalam.petshop;

import com.nalam.petshop.dao.ConsultaDAO;
import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.ResumenServicio;
import com.nalam.petshop.modelo.TotalesConsulta;
import com.nalam.petshop.util.ConsultaPDF;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Prueba manual del Paso 9: historial por cliente y mascota, resumen por
 * tipo de servicio, totales y reporte PDF.
 */
public class PruebaConsulta {

    public static void main(String[] args) {
        ConsultaDAO dao = new ConsultaDAO();

        try {
            List<RegistroHistorial> todo = dao.listarHistorial(null, null);
            List<RegistroHistorial> cliente1 = dao.listarHistorial(1, null);
            List<RegistroHistorial> mascota1 = dao.listarHistorial(null, 1);

            System.out.println("Historial total: " + todo.size());
            System.out.println("Historial cliente 1: " + cliente1.size());
            System.out.println("Historial mascota 1: " + mascota1.size());

            List<ResumenServicio> resumen = dao.listarResumen(null, null);
            System.out.println("Tipos en resumen: " + resumen.size());

            TotalesConsulta totales = dao.obtenerTotales(null, null);
            System.out.println("Atenciones: " + totales.getAtenciones());
            System.out.println("Comprobantes: " + totales.getComprobantes());
            System.out.println("Facturado: " + totales.getFacturado());

            TotalesConsulta totalesCliente1 = dao.obtenerTotales(1, null);
            System.out.println("Facturado cliente 1: " + totalesCliente1.getFacturado());

            Path pdf = Path.of(System.getProperty("java.io.tmpdir"),
                    "nalam_reporte_consultas_prueba.pdf");
            Files.deleteIfExists(pdf);
            ConsultaPDF.generar(
                    pdf,
                    "Todos los clientes / Todas las mascotas",
                    todo,
                    resumen,
                    totales);
            System.out.println("Reporte PDF: " + Files.size(pdf) + " bytes");

            System.out.println("Consultas e historial: OK");

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }
}
