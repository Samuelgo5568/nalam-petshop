package com.nalam.petshop;

import com.nalam.petshop.controlador.PortalClienteController;
import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.PortalClienteView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye el portal del cliente con la sesion del
 * usuario de prueba.
 */
public class PruebaVistaPortalCliente {

    public static void main(String[] args) throws Exception {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        Usuario usuario = usuarioDAO
                .autenticar("cliente@nalam.com", "Cliente123")
                .orElseThrow();
        Sesion.iniciar(usuario);

        try {
            SwingUtilities.invokeAndWait(() -> {
                PortalClienteView vista = new PortalClienteView();
                new PortalClienteController(vista);

                JFrame ventana = new JFrame("Prueba de vista");
                ventana.setContentPane(vista);
                ventana.pack();
                ventana.dispose();

                System.out.println("Vista del portal del cliente construida correctamente.");
            });
        } finally {
            Sesion.cerrar();
        }
    }
}
