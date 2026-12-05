package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.LoginView;
import com.nalam.petshop.vista.MenuView;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * Controla el inicio y el cierre de sesion.
 */
public class LoginController {

    private final LoginView vista;
    private final UsuarioDAO usuarioDAO;

    public LoginController(LoginView vista) {
        this.vista = vista;
        this.usuarioDAO = new UsuarioDAO();
        this.vista.alIngresar(e -> intentarIngresar());
    }

    private void intentarIngresar() {
        String correo = vista.getCorreo();
        String contrasena = vista.getContrasena();

        if (correo.isEmpty() || contrasena.isEmpty()) {
            vista.mostrarMensaje("Ingresa tu correo y contrasena.", true);
            return;
        }

        vista.habilitarIngreso(false);
        vista.mostrarMensaje("Validando credenciales...", false);

        SwingWorker<Optional<Usuario>, Void> trabajador = new SwingWorker<>() {
            @Override
            protected Optional<Usuario> doInBackground() throws Exception {
                return usuarioDAO.autenticar(correo, contrasena);
            }

            @Override
            protected void done() {
                vista.habilitarIngreso(true);

                try {
                    Optional<Usuario> resultado = get();

                    if (resultado.isPresent()) {
                        iniciarSesion(resultado.get());
                    } else {
                        vista.mostrarMensaje("Correo o contrasena incorrectos.", true);
                        vista.limpiarContrasena();
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vista.mostrarMensaje("La validacion fue interrumpida.", true);
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause() == null ? e : e.getCause();
                    vista.mostrarMensaje("No se pudo conectar a la base de datos.", true);
                    JOptionPane.showMessageDialog(
                            vista,
                            "Verifica que MySQL este iniciado en XAMPP.\n\nDetalle: " + causa.getMessage(),
                            "Error de conexion",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        trabajador.execute();
    }

    private void iniciarSesion(Usuario usuario) {
        Sesion.iniciar(usuario);

        MenuView menu = new MenuView(usuario, this::volverAlLogin);
        new MenuController(menu);
        menu.setVisible(true);
        vista.dispose();
    }

    private void volverAlLogin() {
        LoginView nuevoLogin = new LoginView();
        new LoginController(nuevoLogin);
        nuevoLogin.setVisible(true);
    }
}
