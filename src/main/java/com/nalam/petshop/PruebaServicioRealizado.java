package com.nalam.petshop;

import com.nalam.petshop.dao.ServicioRealizadoDAO;
import com.nalam.petshop.modelo.ServicioRealizado;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Prueba manual del Paso 7: registra una atencion temporal, consulta el
 * historial de una mascota, actualiza observaciones y comprueba la
 * restriccion de eliminacion cuando existe un comprobante.
 */
public class PruebaServicioRealizado {

    private static final String OBSERVACION = "Prueba CRUD";
    private static final String OBSERVACION_ACTUALIZADA = "Observacion actualizada";

    public static void main(String[] args) {
        ServicioRealizadoDAO dao = new ServicioRealizadoDAO();

        try {
            limpiar(dao);

            ServicioRealizado servicio = new ServicioRealizado();
            servicio.setFechaHora(LocalDateTime.now());
            servicio.setObservaciones(OBSERVACION);
            servicio.setIdMascota(1);
            servicio.setIdUsuario(3);
            servicio.setIdTipoServicio(1);

            dao.insertar(servicio);
            System.out.println("Insertado id=" + servicio.getIdServicioRealizado());

            List<ServicioRealizado> historial = dao.listarPorMascota(1);
            ServicioRealizado registrado = buscarPorId(historial, servicio.getIdServicioRealizado());

            System.out.println("Mascota: " + registrado.getNombreMascota());
            System.out.println("Dueño: " + registrado.getNombreCliente());
            System.out.println("Servicio: " + registrado.getNombreServicio()
                    + " - $" + registrado.getPrecioBase());
            System.out.println("Atendido por: " + registrado.getNombreUsuario());
            System.out.println("Atenciones de la mascota: " + historial.size());

            dao.actualizarObservaciones(
                    servicio.getIdServicioRealizado(), OBSERVACION_ACTUALIZADA);

            ServicioRealizado actualizado = buscarPorId(
                    dao.listarPorMascota(1), servicio.getIdServicioRealizado());
            System.out.println("Observacion actualizada: " + actualizado.getObservaciones());

            dao.eliminar(servicio.getIdServicioRealizado());
            System.out.println("Eliminado. Atenciones ahora: "
                    + dao.listarPorMascota(1).size());

            try {
                dao.eliminar(1);
                System.out.println("ERROR: se elimino una atencion con comprobante.");
            } catch (SQLException e) {
                System.out.println(
                        "Restriccion OK: no se puede eliminar una atencion con comprobante.");
            }

            System.out.println("Registro e historial de servicios: OK");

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

    private static ServicioRealizado buscarPorId(List<ServicioRealizado> lista, int id) {
        for (ServicioRealizado servicio : lista) {
            if (servicio.getIdServicioRealizado() == id) {
                return servicio;
            }
        }
        throw new IllegalStateException("No se encontro el servicio " + id);
    }

    private static void limpiar(ServicioRealizadoDAO dao) throws SQLException {
        for (ServicioRealizado servicio : dao.listarPorMascota(1)) {
            String observaciones = servicio.getObservaciones();
            if (OBSERVACION.equals(observaciones)
                    || OBSERVACION_ACTUALIZADA.equals(observaciones)) {
                dao.eliminar(servicio.getIdServicioRealizado());
            }
        }
    }
}
