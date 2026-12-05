package com.nalam.petshop;

import com.nalam.petshop.dao.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Prueba manual del Paso 2: comprueba que Java se conecta a nalam_petshop
 * y que puede leer la tabla rol.
 */
public class PruebaConexion {

    public static void main(String[] args) {
        String sql = "SELECT id_rol, nombre_rol FROM rol ORDER BY id_rol";

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            System.out.println("Conexion exitosa a la base de datos nalam_petshop.");
            System.out.println("Roles registrados:");

            while (resultado.next()) {
                System.out.printf("  %d - %s%n",
                        resultado.getInt("id_rol"),
                        resultado.getString("nombre_rol"));
            }

        } catch (SQLException e) {
            System.err.println("No fue posible conectarse a la base de datos.");
            System.err.println("Detalle: " + e.getMessage());
            System.err.println("Verifica que MySQL este iniciado en XAMPP y que db.properties sea correcto.");
        }
    }
}
