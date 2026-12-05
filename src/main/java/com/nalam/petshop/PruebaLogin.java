package com.nalam.petshop;

import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Prueba manual del Paso 3: valida las credenciales de los usuarios de prueba.
 */
public class PruebaLogin {

    public static void main(String[] args) {
        UsuarioDAO dao = new UsuarioDAO();

        probar(dao, "admin@nalam.com", "Admin123");
        probar(dao, "recepcion@nalam.com", "Recepcion123");
        probar(dao, "estilista@nalam.com", "Estilista123");
        probar(dao, "servicios@nalam.com", "Servicios123");
        probar(dao, "laura@nalam.com", "Caja2026");
        probar(dao, "cliente@nalam.com", "Cliente123");
        probar(dao, "admin@nalam.com", "clave-incorrecta");
    }

    private static void probar(UsuarioDAO dao, String correo, String clave) {
        try {
            Optional<Usuario> usuario = dao.autenticar(correo, clave);
            if (usuario.isPresent()) {
                Usuario u = usuario.get();
                System.out.printf("OK  %-24s -> %s (rol: %s)%n",
                        correo, u.getNombre(), u.getNombreRol());
            } else {
                System.out.printf("DENEGADO  %-24s -> credenciales incorrectas%n", correo);
            }
        } catch (SQLException e) {
            System.err.println("ERROR de base de datos al validar " + correo + ": " + e.getMessage());
        }
    }
}
