package com.nalam.petshop;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.modelo.Cliente;

import java.sql.SQLException;
import java.util.List;

/**
 * Prueba manual del Paso 4: inserta, busca, actualiza y elimina un cliente
 * temporal, y comprueba la restriccion de eliminacion con mascotas.
 */
public class PruebaCliente {

    private static final String IDENTIFICACION = "9999999999";

    public static void main(String[] args) {
        ClienteDAO dao = new ClienteDAO();

        try {
            limpiar(dao);

            System.out.println("Existe antes: " + dao.existeIdentificacion(IDENTIFICACION, null));

            Cliente cliente = new Cliente();
            cliente.setIdentificacion(IDENTIFICACION);
            cliente.setNombre("Cliente");
            cliente.setApellidos("Prueba CRUD");
            cliente.setTelefono("3000000000");
            cliente.setDireccion("Calle de prueba 123");
            cliente.setCorreo("prueba.crud@nalam.com");

            dao.insertar(cliente);
            System.out.println("Insertado id=" + cliente.getIdCliente());
            System.out.println("Existe despues: " + dao.existeIdentificacion(IDENTIFICACION, null));

            List<Cliente> encontrados = dao.buscar(IDENTIFICACION);
            System.out.println("Busqueda: " + encontrados.size() + " resultado(s)");

            cliente.setTelefono("3001112233");
            cliente.setDireccion("Calle actualizada 456");
            dao.actualizar(cliente);
            System.out.println("Telefono actualizado: "
                    + dao.buscar(IDENTIFICACION).get(0).getTelefono());

            dao.eliminar(cliente.getIdCliente());
            System.out.println("Eliminado. Existe ahora: "
                    + dao.existeIdentificacion(IDENTIFICACION, null));

            try {
                dao.eliminar(1);
                System.out.println("ERROR: se elimino un cliente con mascotas.");
            } catch (SQLException e) {
                System.out.println(
                        "Restriccion OK: no se puede eliminar un cliente con mascotas.");
            }

            System.out.println("CRUD de clientes: OK");

        } catch (SQLException e) {
            System.err.println("ERROR: " + e.getMessage());
        } finally {
            try {
                limpiar(dao);
            } catch (SQLException ignored) {
                // No hay nada mas que hacer en la limpieza final.
            }
        }
    }

    private static void limpiar(ClienteDAO dao) throws SQLException {
        for (Cliente cliente : dao.buscar(IDENTIFICACION)) {
            dao.eliminar(cliente.getIdCliente());
        }
    }
}
