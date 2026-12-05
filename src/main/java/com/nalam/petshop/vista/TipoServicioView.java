package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.TipoServicio;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modulo del catalogo de tipos de servicio.
 */
public class TipoServicioView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(185, 28, 28);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color NARANJA = new Color(180, 83, 9);
    private static final Color BORDE = new Color(229, 231, 235);

    private final JTextField campoNombre = new JTextField();
    private final JTextArea campoDescripcion = new JTextArea(3, 20);
    private final JTextField campoPrecio = new JTextField();

    private final JButton botonGuardar = crearBoton("Guardar", AZUL, Color.WHITE);
    private final JButton botonEliminar = crearBoton("Eliminar", ROJO, Color.WHITE);
    private final JButton botonLimpiar = crearBoton("Limpiar", new Color(229, 231, 235), TEXTO);

    private final JTextField campoBusqueda = new JTextField();
    private final JButton botonBuscar = crearBoton("Buscar", AZUL, Color.WHITE);
    private final JButton botonVerTodos = crearBoton("Ver todos", new Color(229, 231, 235), TEXTO);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Servicio", "Descripción", "Precio base"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);
    private final JLabel etiquetaConteo = new JLabel("0 servicios");
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JLabel etiquetaSoloLectura = new JLabel(
            "Modo consulta: tu rol puede ver el catálogo, pero no modificarlo.");
    private final List<TipoServicio> servicios = new ArrayList<>();

    private TipoServicio servicioSeleccionado;
    private boolean soloLectura;

    public TipoServicioView() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        limpiarFormulario();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titulo = new JLabel("Tipos de servicio");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Administra el catálogo de servicios y los precios base de Nalam Pet Shop.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        etiquetaSoloLectura.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiquetaSoloLectura.setForeground(NARANJA);
        etiquetaSoloLectura.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaSoloLectura.setVisible(false);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(etiquetaSoloLectura);
        return panel;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(20, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearPanelTabla(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(370, 0));

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(20, 22, 20, 22)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 4, 0);

        JLabel titulo = new JLabel("Datos del servicio");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy = 1;
        JLabel ayuda = new JLabel("Define el nombre, la descripción y el precio base.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 16, 0);
        tarjeta.add(ayuda, gbc);

        estilizarCampo(campoNombre);
        estilizarCampo(campoPrecio);

        campoDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campoDescripcion.setForeground(TEXTO);
        campoDescripcion.setLineWrap(true);
        campoDescripcion.setWrapStyleWord(true);
        campoDescripcion.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scrollDescripcion = new JScrollPane(campoDescripcion);
        scrollDescripcion.setPreferredSize(new Dimension(280, 80));
        scrollDescripcion.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));

        int fila = 2;
        fila = agregarCampo(tarjeta, gbc, fila, "Nombre del servicio *", campoNombre);
        fila = agregarCampo(tarjeta, gbc, fila, "Descripción", scrollDescripcion);
        fila = agregarCampo(tarjeta, gbc, fila,
                "Precio base * (ej. 25000.00)", campoPrecio);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonEliminar);
        botones.add(botonLimpiar);

        gbc.gridy = fila;
        gbc.insets = new Insets(6, 0, 0, 0);
        tarjeta.add(botones, gbc);

        JLabel nota = new JLabel("Los campos con * son obligatorios.");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        nota.setForeground(TEXTO_SUAVE);

        contenedor.add(tarjeta, BorderLayout.NORTH);
        contenedor.add(nota, BorderLayout.SOUTH);
        return contenedor;
    }

    private int agregarCampo(JPanel panel, GridBagConstraints gbc, int fila,
                             String etiqueta, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);

        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXTO);
        panel.add(label, gbc);

        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(campo, gbc);

        return fila + 2;
    }

    private JPanel crearPanelTabla() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);

        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraBusqueda.setOpaque(false);

        JLabel labelBuscar = new JLabel("Buscar:");
        labelBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelBuscar.setForeground(TEXTO);

        estilizarCampo(campoBusqueda);
        campoBusqueda.setPreferredSize(new Dimension(250, 34));

        barraBusqueda.add(labelBuscar);
        barraBusqueda.add(campoBusqueda);
        barraBusqueda.add(botonBuscar);
        barraBusqueda.add(botonVerTodos);
        contenedor.add(barraBusqueda, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        contenedor.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(12, 0));
        pie.setOpaque(false);

        etiquetaConteo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaConteo.setForeground(TEXTO_SUAVE);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaMensaje.setForeground(TEXTO_SUAVE);
        etiquetaMensaje.setHorizontalAlignment(SwingConstants.RIGHT);

        pie.add(etiquetaConteo, BorderLayout.WEST);
        pie.add(etiquetaMensaje, BorderLayout.CENTER);
        contenedor.add(pie, BorderLayout.SOUTH);

        return contenedor;
    }

    private void configurarTabla() {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setReorderingAllowed(false);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(330);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = tabla.getSelectedRow();
            if (filaVista < 0) {
                return;
            }

            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < servicios.size()) {
                servicioSeleccionado = servicios.get(filaModelo);
                cargarFormulario(servicioSeleccionado);
                if (!soloLectura) {
                    botonGuardar.setText("Actualizar");
                    botonEliminar.setEnabled(true);
                }
            }
        });
    }

    private void cargarFormulario(TipoServicio servicio) {
        campoNombre.setText(valor(servicio.getNombreServicio()));
        campoDescripcion.setText(valor(servicio.getDescripcion()));
        campoDescripcion.setCaretPosition(0);
        campoPrecio.setText(servicio.getPrecioBase() == null
                ? ""
                : servicio.getPrecioBase().toPlainString());
    }

    public void setServicios(List<TipoServicio> lista) {
        servicios.clear();
        servicios.addAll(lista);

        modelo.setRowCount(0);
        for (TipoServicio servicio : lista) {
            modelo.addRow(new Object[]{
                    servicio.getIdTipoServicio(),
                    servicio.getNombreServicio(),
                    valor(servicio.getDescripcion()),
                    formatearPrecio(servicio.getPrecioBase())
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " servicio" : " servicios"));
        limpiarFormulario();
    }

    public void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;

        etiquetaSoloLectura.setVisible(soloLectura);
        campoNombre.setEnabled(!soloLectura);
        campoDescripcion.setEnabled(!soloLectura);
        campoPrecio.setEnabled(!soloLectura);
        botonGuardar.setEnabled(!soloLectura);
        botonLimpiar.setEnabled(!soloLectura);
        botonEliminar.setEnabled(!soloLectura && servicioSeleccionado != null);

        revalidate();
        repaint();
    }

    public void limpiarFormulario() {
        servicioSeleccionado = null;
        campoNombre.setText("");
        campoDescripcion.setText("");
        campoPrecio.setText("");
        tabla.clearSelection();
        botonGuardar.setText("Guardar");
        botonGuardar.setEnabled(!soloLectura);
        botonLimpiar.setEnabled(!soloLectura);
        botonEliminar.setEnabled(false);
        etiquetaMensaje.setText(" ");
        campoNombre.requestFocusInWindow();
    }

    public TipoServicio getServicioSeleccionado() {
        return servicioSeleccionado;
    }

    public String getNombreServicio() {
        return campoNombre.getText().trim();
    }

    public String getDescripcion() {
        return campoDescripcion.getText().trim();
    }

    public String getPrecio() {
        return campoPrecio.getText().trim();
    }

    public String getTextoBusqueda() {
        return campoBusqueda.getText().trim();
    }

    public void limpiarBusqueda() {
        campoBusqueda.setText("");
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error ? ROJO : VERDE);
    }

    public void alGuardar(ActionListener listener) {
        botonGuardar.addActionListener(listener);
    }

    public void alEliminar(ActionListener listener) {
        botonEliminar.addActionListener(listener);
    }

    public void alLimpiar(ActionListener listener) {
        botonLimpiar.addActionListener(listener);
    }

    public void alBuscar(ActionListener listener) {
        botonBuscar.addActionListener(listener);
        campoBusqueda.addActionListener(listener);
    }

    public void alVerTodos(ActionListener listener) {
        botonVerTodos.addActionListener(listener);
    }

    private static JButton crearBoton(String texto, Color fondo, Color colorTexto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setPreferredSize(new Dimension(0, 36));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setPreferredSize(new Dimension(280, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(6, 8, 6, 8)));
    }

    private static String formatearPrecio(BigDecimal precio) {
        if (precio == null) {
            return "";
        }

        DecimalFormat formato = new DecimalFormat(
                "#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));
        return "$ " + formato.format(precio);
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
