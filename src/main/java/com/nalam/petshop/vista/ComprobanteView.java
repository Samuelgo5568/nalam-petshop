package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Comprobante;
import com.nalam.petshop.modelo.ServicioRealizado;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modulo de generacion y consulta de comprobantes.
 */
public class ComprobanteView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(185, 28, 28);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color NARANJA = new Color(180, 83, 9);
    private static final Color BORDE = new Color(229, 231, 235);

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JComboBox<ServicioRealizado> comboPendiente = new JComboBox<>();

    private final JLabel etiquetaCliente = valorEtiqueta();
    private final JLabel etiquetaIdentificacion = valorEtiqueta();
    private final JLabel etiquetaMascota = valorEtiqueta();
    private final JLabel etiquetaServicio = valorEtiqueta();
    private final JLabel etiquetaFechaServicio = valorEtiqueta();
    private final JLabel etiquetaPrecioBase = valorEtiqueta();
    private final JTextArea areaDescripcion = new JTextArea(2, 20);
    private final JTextField campoTotal = new JTextField();

    private final JButton botonGenerar = crearBoton("Generar comprobante", AZUL, Color.WHITE);
    private final JButton botonActualizarTotal = crearBoton(
            "Actualizar total", VERDE, Color.WHITE);
    private final JButton botonEliminar = crearBoton("Eliminar", ROJO, Color.WHITE);
    private final JButton botonPdf = crearBoton(
            "Guardar PDF", new Color(17, 24, 39), Color.WHITE);
    private final JButton botonLimpiar = crearBoton(
            "Limpiar", new Color(229, 231, 235), TEXTO);

    private final JTextField campoBusqueda = new JTextField();
    private final JButton botonBuscar = crearBoton("Buscar", AZUL, Color.WHITE);
    private final JButton botonVerTodos = crearBoton(
            "Ver todos", new Color(229, 231, 235), TEXTO);

    private final DefaultTableModel modeloComprobantes = new DefaultTableModel(
            new Object[]{"ID", "Emisión", "Cliente", "Mascota", "Servicio", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaComprobantes = new JTable(modeloComprobantes);
    private final JTextArea areaVistaPrevia = new JTextArea();
    private final JLabel etiquetaConteo = new JLabel("0 comprobantes");
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JLabel etiquetaModo = new JLabel(
            "Modo consulta: tu rol no permite generar comprobantes.");

    private final List<ServicioRealizado> pendientes = new ArrayList<>();
    private final List<Comprobante> comprobantes = new ArrayList<>();

    private ServicioRealizado pendienteSeleccionado;
    private Comprobante comprobanteSeleccionado;
    private boolean puedeGenerar;
    private boolean puedeGestionar;
    private boolean actualizandoSeleccion;

    public ComprobanteView() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        configurarComboPendiente();
        limpiarFormulario();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titulo = new JLabel("Comprobantes");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Genera el comprobante de una atención, ajústalo y expórtalo a PDF.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        etiquetaModo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiquetaModo.setForeground(NARANJA);
        etiquetaModo.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaModo.setVisible(false);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(etiquetaModo);
        return panel;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(20, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearPanelDerecho(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(390, 0));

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

        JLabel titulo = new JLabel("Generar comprobante");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy = 1;
        JLabel ayuda = new JLabel("Selecciona una atención que aún no tenga comprobante.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(ayuda, gbc);

        estilizarCombo(comboPendiente);
        comboPendiente.setPreferredSize(new Dimension(320, 36));

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel labelAtencion = new JLabel("Atención pendiente");
        labelAtencion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelAtencion.setForeground(TEXTO);
        tarjeta.add(labelAtencion, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(comboPendiente, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        tarjeta.add(crearDetalles(), gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel labelTotal = new JLabel("Total a pagar *");
        labelTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelTotal.setForeground(TEXTO);
        tarjeta.add(labelTotal, gbc);

        gbc.gridy = 6;
        estilizarCampo(campoTotal);
        campoTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(campoTotal, gbc);

        JPanel botones = new JPanel(new GridLayout(0, 2, 8, 8));
        botones.setOpaque(false);
        botones.add(botonGenerar);
        botones.add(botonActualizarTotal);
        botones.add(botonEliminar);
        botones.add(botonPdf);
        botones.add(botonLimpiar);

        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        tarjeta.add(botones, gbc);

        JLabel nota = new JLabel(
                "El total puede modificarse para aplicar un descuento.");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        nota.setForeground(TEXTO_SUAVE);

        contenedor.add(tarjeta, BorderLayout.NORTH);
        contenedor.add(nota, BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearDetalles() {
        JPanel detalles = new JPanel(new GridBagLayout());
        detalles.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 4, 8);

        agregarDetalle(detalles, gbc, "Cliente:", etiquetaCliente);
        agregarDetalle(detalles, gbc, "Identificación:", etiquetaIdentificacion);
        agregarDetalle(detalles, gbc, "Mascota:", etiquetaMascota);
        agregarDetalle(detalles, gbc, "Servicio:", etiquetaServicio);
        agregarDetalle(detalles, gbc, "Fecha servicio:", etiquetaFechaServicio);
        agregarDetalle(detalles, gbc, "Precio base:", etiquetaPrecioBase);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel labelDescripcion = new JLabel("Descripción:");
        labelDescripcion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        labelDescripcion.setForeground(TEXTO);
        detalles.add(labelDescripcion, gbc);

        gbc.gridy++;
        areaDescripcion.setEditable(false);
        areaDescripcion.setLineWrap(true);
        areaDescripcion.setWrapStyleWord(true);
        areaDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        areaDescripcion.setForeground(TEXTO_SUAVE);
        areaDescripcion.setBackground(TARJETA);
        areaDescripcion.setBorder(null);
        areaDescripcion.setRows(3);
        detalles.add(areaDescripcion, gbc);

        return detalles;
    }

    private void agregarDetalle(JPanel panel, GridBagConstraints gbc,
                                String etiqueta, JLabel valor) {
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 4, 8);

        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(TEXTO);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(valor, gbc);
    }

    private JComponent crearPanelDerecho() {
        JPanel panelTabla = new JPanel(new BorderLayout(0, 12));
        panelTabla.setOpaque(false);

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
        panelTabla.add(barraBusqueda, BorderLayout.NORTH);

        JScrollPane scrollTabla = new JScrollPane(tablaComprobantes);
        scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(12, 0));
        pie.setOpaque(false);

        etiquetaConteo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaConteo.setForeground(TEXTO_SUAVE);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaMensaje.setForeground(TEXTO_SUAVE);
        etiquetaMensaje.setHorizontalAlignment(SwingConstants.RIGHT);

        pie.add(etiquetaConteo, BorderLayout.WEST);
        pie.add(etiquetaMensaje, BorderLayout.CENTER);
        panelTabla.add(pie, BorderLayout.SOUTH);

        JPanel panelPreview = new JPanel(new BorderLayout(0, 8));
        panelPreview.setOpaque(false);

        JLabel tituloPreview = new JLabel("Vista previa del comprobante");
        tituloPreview.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tituloPreview.setForeground(TEXTO);
        panelPreview.add(tituloPreview, BorderLayout.NORTH);

        areaVistaPrevia.setEditable(false);
        areaVistaPrevia.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaVistaPrevia.setForeground(TEXTO);
        areaVistaPrevia.setBackground(Color.WHITE);
        areaVistaPrevia.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane scrollPreview = new JScrollPane(areaVistaPrevia);
        scrollPreview.setBorder(BorderFactory.createLineBorder(BORDE));
        panelPreview.add(scrollPreview, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelTabla, panelPreview);
        split.setResizeWeight(0.48);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    private void configurarTabla() {
        tablaComprobantes.setRowHeight(28);
        tablaComprobantes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaComprobantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaComprobantes.setAutoCreateRowSorter(true);
        tablaComprobantes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaComprobantes.getTableHeader().setReorderingAllowed(false);

        tablaComprobantes.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaComprobantes.getColumnModel().getColumn(1).setPreferredWidth(120);
        tablaComprobantes.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaComprobantes.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaComprobantes.getColumnModel().getColumn(4).setPreferredWidth(130);
        tablaComprobantes.getColumnModel().getColumn(5).setPreferredWidth(100);

        tablaComprobantes.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || actualizandoSeleccion) {
                return;
            }

            int filaVista = tablaComprobantes.getSelectedRow();
            if (filaVista < 0) {
                return;
            }

            int filaModelo = tablaComprobantes.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < comprobantes.size()) {
                comprobanteSeleccionado = comprobantes.get(filaModelo);
                pendienteSeleccionado = null;
                actualizandoSeleccion = true;
                comboPendiente.setSelectedIndex(-1);
                actualizandoSeleccion = false;
                limpiarDetallePendiente();
                mostrarComprobante(comprobanteSeleccionado);
                campoTotal.setText(comprobanteSeleccionado.getTotalPagado().toPlainString());
                aplicarEstadoControles();
            }
        });
    }

    private void configurarComboPendiente() {
        comboPendiente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof ServicioRealizado servicio) {
                    setText(servicio.getNombreCliente() + " | "
                            + servicio.getNombreMascota() + " | "
                            + servicio.getNombreServicio() + " | "
                            + formatearFecha(servicio.getFechaHora()));
                } else {
                    setText("Selecciona una atención");
                }
                return this;
            }
        });

        comboPendiente.addActionListener(e -> {
            if (actualizandoSeleccion) {
                return;
            }

            Object item = comboPendiente.getSelectedItem();
            pendienteSeleccionado = item instanceof ServicioRealizado servicio
                    ? servicio
                    : null;

            if (pendienteSeleccionado == null) {
                limpiarDetallePendiente();
                aplicarEstadoControles();
                return;
            }

            comprobanteSeleccionado = null;
            actualizandoSeleccion = true;
            tablaComprobantes.clearSelection();
            actualizandoSeleccion = false;
            areaVistaPrevia.setText("");
            mostrarDetallePendiente(pendienteSeleccionado);
            aplicarEstadoControles();
        });
    }

    private void mostrarDetallePendiente(ServicioRealizado servicio) {
        etiquetaCliente.setText(valor(servicio.getNombreCliente()));
        etiquetaIdentificacion.setText("");
        etiquetaMascota.setText(valor(servicio.getNombreMascota()));
        etiquetaServicio.setText(valor(servicio.getNombreServicio()));
        etiquetaFechaServicio.setText(formatearFecha(servicio.getFechaHora()));
        etiquetaPrecioBase.setText(formatearPrecio(servicio.getPrecioBase()));
        areaDescripcion.setText("");
        campoTotal.setText(servicio.getPrecioBase() == null
                ? ""
                : servicio.getPrecioBase().toPlainString());
    }

    private void limpiarDetallePendiente() {
        etiquetaCliente.setText("");
        etiquetaIdentificacion.setText("");
        etiquetaMascota.setText("");
        etiquetaServicio.setText("");
        etiquetaFechaServicio.setText("");
        etiquetaPrecioBase.setText("");
        areaDescripcion.setText("");
    }

    private void mostrarComprobante(Comprobante comprobante) {
        areaVistaPrevia.setText(construirVistaPrevia(comprobante));
        areaVistaPrevia.setCaretPosition(0);
    }

    private String construirVistaPrevia(Comprobante comprobante) {
        return """
                NALAM PET SHOP
                COMPROBANTE DE SERVICIO
                No. %06d

                Fecha de emisión: %s
                ----------------------------------------
                Cliente: %s
                Identificación: %s
                Mascota: %s
                Servicio: %s
                Descripción: %s
                Fecha del servicio: %s
                Atendido por: %s
                ----------------------------------------
                TOTAL PAGADO: %s
                ----------------------------------------
                Gracias por su visita.
                """.formatted(
                comprobante.getIdComprobante(),
                formatearFecha(comprobante.getFechaEmision()),
                valor(comprobante.getNombreCliente()),
                valor(comprobante.getIdentificacionCliente()),
                valor(comprobante.getNombreMascota()),
                valor(comprobante.getNombreServicio()),
                valor(comprobante.getDescripcionServicio()),
                formatearFecha(comprobante.getFechaServicio()),
                valor(comprobante.getNombreUsuario()),
                formatearPrecio(comprobante.getTotalPagado()));
    }

    public void setPermisos(boolean puedeGenerar, boolean puedeGestionar) {
        this.puedeGenerar = puedeGenerar;
        this.puedeGestionar = puedeGestionar;
        etiquetaModo.setVisible(!puedeGenerar);
        aplicarEstadoControles();
    }

    private void aplicarEstadoControles() {
        boolean hayPendiente = pendienteSeleccionado != null;
        boolean hayComprobante = comprobanteSeleccionado != null;

        comboPendiente.setEnabled(puedeGenerar);
        campoTotal.setEditable(
                (puedeGenerar && hayPendiente) || (puedeGestionar && hayComprobante));

        botonGenerar.setEnabled(puedeGenerar && hayPendiente);
        botonActualizarTotal.setEnabled(puedeGestionar && hayComprobante);
        botonEliminar.setEnabled(puedeGestionar && hayComprobante);
        botonPdf.setEnabled(hayComprobante);
        botonLimpiar.setEnabled(true);
    }

    public void setPendientes(List<ServicioRealizado> lista) {
        pendientes.clear();
        pendientes.addAll(lista);

        actualizandoSeleccion = true;
        comboPendiente.removeAllItems();
        for (ServicioRealizado servicio : lista) {
            comboPendiente.addItem(servicio);
        }
        if (comboPendiente.getItemCount() > 0) {
            comboPendiente.setSelectedIndex(0);
        } else {
            comboPendiente.setSelectedIndex(-1);
        }
        actualizandoSeleccion = false;

        Object item = comboPendiente.getSelectedItem();
        pendienteSeleccionado = item instanceof ServicioRealizado servicio ? servicio : null;

        if (pendienteSeleccionado == null) {
            limpiarDetallePendiente();
            campoTotal.setText("");
        } else {
            mostrarDetallePendiente(pendienteSeleccionado);
        }
        aplicarEstadoControles();
    }

    public void setComprobantes(List<Comprobante> lista) {
        comprobantes.clear();
        comprobantes.addAll(lista);

        modeloComprobantes.setRowCount(0);
        for (Comprobante comprobante : lista) {
            modeloComprobantes.addRow(new Object[]{
                    comprobante.getIdComprobante(),
                    formatearFecha(comprobante.getFechaEmision()),
                    comprobante.getNombreCliente(),
                    comprobante.getNombreMascota(),
                    comprobante.getNombreServicio(),
                    formatearPrecio(comprobante.getTotalPagado())
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " comprobante" : " comprobantes"));

        actualizandoSeleccion = true;
        tablaComprobantes.clearSelection();
        actualizandoSeleccion = false;
        comprobanteSeleccionado = null;
        areaVistaPrevia.setText("");
        aplicarEstadoControles();
    }

    public void seleccionarComprobante(int idComprobante) {
        for (int i = 0; i < comprobantes.size(); i++) {
            if (comprobantes.get(i).getIdComprobante() == idComprobante) {
                int filaVista = tablaComprobantes.convertRowIndexToView(i);
                if (filaVista >= 0) {
                    tablaComprobantes.setRowSelectionInterval(filaVista, filaVista);
                }
                return;
            }
        }
    }

    public void limpiarFormulario() {
        actualizandoSeleccion = true;
        comboPendiente.setSelectedIndex(-1);
        tablaComprobantes.clearSelection();
        actualizandoSeleccion = false;

        pendienteSeleccionado = null;
        comprobanteSeleccionado = null;
        limpiarDetallePendiente();
        campoTotal.setText("");
        areaVistaPrevia.setText("");
        aplicarEstadoControles();
    }

    public ServicioRealizado getPendienteSeleccionado() {
        return pendienteSeleccionado;
    }

    public Comprobante getComprobanteSeleccionado() {
        return comprobanteSeleccionado;
    }

    public String getTotal() {
        return campoTotal.getText().trim();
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

    public void alGenerar(ActionListener listener) {
        botonGenerar.addActionListener(listener);
    }

    public void alActualizarTotal(ActionListener listener) {
        botonActualizarTotal.addActionListener(listener);
    }

    public void alEliminar(ActionListener listener) {
        botonEliminar.addActionListener(listener);
    }

    public void alGuardarPdf(ActionListener listener) {
        botonPdf.addActionListener(listener);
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
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
        campo.setPreferredSize(new Dimension(300, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(6, 8, 6, 8)));
    }

    private static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
    }

    private static JLabel valorEtiqueta() {
        JLabel label = new JLabel(" ");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(TEXTO_SUAVE);
        return label;
    }

    private static String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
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
