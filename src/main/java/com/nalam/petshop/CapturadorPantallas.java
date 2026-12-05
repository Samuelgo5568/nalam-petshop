package com.nalam.petshop;

import com.nalam.petshop.controlador.ClienteController;
import com.nalam.petshop.controlador.ComprobanteController;
import com.nalam.petshop.controlador.ConsultaController;
import com.nalam.petshop.controlador.MascotaController;
import com.nalam.petshop.controlador.MenuController;
import com.nalam.petshop.controlador.PortalClienteController;
import com.nalam.petshop.controlador.ServicioRealizadoController;
import com.nalam.petshop.controlador.TipoServicioController;
import com.nalam.petshop.controlador.UsuarioController;
import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.ClienteView;
import com.nalam.petshop.vista.ComprobanteView;
import com.nalam.petshop.vista.ConsultaView;
import com.nalam.petshop.vista.LoginView;
import com.nalam.petshop.vista.MascotaView;
import com.nalam.petshop.vista.MenuView;
import com.nalam.petshop.vista.PortalClienteView;
import com.nalam.petshop.vista.ServicioRealizadoView;
import com.nalam.petshop.vista.TipoServicioView;
import com.nalam.petshop.vista.UsuarioView;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Genera capturas PNG de las pantallas reales de la aplicación Swing.
 * Se ejecuta con: mvn exec:java -Dexec.mainClass=com.nalam.petshop.CapturadorPantallas
 */
public class CapturadorPantallas {

    private static final Path SALIDA = Paths.get("capturas");
    private static final int ESCALA = 2;

    public static void main(String[] args) throws Exception {
        configurarLookAndFeel();
        Files.createDirectories(SALIDA);

        Usuario admin = new UsuarioDAO()
                .autenticar("admin@nalam.com", "Admin123")
                .orElseThrow();

        Sesion.iniciar(admin);
        capturarLogin();

        MenuView menu = new MenuView(admin, () -> {
        });
        new MenuController(menu);
        prepararVentana(menu, 1080, 680);

        capturar(menu, "02-menu-principal.png", 1080, 680);

        ClienteView clienteView = new ClienteView();
        new ClienteController(clienteView, id -> {
        });
        mostrar(menu, "clientes", clienteView);
        capturar(menu, "03-clientes.png", 1080, 680);

        MascotaView mascotaView = new MascotaView();
        new MascotaController(mascotaView);
        mostrar(menu, "mascotas", mascotaView);
        capturar(menu, "04-mascotas.png", 1080, 680);

        TipoServicioView tipoView = new TipoServicioView();
        new TipoServicioController(tipoView, false);
        mostrar(menu, "tipos", tipoView);
        capturar(menu, "05-tipos-servicio.png", 1080, 680);

        ServicioRealizadoView servicioView = new ServicioRealizadoView();
        new ServicioRealizadoController(servicioView, true, true, () -> {
        });
        mostrar(menu, "servicios", servicioView);
        capturar(menu, "06-servicios.png", 1080, 680);

        ComprobanteView comprobanteView = new ComprobanteView();
        new ComprobanteController(comprobanteView, true, true);
        mostrar(menu, "comprobantes", comprobanteView);
        capturar(menu, "07-comprobantes.png", 1080, 680);

        comprobanteView.seleccionarComprobante(1);
        menu.validate();
        capturar(menu, "08-comprobante-detalle.png", 1080, 680);

        ConsultaView consultaView = new ConsultaView();
        new ConsultaController(consultaView);
        mostrar(menu, "consultas", consultaView);
        capturar(menu, "09-consultas.png", 1080, 680);

        UsuarioView usuarioView = new UsuarioView();
        new UsuarioController(usuarioView);
        mostrar(menu, "usuarios", usuarioView);
        capturar(menu, "10-usuarios.png", 1080, 680);

        menu.dispose();

        Usuario cliente = new UsuarioDAO()
                .autenticar("cliente@nalam.com", "Cliente123")
                .orElseThrow();
        Sesion.iniciar(cliente);

        MenuView menuCliente = new MenuView(cliente, () -> {
        });
        new MenuController(menuCliente);
        prepararVentana(menuCliente, 1080, 680);

        PortalClienteView portal = new PortalClienteView();
        new PortalClienteController(portal);
        menuCliente.marcarActivo("mi-info");
        menuCliente.mostrarContenido(portal);
        menuCliente.validate();

        menuCliente.marcarActivo("mi-info");
        portal.setTab(0);
        menuCliente.validate();
        capturar(menuCliente, "11-portal-cliente-datos.png", 1080, 680);

        menuCliente.marcarActivo("mis-mascotas");
        portal.setTab(1);
        menuCliente.validate();
        capturar(menuCliente, "12-portal-cliente-mascotas.png", 1080, 680);

        menuCliente.marcarActivo("mi-historial");
        portal.setTab(2);
        menuCliente.validate();
        capturar(menuCliente, "13-portal-cliente-historial.png", 1080, 680);

        menuCliente.marcarActivo("mis-comprobantes");
        portal.setTab(3);
        menuCliente.validate();
        capturar(menuCliente, "14-portal-cliente-comprobantes.png", 1080, 680);

        menuCliente.dispose();
        Sesion.cerrar();

        System.out.println("Capturas generadas en: " + SALIDA.toAbsolutePath());
    }

    private static void capturarLogin() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginView login = new LoginView();
            prepararVentana(login, 780, 470);
            try {
                capturar(login, "01-login.png", 780, 470);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                login.dispose();
            }
        });
    }

    private static void prepararVentana(javax.swing.JFrame ventana, int ancho, int alto) {
        ventana.setSize(ancho, alto);
        ventana.setLocation(-3000, -3000);
        ventana.setVisible(true);
        ventana.validate();
    }

    private static void mostrar(MenuView menu, String clave, JComponent contenido) {
        menu.marcarActivo(clave);
        menu.mostrarContenido(contenido);
        menu.validate();
        menu.doLayout();
    }

    private static void capturar(Component componente, String nombre, int ancho, int alto)
            throws IOException {

        Component objetivo = componente;

        if (componente instanceof javax.swing.JFrame frame) {
            frame.validate();
            objetivo = frame.getContentPane();
        }

        int anchoReal = objetivo.getWidth() > 0 ? objetivo.getWidth() : ancho;
        int altoReal = objetivo.getHeight() > 0 ? objetivo.getHeight() : alto;
        objetivo.setSize(anchoReal, altoReal);
        objetivo.doLayout();

        BufferedImage imagen = new BufferedImage(
                anchoReal * ESCALA, altoReal * ESCALA, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(ESCALA, ESCALA);
        objetivo.printAll(g);
        g.dispose();

        ImageIO.write(imagen, "png", SALIDA.resolve(nombre).toFile());
        System.out.println("Captura: " + nombre + " (" + anchoReal + "x" + altoReal + ")");
    }

    private static void configurarLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se conserva el look and feel por defecto.
        }
    }
}
