package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Comprobante;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.RegistroHistorial;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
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
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Portal de consulta para el rol Cliente.
 */
public class PortalClienteView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color BORDE = new Color(229, 231, 235);

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JLabel etiquetaIdentificacion = valorDato();
    private final JLabel etiquetaNombre = valorDato();
    private final JLabel etiquetaApellidos = valorDato();
    private final JLabel etiquetaTelefono = valorDato();
    private final JLabel etiquetaDireccion = valorDato();
    private final JLabel etiquetaCorreo = valorDato();

    private final DefaultTableModel modeloMascotas = new DefaultTableModel(
            new Object[]{"Nombre", "Especie", "Raza", "Edad"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloHistorial = new DefaultTableModel(
            new Object[]{"Fecha", "Mascota", "Servicio", "Precio",
                    "Comprobante", "Total pagado", "Atendido por"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloComprobantes = new DefaultTableModel(
            new Object[]{"ID", "Emisión", "Mascota", "Servicio", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaMascotas = new JTable(modeloMascotas);
    private final JTable tablaHistorial = new JTable(modeloHistorial);
    private final JTable tablaComprobantes = new JTable(modeloComprobantes);
    private final JButton botonPdf = crearBoton("Guardar PDF", new Color(17, 24, 39), Color.WHITE);
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JTabbedPane pestanas = new JTabbedPane();

    private final List<Comprobante> comprobantes = new ArrayList<>();
    private Comprobante comprobanteSeleccionado;

    public PortalClienteView() {
        setLayout(new BorderLayout(0, 12));
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearPestanas(), BorderLayout.CENTER);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaMensaje.setForeground(TEXTO_SUAVE);
        etiquetaMensaje.setHorizontalAlignment(SwingConstants.RIGHT);
        add(etiquetaMensaje, BorderLayout.SOUTH);

        configurarTabla(tablaMascotas);
        configurarTabla(tablaHistorial);
        configurarTabla(tablaComprobantes);
        configurarSeleccionComprobante();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titulo = new JLabel("Mi portal");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Consulta tu información, tus mascotas, tu historial y tus comprobantes.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);
        return panel;
    }

    private JTabbedPane crearPestanas() {
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pestanas.addTab("Mis datos", crearPanelDatos());
        pestanas.addTab("Mis mascotas", crearPanelMascotas());
        pestanas.addTab("Mi historial", crearPanelHistorial());
        pestanas.addTab("Mis comprobantes", crearPanelComprobantes());
        return pestanas;
    }

    private JPanel crearPanelDatos() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(FONDO);
        contenedor.setBorder(new EmptyBorder(18, 0, 0, 0));

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(24, 26, 24, 26)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 18, 0);

        JLabel titulo = new JLabel("Datos personales");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        agregarDato(tarjeta, gbc, "Identificación", etiquetaIdentificacion);
        agregarDato(tarjeta, gbc, "Nombres", etiquetaNombre);
        agregarDato(tarjeta, gbc, "Apellidos", etiquetaApellidos);
        agregarDato(tarjeta, gbc, "Teléfono", etiquetaTelefono);
        agregarDato(tarjeta, gbc, "Dirección", etiquetaDireccion);
        agregarDato(tarjeta, gbc, "Correo electrónico", etiquetaCorreo);

        contenedor.add(tarjeta, BorderLayout.NORTH);
        return contenedor;
    }

    private void agregarDato(JPanel panel, GridBagConstraints gbc,
                             String etiqueta, JLabel valor) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 10, 16);

        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXTO);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(valor, gbc);
    }

    private JPanel crearPanelMascotas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(18, 0, 0, 0));

        JScrollPane scroll = new JScrollPane(tablaMascotas);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(18, 0, 0, 0));

        JScrollPane scroll = new JScrollPane(tablaHistorial);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelComprobantes() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(18, 0, 0, 0));

        JScrollPane scroll = new JScrollPane(tablaComprobantes);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.add(botonPdf, BorderLayout.EAST);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void configurarTabla(JTable tabla) {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setReorderingAllowed(false);
    }

    private void configurarSeleccionComprobante() {
        tablaComprobantes.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = tablaComprobantes.getSelectedRow();
            if (filaVista < 0) {
                comprobanteSeleccionado = null;
                return;
            }

            int filaModelo = tablaComprobantes.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < comprobantes.size()) {
                comprobanteSeleccionado = comprobantes.get(filaModelo);
            }
        });
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            etiquetaIdentificacion.setText("No disponible");
            etiquetaNombre.setText("No disponible");
            etiquetaApellidos.setText("No disponible");
            etiquetaTelefono.setText("No disponible");
            etiquetaDireccion.setText("No disponible");
            etiquetaCorreo.setText("No disponible");
            return;
        }

        etiquetaIdentificacion.setText(valor(cliente.getIdentificacion()));
        etiquetaNombre.setText(valor(cliente.getNombre()));
        etiquetaApellidos.setText(valor(cliente.getApellidos()));
        etiquetaTelefono.setText(valor(cliente.getTelefono()));
        etiquetaDireccion.setText(valor(cliente.getDireccion()));
        etiquetaCorreo.setText(valor(cliente.getCorreo()));
    }

    public void setMascotas(List<Mascota> lista) {
        modeloMascotas.setRowCount(0);
        for (Mascota mascota : lista) {
            modeloMascotas.addRow(new Object[]{
                    mascota.getNombreMascota(),
                    mascota.getEspecie(),
                    valor(mascota.getRaza()),
                    mascota.getEdad() == null ? "" : mascota.getEdad()
            });
        }
    }

    public void setHistorial(List<RegistroHistorial> lista) {
        modeloHistorial.setRowCount(0);
        for (RegistroHistorial registro : lista) {
            modeloHistorial.addRow(new Object[]{
                    formatearFecha(registro.getFechaHora()),
                    registro.getNombreMascota(),
                    registro.getNombreServicio(),
                    formatearPrecio(registro.getPrecioBase()),
                    registro.getIdComprobante() == null
                            ? "Sin comprobante"
                            : "#" + registro.getIdComprobante(),
                    formatearPrecio(registro.getTotalPagado()),
                    valor(registro.getNombreUsuario())
            });
        }
    }

    public void setComprobantes(List<Comprobante> lista) {
        comprobantes.clear();
        comprobantes.addAll(lista);

        modeloComprobantes.setRowCount(0);
        for (Comprobante comprobante : lista) {
            modeloComprobantes.addRow(new Object[]{
                    comprobante.getIdComprobante(),
                    formatearFecha(comprobante.getFechaEmision()),
                    comprobante.getNombreMascota(),
                    comprobante.getNombreServicio(),
                    formatearPrecio(comprobante.getTotalPagado())
            });
        }

        tablaComprobantes.clearSelection();
        comprobanteSeleccionado = null;
    }

    public void setTab(int indice) {
        if (indice >= 0 && indice < pestanas.getTabCount()) {
            pestanas.setSelectedIndex(indice);
        }
    }

    public Comprobante getComprobanteSeleccionado() {
        return comprobanteSeleccionado;
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error
                ? new Color(185, 28, 28)
                : VERDE);
    }

    public void alGuardarPdf(ActionListener listener) {
        botonPdf.addActionListener(listener);
    }

    private static JButton crearBoton(String texto, Color fondo, Color colorTexto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setPreferredSize(new Dimension(130, 34));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static JLabel valorDato() {
        JLabel label = new JLabel(" ");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXTO);
        return label;
    }

    private static String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    private static String formatearPrecio(BigDecimal valor) {
        if (valor == null) {
            return "-";
        }

        DecimalFormat formato = new DecimalFormat(
                "#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));
        return "$ " + formato.format(valor);
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
