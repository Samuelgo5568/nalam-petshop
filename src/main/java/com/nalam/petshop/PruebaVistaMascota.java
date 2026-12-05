package com.nalam.petshop;

import com.nalam.petshop.controlador.MascotaController;
import com.nalam.petshop.vista.MascotaView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de mascotas y su controlador sin
 * mostrar la ventana.
 */
public class PruebaVistaMascota {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MascotaView vista = new MascotaView();
            new MascotaController(vista);

            JFrame ventana = new JFrame("Prueba de vista");
            ventana.setContentPane(vista);
            ventana.pack();
            ventana.dispose();

            System.out.println("Vista de mascotas construida correctamente.");
        });
    }
}
