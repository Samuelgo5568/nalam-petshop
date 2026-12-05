package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Menu principal con barra lateral y resumen del dia.
 */
public class MenuView extends JFrame {

    private static final DateTimeFormatter FORMATO_DIA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Usuario usuario;
    private final Runnable alCerrarSesion;
    private final JPanel panelMenu = new JPanel();
    private final JPanel panelContenido = new JPanel(new BorderLayout());
    private final Map<String, JButton> botonesModulo = new LinkedHashMap<>();
    private Consumer<String> alSeleccionarModulo;

    private final JLabel etiquetaClientes = numeroDashboard();
    private final JLabel etiquetaMascotas = numeroDashboard();
    private final JLabel etiquetaServiciosDia = numeroDashboard();
    private final JLabel etiquetaComprobantes = numeroDashboard();

    private final DefaultTableModel modeloUltimos = new DefaultTableModel(
            new Object[]{"Fecha", "Mascota", "Servicio", "Atendido por"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaUltimos = new JTable(modeloUltimos);
    private JButton botonInicio;
    private String claveActiva = "inicio";

    public MenuView(Usuario usuario, Runnable alCerrarSesion) {
        this.usuario = usuario;
        this.alCerrarSesion = alCerrarSesion;

        setTitle("Nalam Pet Shop - Menú principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(940, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.FONDO);

        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setOpaque(false);
        configurarMenuPorRol();

        add(crearBarraLateral(), BorderLayout.WEST);

        panelContenido.setBackground(UiTheme.FONDO);
        add(panelContenido, BorderLayout.CENTER);

        UiTheme.estiloTabla(tablaUltimos);
        tablaUltimos.getColumnModel().getColumn(0).setPreferredWidth(110);
        tablaUltimos.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaUltimos.getColumnModel().getColumn(2).setPreferredWidth(220);
        tablaUltimos.getColumnModel().getColumn(3).setPreferredWidth(180);

        mostrarBienvenida();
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
                agregarModulo("Servicios", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas", "consultas");
                agregarModulo("Usuarios y roles", "usuarios");
            }
            case "Recepcionista" -> {
                agregarModulo("Clientes", "clientes");
                agregarModulo("Mascotas", "mascotas");
                agregarModulo("Tipos de servicio", "tipos");
                agregarModulo("Servicios", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas", "consultas");
            }
            case "Estilista" -> {
                agregarModulo("Mascotas", "mascotas");
                agregarModulo("Servicios", "servicios");
                agregarModulo("Consultas", "consultas");
            }
            case "Encargado de Servicios" -> {
                agregarModulo("Tipos de servicio", "tipos");
                agregarModulo("Servicios", "servicios");
                agregarModulo("Consultas", "consultas");
            }
            case "Cajero" -> {
                agregarModulo("Servicios", "servicios");
                agregarModulo("Comprobantes", "comprobantes");
                agregarModulo("Consultas", "consultas");
            }
            case "Cliente" -> {
                agregarModulo("Mi información", "mi-info");
                agregarModulo("Mis mascotas", "mis-mascotas");
                agregarModulo("Mi historial", "mi-historial");
                agregarModulo("Mis comprobantes", "mis-comprobantes");
            }
            default -> {
                // Sin modulos adicionales.
            }
        }
    }

    private void agregarModulo(String texto, String clave) {
        JButton boton = crearBotonMenu(texto, clave);
        botonesModulo.put(clave, boton);
        panelMenu.add(boton);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 3)));
    }

    private JPanel crearBarraLateral() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBackground(UiTheme.TEAL_DARK);
        barra.setPreferredSize(new Dimension(220, 0));
        barra.setBorder(new EmptyBorder(22, 14, 18, 14));

        JLabel marca = new JLabel("NALAM");
        marca.setForeground(Color.WHITE);
        marca.setFont(new Font("Segoe UI", Font.BOLD, 21));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel submarca = new JLabel("Pet Shop");
        submarca.setForeground(new Color(203, 213, 225));
        submarca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        submarca.setAlignmentX(Component.LEFT_ALIGNMENT);

        barra.add(marca);
        barra.add(submarca);
        barra.add(Box.createRigidArea(new Dimension(0, 22)));

        botonInicio = crearBotonMenu("Inicio", "inicio");
        botonInicio.addActionListener(e -> mostrarBienvenida());
        barra.add(botonInicio);
        barra.add(Box.createRigidArea(new Dimension(0, 6)));

