package com.nalam.petshop;

import com.nalam.petshop.controlador.ClienteController;
import com.nalam.petshop.vista.ClienteView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de clientes y su controlador sin
 * mostrar la ventana, para detectar errores de inicializacion.
 */
public class PruebaVistaCliente {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ClienteView vista = new ClienteView();
            new ClienteController(vista);

            JFrame ventana = new JFrame("Prueba de vista");
            ventana.setContentPane(vista);
            ventana.pack();
            ventana.dispose();

            System.out.println("Vista de clientes construida correctamente.");
        });
    }
}
