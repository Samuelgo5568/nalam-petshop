package com.nalam.petshop;

import com.nalam.petshop.controlador.UsuarioController;
import com.nalam.petshop.vista.UsuarioView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de usuarios y su controlador.
 */
public class PruebaVistaUsuario {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            UsuarioView vista = new UsuarioView();
            new UsuarioController(vista);

            JFrame ventana = new JFrame("Prueba de vista");
            ventana.setContentPane(vista);
            ventana.pack();
            ventana.dispose();

            System.out.println("Vista de usuarios construida correctamente.");
        });
    }
}