        barra.add(panelMenu);
        barra.add(Box.createVerticalGlue());

        JLabel linea = new JLabel(" ");
        linea.setOpaque(true);
        linea.setBackground(new Color(45, 90, 88));
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        linea.setPreferredSize(new Dimension(0, 1));
        barra.add(linea);
        barra.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel nombre = new JLabel(usuario.getNombre());
        nombre.setForeground(Color.WHITE);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rol = new JLabel(usuario.getNombreRol());
        rol.setForeground(new Color(148, 163, 184));
        rol.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rol.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton salir = UiTheme.enlace("Cerrar sesión");
        salir.setForeground(new Color(203, 213, 225));
        salir.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        salir.setAlignmentX(Component.LEFT_ALIGNMENT);
        salir.addActionListener(e -> cerrarSesion());

        barra.add(nombre);
        barra.add(Box.createRigidArea(new Dimension(0, 3)));
        barra.add(rol);
        barra.add(Box.createRigidArea(new Dimension(0, 6)));
        barra.add(salir);

        return barra;
    }

    private JButton crearBotonMenu(String texto, String clave) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        boton.setPreferredSize(new Dimension(190, 38));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boton.setForeground(new Color(229, 231, 235));
        boton.setBackground(UiTheme.TEAL_DARK);
        boton.setBorder(new EmptyBorder(8, 12, 8, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setUI(new BasicButtonUI());
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.putClientProperty("clave", clave);
        boton.putClientProperty("activo", false);

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(UiTheme.TEAL_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boolean activo = Boolean.TRUE.equals(boton.getClientProperty("activo"));
                boton.setBackground(activo ? UiTheme.TEAL_ACTIVE : UiTheme.TEAL_DARK);
            }
        });

        boton.addActionListener(e -> seleccionarModulo(clave));
        return boton;
    }

    public void marcarActivo(String clave) {
        claveActiva = clave;

        marcarBoton(botonInicio, "inicio".equals(clave));
        for (Map.Entry<String, JButton> entrada : botonesModulo.entrySet()) {
            marcarBoton(entrada.getValue(), entrada.getKey().equals(clave));
        }
    }

    private void marcarBoton(JButton boton, boolean activo) {
        if (boton == null) {
            return;
        }
        boton.putClientProperty("activo", activo);
        boton.setBackground(activo ? UiTheme.TEAL_ACTIVE : UiTheme.TEAL_DARK);
        boton.setForeground(activo ? Color.WHITE : new Color(229, 231, 235));
    }

    private void seleccionarModulo(String clave) {
        marcarActivo(clave);
        if (alSeleccionarModulo != null) {
            alSeleccionarModulo.accept(clave);
        } else {
            mostrarModuloEnConstruccion(clave);
        }
    }

    private JPanel crearDashboard() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 18));
        contenedor.setBackground(UiTheme.FONDO);
        contenedor.setBorder(new EmptyBorder(24, 28, 22, 28));

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Bienvenido(a), " + usuario.getNombre());
        titulo.setFont(UiTheme.TITULO_GRANDE);
        titulo.setForeground(UiTheme.TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                titulo.getPreferredSize().height));

        JLabel subtitulo = new JLabel(
                "Seleccione un módulo del menú o consulte el resumen del día.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(UiTheme.TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                subtitulo.getPreferredSize().height));

        encabezado.add(titulo);
        encabezado.add(Box.createRigidArea(new Dimension(0, 5)));
        encabezado.add(subtitulo);
        contenedor.add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 14, 0));
        tarjetas.setOpaque(false);
        tarjetas.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjetas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        tarjetas.add(crearTarjetaResumen("Clientes", etiquetaClientes));
        tarjetas.add(crearTarjetaResumen("Mascotas", etiquetaMascotas));
        tarjetas.add(crearTarjetaResumen("Servicios del día", etiquetaServiciosDia));
        tarjetas.add(crearTarjetaResumen("Comprobantes emitidos", etiquetaComprobantes));
        centro.add(tarjetas);
        centro.add(Box.createRigidArea(new Dimension(0, 18)));

        JLabel tituloTabla = new JLabel("Últimos servicios registrados");
        tituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tituloTabla.setForeground(UiTheme.TEXTO);
        tituloTabla.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(tituloTabla);
        centro.add(Box.createRigidArea(new Dimension(0, 10)));

        JScrollPane scroll = UiTheme.scrollTabla(tablaUltimos);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setPreferredSize(new Dimension(760, 190));
        centro.add(scroll);
        centro.add(Box.createRigidArea(new Dimension(0, 16)));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setOpaque(false);
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton nuevoServicio = UiTheme.botonPrimario("Nuevo servicio");
        nuevoServicio.addActionListener(e -> seleccionarModulo("servicios"));

        JButton nuevoCliente = UiTheme.botonContorno("Nuevo cliente");
        nuevoCliente.addActionListener(e -> seleccionarModulo("clientes"));

        acciones.add(nuevoServicio);
        acciones.add(nuevoCliente);
        centro.add(acciones);

        contenedor.add(centro, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearTarjetaResumen(String texto, JLabel valor) {
        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, UiTheme.BORDE);
        tarjeta.setLayout(new BorderLayout(0, 2));
        tarjeta.setBorder(new EmptyBorder(12, 16, 12, 16));

        valor.setForeground(UiTheme.TEXTO);
        tarjeta.add(valor, BorderLayout.CENTER);

        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(UiTheme.TEXTO_SUAVE);
        tarjeta.add(label, BorderLayout.SOUTH);
        return tarjeta;
    }

    public void setResumen(int clientes, int mascotas, int serviciosDia,
                           int comprobantes, List<RegistroHistorial> ultimos) {
        etiquetaClientes.setText(String.valueOf(clientes));
        etiquetaMascotas.setText(String.valueOf(mascotas));
        etiquetaServiciosDia.setText(String.valueOf(serviciosDia));
        etiquetaComprobantes.setText(String.valueOf(comprobantes));

        modeloUltimos.setRowCount(0);
        if (ultimos == null || ultimos.isEmpty()) {
            modeloUltimos.addRow(new Object[]{"Sin registros", "", "", ""});
            return;
        }

        int limite = Math.min(5, ultimos.size());
        for (int i = 0; i < limite; i++) {
            RegistroHistorial registro = ultimos.get(i);
            modeloUltimos.addRow(new Object[]{
                    registro.getFechaHora() == null
                            ? ""
                            : FORMATO_DIA.format(registro.getFechaHora()),
                    registro.getNombreMascota(),
                    registro.getNombreServicio(),
                    registro.getNombreUsuario()
            });
        }
    }

    public void mostrarBienvenida() {
        marcarActivo("inicio");
        panelContenido.removeAll();
        panelContenido.add(crearDashboard(), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public void mostrarContenido(JComponent componente) {
        panelContenido.removeAll();
        panelContenido.add(componente, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public void mostrarModuloEnConstruccion(String clave) {
        String tituloModulo = botonesModulo.containsKey(clave)
                ? botonesModulo.get(clave).getText()
                : "Módulo";

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBackground(UiTheme.FONDO);

        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, UiTheme.BORDE);
        tarjeta.setLayout(new BorderLayout(0, 14));
        tarjeta.setPreferredSize(new Dimension(540, 220));
        tarjeta.setBorder(new EmptyBorder(26, 28, 26, 28));

        JLabel titulo = new JLabel(tituloModulo);
        titulo.setFont(UiTheme.TITULO);
        titulo.setForeground(UiTheme.TEXTO);

        JLabel mensaje = new JLabel("<html><div style='width: 460px;'>"
                + descripcionModulo(clave) + "</div></html>");
        mensaje.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mensaje.setForeground(UiTheme.TEXTO_SUAVE);

        JButton volver = UiTheme.botonPrimario("Volver al inicio");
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
            case "clientes" -> "Módulo de gestión de clientes.";
            case "mascotas" -> "Módulo de gestión de mascotas.";
            case "tipos" -> "Módulo del catálogo de servicios.";
            case "servicios" -> "Módulo de registro y seguimiento de servicios.";
            case "comprobantes" -> "Módulo de generación de comprobantes.";
            case "consultas" -> "Módulo de consultas e historial.";
            case "usuarios" -> "Módulo de usuarios y roles.";
            case "mi-info" -> "Consulta de tus datos personales.";
            case "mis-mascotas" -> "Consulta de tus mascotas.";
            case "mi-historial" -> "Historial de servicios de tus mascotas.";
            case "mis-comprobantes" -> "Comprobantes emitidos a tu nombre.";
            default -> "Este módulo se habilitará en una próxima etapa.";
        };
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar la sesión?",
                "Cerrar sesión",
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

    private static JLabel numeroDashboard() {
        JLabel label = new JLabel("0");
        label.setFont(UiTheme.NUMERO);
        return label;
    }
}
