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
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

/**
 * Pantalla de inicio de sesion.
 */
public class LoginView extends JFrame {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color ROJO = new Color(185, 28, 28);

    private final JTextField campoCorreo = new JTextField();
    private final JPasswordField campoContrasena = new JPasswordField();
    private final JButton botonIngresar = new JButton("Ingresar");
    private final JLabel etiquetaMensaje = new JLabel(" ");

    public LoginView() {
        super("Nalam Pet Shop - Inicio de sesion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(450, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO);

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(botonIngresar);
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(17, 24, 39));
        panel.setBorder(new EmptyBorder(30, 34, 26, 34));

        JLabel titulo = new JLabel("Nalam Pet Shop");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Sistema de gestion de servicios");
        subtitulo.setForeground(new Color(148, 163, 184));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);

        return panel;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBackground(FONDO);
        contenedor.setBorder(new EmptyBorder(26, 34, 34, 34));

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(22, 26, 24, 26)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 4, 0);

        JLabel titulo = new JLabel("Iniciar sesion");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy++;
        JLabel ayuda = new JLabel("Ingresa con tu correo y contrasena.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 20, 0);
        tarjeta.add(ayuda, gbc);

        gbc.gridy++;
        JLabel labelCorreo = new JLabel("Correo electronico");
        labelCorreo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelCorreo.setForeground(TEXTO);
        gbc.insets = new Insets(0, 0, 6, 0);
        tarjeta.add(labelCorreo, gbc);

        gbc.gridy++;
        campoCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoCorreo.setForeground(TEXTO);
        campoCorreo.setPreferredSize(new Dimension(310, 38));
        campoCorreo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(7, 9, 7, 9)));
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(campoCorreo, gbc);

        gbc.gridy++;
        JLabel labelClave = new JLabel("Contrasena");
        labelClave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelClave.setForeground(TEXTO);
        gbc.insets = new Insets(0, 0, 6, 0);
        tarjeta.add(labelClave, gbc);

        gbc.gridy++;
        campoContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoContrasena.setForeground(TEXTO);
        campoContrasena.setPreferredSize(new Dimension(310, 38));
        campoContrasena.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(7, 9, 7, 9)));
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(campoContrasena, gbc);

        gbc.gridy++;
        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaMensaje.setForeground(ROJO);
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(etiquetaMensaje, gbc);

        gbc.gridy++;
        botonIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botonIngresar.setBackground(AZUL);
        botonIngresar.setForeground(Color.WHITE);
        botonIngresar.setFocusPainted(false);
        botonIngresar.setBorderPainted(false);
        botonIngresar.setOpaque(true);
        botonIngresar.setPreferredSize(new Dimension(310, 42));
        botonIngresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(botonIngresar, gbc);

        contenedor.add(tarjeta);
        return contenedor;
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
        etiquetaMensaje.setForeground(error ? ROJO : AZUL);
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
