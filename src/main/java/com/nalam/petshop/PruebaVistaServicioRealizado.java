package com.nalam.petshop;

import com.nalam.petshop.controlador.ServicioRealizadoController;
import com.nalam.petshop.vista.ServicioRealizadoView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de servicios en modo edicion y en
 * modo consulta sin mostrar las ventanas.
 */
public class PruebaVistaServicioRealizado {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            probar(true, true);
            probar(false, false);
            System.out.println("Vista de servicios construida correctamente.");
        });
    }

    private static void probar(boolean puedeEditar, boolean puedeEliminar) {
        ServicioRealizadoView vista = new ServicioRealizadoView();
        new ServicioRealizadoController(vista, puedeEditar, puedeEliminar);

        JFrame ventana = new JFrame("Prueba de vista");
        ventana.setContentPane(vista);
        ventana.pack();
        ventana.dispose();
    }
}
