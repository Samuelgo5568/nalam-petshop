package com.nalam.petshop.vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;

/**
 * Pantalla de inicio de sesion.
 */
public class LoginView extends JFrame {

    private final JTextField campoCorreo = UiTheme.campo("usuario@nalam.com");
    private final JPasswordField campoContrasena = new JPasswordField();
    private final JButton botonIngresar = UiTheme.botonPrimario("Ingresar");
    private final JLabel etiquetaMensaje = new JLabel(" ");

    public LoginView() {
        super("Nalam Pet Shop - Inicio de sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(780, 470);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(UiTheme.FONDO);

        add(crearTarjeta());
        getRootPane().setDefaultButton(botonIngresar);
    }

    private JPanel crearTarjeta() {
        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, UiTheme.BORDE);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(new EmptyBorder(28, 34, 24, 34));
        tarjeta.setPreferredSize(new Dimension(370, 380));

        JLabel titulo = new JLabel("NALAM PET SHOP");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(UiTheme.TEAL);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                titulo.getPreferredSize().height));

        JLabel subtitulo = new JLabel("Sistema de gestión de servicios");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(UiTheme.TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                subtitulo.getPreferredSize().height));

        tarjeta.add(titulo);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 6)));
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 24)));

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);
        formulario.setAlignmentX(Component.CENTER_ALIGNMENT);
        formulario.setMaximumSize(new Dimension(300, 220));

        JLabel labelCorreo = UiTheme.etiquetaCampo("Correo electrónico");
        labelCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoCorreo.setMaximumSize(new Dimension(300, 36));
        campoCorreo.setPreferredSize(new Dimension(300, 36));

        JLabel labelClave = UiTheme.etiquetaCampo("Contraseña");
        labelClave.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        UiTheme.estiloCampo(campoContrasena);
        campoContrasena.setMaximumSize(new Dimension(300, 36));
        campoContrasena.setPreferredSize(new Dimension(300, 36));

        formulario.add(labelCorreo);
        formulario.add(Box.createRigidArea(new Dimension(0, 5)));
        formulario.add(campoCorreo);
        formulario.add(Box.createRigidArea(new Dimension(0, 14)));
        formulario.add(labelClave);
        formulario.add(Box.createRigidArea(new Dimension(0, 5)));
        formulario.add(campoContrasena);

        tarjeta.add(formulario);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 8)));

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaMensaje.setForeground(UiTheme.ROJO);
        etiquetaMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        tarjeta.add(etiquetaMensaje);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 8)));

        botonIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);
        botonIngresar.setMaximumSize(new Dimension(300, 40));
        botonIngresar.setPreferredSize(new Dimension(300, 40));
        tarjeta.add(botonIngresar);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 18)));

        JLabel acceso = new JLabel("Acceso según el rol asignado al usuario");
        acceso.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        acceso.setForeground(UiTheme.TEXTO_SUAVE);
        acceso.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roles = new JLabel(
                "Administrador · Recepcionista · Estilista · Encargado · Cajero · Cliente");
        roles.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        roles.setForeground(new Color(156, 163, 175));
        roles.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(acceso);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 4)));
        tarjeta.add(roles);

        return tarjeta;
    }

    public String getCorreo() {
        return campoCorreo.getText().trim();
    }

    public String getContrasena() {
        return new String(campoContrasena.getPassword());
    }

    public void alIngresar(ActionListener listener) {
        botonIngresar.addActionListener(listener);
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error ? UiTheme.ROJO : UiTheme.TEAL);
    }

    public void habilitarIngreso(boolean habilitado) {
        botonIngresar.setEnabled(habilitado);
        campoCorreo.setEnabled(habilitado);
        campoContrasena.setEnabled(habilitado);
    }

    public void limpiarContrasena() {
        campoContrasena.setText("");
        campoContrasena.requestFocusInWindow();
    }
}
