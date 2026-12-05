package com.nalam.petshop;

import com.nalam.petshop.controlador.ConsultaController;
import com.nalam.petshop.vista.ConsultaView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de consultas y su controlador.
 */
public class PruebaVistaConsulta {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConsultaView vista = new ConsultaView();
            new ConsultaController(vista);

            JFrame ventana = new JFrame("Prueba de vista");
            ventana.setContentPane(vista);
            ventana.pack();
            ventana.dispose();

            System.out.println("Vista de consultas construida correctamente.");
        });
    }
}
