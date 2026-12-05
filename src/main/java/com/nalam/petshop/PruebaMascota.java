package com.nalam.petshop;

import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.modelo.Mascota;

import java.sql.SQLException;
import java.util.List;

/**
 * Prueba manual del Paso 5: inserta, busca, actualiza y elimina una mascota
 * temporal, y comprueba la restriccion de eliminacion con servicios.
 */
public class PruebaMascota {

    private static final String NOMBRE_PRUEBA = "Prueba CRUD";

    public static void main(String[] args) {
        MascotaDAO dao = new MascotaDAO();

        try {
            limpiar(dao);

            Mascota mascota = new Mascota();
            mascota.setNombreMascota(NOMBRE_PRUEBA);
            mascota.setEspecie("Perro");
            mascota.setRaza("Mestizo");
            mascota.setEdad(2);
            mascota.setIdCliente(1);

            dao.insertar(mascota);
            System.out.println("Insertada id=" + mascota.getIdMascota());

            List<Mascota> encontradas = dao.buscar(NOMBRE_PRUEBA, null);
            System.out.println("Busqueda: " + encontradas.size() + " resultado(s)");
            System.out.println("Dueño cargado: " + encontradas.get(0).getNombreCliente());

            int mascotasCliente1 = dao.listarPorCliente(1).size();
            System.out.println("Mascotas del cliente 1: " + mascotasCliente1);

            mascota.setNombreMascota("Prueba CRUD 2");
            mascota.setEdad(3);
            dao.actualizar(mascota);
            System.out.println("Edad actualizada: "
                    + dao.buscar("Prueba CRUD 2", null).get(0).getEdad());

            dao.eliminar(mascota.getIdMascota());
            System.out.println("Eliminada. Busqueda ahora: "
                    + dao.buscar("Prueba CRUD", null).size());

            try {
                dao.eliminar(1);
                System.out.println("ERROR: se elimino una mascota con servicios.");
            } catch (SQLException e) {
                System.out.println(
                        "Restriccion OK: no se puede eliminar una mascota con servicios.");
            }

            System.out.println("CRUD de mascotas: OK");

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

    private static void limpiar(MascotaDAO dao) throws SQLException {
        for (Mascota mascota : dao.buscar(NOMBRE_PRUEBA, null)) {
            dao.eliminar(mascota.getIdMascota());
        }
        for (Mascota mascota : dao.buscar("Prueba CRUD 2", null)) {
            dao.eliminar(mascota.getIdMascota());
        }
    }
}
