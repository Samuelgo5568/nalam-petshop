package com.nalam.petshop;

import com.nalam.petshop.controlador.MenuController;
import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.vista.LoginView;
import com.nalam.petshop.vista.MenuView;

import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye el login y el menu principal sin mostrarlos.
 */
public class PruebaVistaLoginMenu {

    public static void main(String[] args) throws Exception {
        Usuario usuario = new UsuarioDAO()
                .autenticar("admin@nalam.com", "Admin123")
                .orElseThrow();

        SwingUtilities.invokeAndWait(() -> {
            LoginView login = new LoginView();
            login.dispose();

            MenuView menu = new MenuView(usuario, () -> {
            });
            new MenuController(menu);
            menu.dispose();

            System.out.println("Login y menú principal construidos correctamente.");
        });
    }
}
