package com.nalam.petshop.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexion con la base de datos nalam_petshop.
 * La configuracion se lee desde src/main/resources/db.properties.
 */
public final class ConexionBD {

    private static final Properties CONFIGURACION = new Properties();
    private static final String URL;
    private static final String USUARIO;
    private static final String CLAVE;

    static {
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontro el archivo db.properties en src/main/resources");
            }

            CONFIGURACION.load(entrada);

            String driver = CONFIGURACION.getProperty("db.driver");
            Class.forName(driver);

            URL = CONFIGURACION.getProperty("db.url");
            USUARIO = CONFIGURACION.getProperty("db.usuario");
            CLAVE = CONFIGURACION.getProperty("db.clave", "");

        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "No se pudo inicializar la conexion a la base de datos: " + e.getMessage());
        }
    }

    private ConexionBD() {
    }

    /**
     * Abre una conexion nueva. Quien la solicite debe cerrarla.
     */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /**
     * Cierra varios recursos JDBC sin lanzar excepciones.
     * Util para los bloques finally de los DAO.
     */
    public static void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable recurso : recursos) {
            if (recurso != null) {
                try {
                    recurso.close();
                } catch (Exception ignored) {
                    // Un recurso ya cerrado no debe interrumpir el flujo.
                }
            }
        }
    }
}
