package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Menu principal. Las opciones visibles dependen del rol del usuario.
 */
public class MenuView extends JFrame {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color BARRA = new Color(17, 24, 39);
    private static final Color BARRA_HOVER = new Color(31, 41, 55);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color ACENTO = new Color(37, 99, 235);
    private static final Color BORDE = new Color(229, 231, 235);

    private final Usuario usuario;
    private final Runnable alCerrarSesion;
    private final JPanel panelMenu = new JPanel();
    private final JPanel panelContenido = new JPanel(new BorderLayout());
    private final Map<String, JButton> botonesModulo = new LinkedHashMap<>();
    private Consumer<String> alSeleccionarModulo;

    public MenuView(Usuario usuario, Runnable alCerrarSesion) {
        this.usuario = usuario;
        this.alCerrarSesion = alCerrarSesion;

        setTitle("Nalam Pet Shop - Panel principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(940, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setOpaque(false);
        configurarMenuPorRol();

        add(crearBarraLateral(), BorderLayout.WEST);

        panelContenido.setBackground(FONDO);
        panelContenido.add(crearBienvenida(), BorderLayout.CENTER);
        add(panelContenido, BorderLayout.CENTER);
    }

    public void setAlSeleccionarModulo(Consumer<String> alSeleccionarModulo) {
        this.alSeleccionarModulo = alSeleccionarModulo;
    }

    private void configurarMenuPorRol() {
        String rol = usuario.getNombreRol() == null ? "" : usuario.getNombreRol();

        switch (rol) {
            case "Administrador" -> {
                agregarModulo("Clientes", "clientes");
                agregarModulo("Mascotas", "mascotas");
                agregarModulo("Tipos de servicio", "tipos");
                agregarModulo("Servicios realizados", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas e historial", "consultas");
                agregarModulo("Usuarios", "usuarios");
            }
            case "Recepcionista" -> {
                agregarModulo("Clientes", "clientes");
                agregarModulo("Mascotas", "mascotas");
                agregarModulo("Tipos de servicio", "tipos");
                agregarModulo("Servicios realizados", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas e historial", "consultas");
            }
            case "Estilista" -> {
                agregarModulo("Mascotas", "mascotas");
                agregarModulo("Servicios realizados", "servicios");
                agregarModulo("Consultas e historial", "consultas");
            }
            case "Encargado de Servicios" -> {
                agregarModulo("Tipos de servicio", "tipos");
                agregarModulo("Servicios realizados", "servicios");
                agregarModulo("Consultas e historial", "consultas");
            }
            case "Cajero" -> {
                agregarModulo("Servicios realizados", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas e historial", "consultas");
            }
            case "Cliente" -> {
                agregarModulo("Mi informacion", "mi-info");
                agregarModulo("Mis mascotas", "mis-mascotas");
                agregarModulo("Mi historial", "mi-historial");
                agregarModulo("Mis comprobantes", "mis-comprobantes");
            }
            default -> {
                // Si el rol no coincide, el menu queda sin modulos.
            }
        }
    }

    private void agregarModulo(String texto, String clave) {
        JButton boton = crearBotonBase(texto);
        boton.addActionListener(e -> seleccionarModulo(clave));
        botonesModulo.put(clave, boton);
        panelMenu.add(boton);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 4)));
    }

    private JPanel crearBarraLateral() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBackground(BARRA);
        barra.setPreferredSize(new Dimension(250, 0));
        barra.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel marca = new JLabel("Nalam");
        marca.setForeground(Color.WHITE);
        marca.setFont(new Font("Segoe UI", Font.BOLD, 24));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel submarca = new JLabel("PET SHOP");
        submarca.setForeground(new Color(148, 163, 184));
        submarca.setFont(new Font("Segoe UI", Font.BOLD, 11));
        submarca.setAlignmentX(Component.LEFT_ALIGNMENT);

        barra.add(marca);
        barra.add(submarca);
        barra.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel panelUsuario = new JPanel();
        panelUsuario.setLayout(new BoxLayout(panelUsuario, BoxLayout.Y_AXIS));
        panelUsuario.setBackground(BARRA_HOVER);
        panelUsuario.setBorder(new EmptyBorder(12, 12, 12, 12));
        panelUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        JLabel nombre = new JLabel(usuario.getNombre());
        nombre.setForeground(Color.WHITE);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rol = new JLabel(usuario.getNombreRol());
        rol.setForeground(new Color(148, 163, 184));
        rol.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rol.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelUsuario.add(nombre);
        panelUsuario.add(Box.createRigidArea(new Dimension(0, 4)));
        panelUsuario.add(rol);

        barra.add(panelUsuario);
        barra.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton inicio = crearBotonBase("Inicio");
        inicio.addActionListener(e -> mostrarBienvenida());
        barra.add(inicio);
        barra.add(Box.createRigidArea(new Dimension(0, 8)));

        barra.add(panelMenu);
        barra.add(Box.createVerticalGlue());

        JButton salir = crearBotonBase("Cerrar sesion");
        salir.setForeground(new Color(252, 165, 165));
        salir.addActionListener(e -> cerrarSesion());
        barra.add(salir);

        return barra;
    }

    private JButton crearBotonBase(String texto) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        boton.setPreferredSize(new Dimension(210, 38));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boton.setForeground(new Color(229, 231, 235));
        boton.setBackground(BARRA);
        boton.setBorder(new EmptyBorder(8, 12, 8, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(BARRA_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(BARRA);
            }
        });

