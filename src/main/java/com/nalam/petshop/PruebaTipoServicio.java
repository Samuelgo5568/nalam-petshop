package com.nalam.petshop;

import com.nalam.petshop.dao.TipoServicioDAO;
import com.nalam.petshop.modelo.TipoServicio;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Prueba manual del Paso 6: CRUD de tipos de servicio y restriccion
 * de eliminacion cuando existen atenciones asociadas.
 */
public class PruebaTipoServicio {

    private static final String NOMBRE_PRUEBA = "Servicio Prueba CRUD";

    public static void main(String[] args) {
        TipoServicioDAO dao = new TipoServicioDAO();

        try {
            limpiar(dao);

            TipoServicio servicio = new TipoServicio();
            servicio.setNombreServicio(NOMBRE_PRUEBA);
            servicio.setDescripcion("Servicio temporal para probar el CRUD");
            servicio.setPrecioBase(new BigDecimal("12345.50"));

            dao.insertar(servicio);
            System.out.println("Insertado id=" + servicio.getIdTipoServicio());
            System.out.println("Existe nombre: "
                    + dao.existeNombre(NOMBRE_PRUEBA, null));

            List<TipoServicio> encontrados = dao.buscar(NOMBRE_PRUEBA);
            System.out.println("Busqueda: " + encontrados.size() + " resultado(s)");
            System.out.println("Precio cargado: " + encontrados.get(0).getPrecioBase());

            servicio.setNombreServicio("Servicio Prueba CRUD 2");
            servicio.setDescripcion("Descripcion actualizada");
            servicio.setPrecioBase(new BigDecimal("15000.00"));
            dao.actualizar(servicio);
            System.out.println("Precio actualizado: "
                    + dao.buscar("Servicio Prueba CRUD 2").get(0).getPrecioBase());

            dao.eliminar(servicio.getIdTipoServicio());
            System.out.println("Eliminado. Busqueda ahora: "
                    + dao.buscar(NOMBRE_PRUEBA).size());

            try {
                dao.eliminar(1);
                System.out.println("ERROR: se elimino un servicio con atenciones.");
            } catch (SQLException e) {
                System.out.println(
                        "Restriccion OK: no se puede eliminar un servicio con atenciones.");
            }

            System.out.println("CRUD de tipos de servicio: OK");

        } catch (SQLException e) {
            System.err.println("ERROR: " + e.getMessage());
        } finally {
            try {
                limpiar(dao);
            } catch (SQLException ignored) {
                // Limpieza final.
            }
        }
    }

    private static void limpiar(TipoServicioDAO dao) throws SQLException {
        for (TipoServicio servicio : dao.buscar(NOMBRE_PRUEBA)) {
            dao.eliminar(servicio.getIdTipoServicio());
        }
        for (TipoServicio servicio : dao.buscar("Servicio Prueba CRUD 2")) {
            dao.eliminar(servicio.getIdTipoServicio());
        }
    }
}