        return boton;
    }

    private JPanel crearBienvenida() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 20));
        contenedor.setBackground(FONDO);
        contenedor.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("Hola, " + usuario.getNombre());
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Rol: " + usuario.getNombreRol()
                + "  |  Selecciona un modulo para comenzar.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(titulo);
        textos.add(Box.createRigidArea(new Dimension(0, 6)));
        textos.add(subtitulo);
        contenedor.add(textos, BorderLayout.NORTH);

        JPanel tarjetas = new JPanel(new GridLayout(0, 3, 16, 16));
        tarjetas.setOpaque(false);

        if (botonesModulo.isEmpty()) {
            JLabel vacio = new JLabel("No hay modulos disponibles para este rol.");
            vacio.setForeground(TEXTO_SUAVE);
            vacio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            tarjetas.add(vacio);
        } else {
            for (Map.Entry<String, JButton> entrada : botonesModulo.entrySet()) {
                tarjetas.add(crearTarjetaModulo(entrada.getKey(), entrada.getValue().getText()));
            }
        }

        contenedor.add(tarjetas, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearTarjetaModulo(String clave, String tituloModulo) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 8));
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(18, 18, 18, 18)));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titulo = new JLabel(tituloModulo);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titulo.setForeground(TEXTO);
        titulo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel accion = new JLabel("Abrir modulo >");
        accion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accion.setForeground(ACENTO);
        accion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter abrir = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarModulo(clave);
            }
        };

        tarjeta.addMouseListener(abrir);
        titulo.addMouseListener(abrir);
        accion.addMouseListener(abrir);

        tarjeta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tarjeta.setBackground(new Color(239, 246, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tarjeta.setBackground(TARJETA);
            }
        });

        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(accion, BorderLayout.SOUTH);
        return tarjeta;
    }

    public void mostrarBienvenida() {
        panelContenido.removeAll();
        panelContenido.add(crearBienvenida(), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public void mostrarContenido(JComponent componente) {
        panelContenido.removeAll();
        panelContenido.add(componente, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private void seleccionarModulo(String clave) {
        if (alSeleccionarModulo != null) {
            alSeleccionarModulo.accept(clave);
        } else {
            mostrarModuloEnConstruccion(clave);
        }
    }

    public void mostrarModuloEnConstruccion(String clave) {
        String tituloModulo = botonesModulo.containsKey(clave)
                ? botonesModulo.get(clave).getText()
                : "Modulo";

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBackground(FONDO);

        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(TARJETA);
        tarjeta.setPreferredSize(new Dimension(540, 250));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(26, 28, 26, 28)));

        JLabel titulo = new JLabel(tituloModulo);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(TEXTO);

        JLabel mensaje = new JLabel("<html><div style='width: 460px;'>"
                + descripcionModulo(clave) + "</div></html>");
        mensaje.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mensaje.setForeground(TEXTO_SUAVE);

        JButton volver = new JButton("Volver al inicio");
        volver.setFont(new Font("Segoe UI", Font.BOLD, 13));
        volver.setBackground(ACENTO);
        volver.setForeground(Color.WHITE);
        volver.setFocusPainted(false);
        volver.setBorderPainted(false);
        volver.setOpaque(true);
        volver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        volver.addActionListener(e -> mostrarBienvenida());

        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(mensaje, BorderLayout.CENTER);
        tarjeta.add(volver, BorderLayout.SOUTH);

        contenedor.add(tarjeta);
        panelContenido.removeAll();
        panelContenido.add(contenedor, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private String descripcionModulo(String clave) {
        return switch (clave) {
            case "clientes" -> "Aqui podras registrar, buscar, actualizar y eliminar clientes. "
                    + "Se construira en el Paso 4.";
            case "mascotas" -> "Aqui podras administrar las mascotas de cada cliente. "
                    + "Se construira en el Paso 5.";
            case "tipos" -> "Aqui podras administrar el catalogo de servicios y sus precios. "
                    + "Se construira en el Paso 6.";
            case "servicios" -> "Aqui podras registrar los servicios realizados y consultar el historial. "
                    + "Se construira en el Paso 7.";
            case "comprobantes" -> "Aqui podras generar y consultar los comprobantes de cada servicio. "
                    + "Se construira en el Paso 8.";
            case "consultas" -> "Aqui podras consultar el historial por cliente y el total facturado "
                    + "por tipo de servicio. Se construira en el Paso 9.";
            case "usuarios" -> "Aqui podras administrar las cuentas y los roles del sistema. "
                    + "Se construira despues de los modulos principales.";
            case "mi-info" -> "Aqui podras consultar tus datos personales registrados en Nalam Pet Shop.";
            case "mis-mascotas" -> "Aqui podras consultar las mascotas asociadas a tu cuenta.";
            case "mi-historial" -> "Aqui podras consultar el historial de servicios de tus mascotas.";
            case "mis-comprobantes" -> "Aqui podras consultar los comprobantes emitidos a tu nombre.";
            default -> "Este modulo se habilitara en una proxima etapa.";
        };
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar la sesion?",
                "Cerrar sesion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            Sesion.cerrar();
            if (alCerrarSesion != null) {
                alCerrarSesion.run();
            }
            dispose();
        }
    }
}
