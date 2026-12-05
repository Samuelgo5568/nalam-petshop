package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.ResumenServicio;
import com.nalam.petshop.modelo.TotalesConsulta;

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
import java.awt.GridLayout;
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
 * Modulo de consultas: historial por cliente/mascota, resumen y reporte PDF.
 */
public class ConsultaView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color BORDE = new Color(229, 231, 235);

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JComboBox<Object> comboCliente = new JComboBox<>();
    private final JComboBox<Object> comboMascota = new JComboBox<>();

    private final JButton botonConsultar = crearBoton("Consultar", AZUL, Color.WHITE);
    private final JButton botonVerTodo = crearBoton(
            "Ver todo", new Color(229, 231, 235), TEXTO);
    private final JButton botonPdf = crearBoton(
            "Exportar PDF", new Color(17, 24, 39), Color.WHITE);

    private final JLabel etiquetaAtenciones = valorTarjeta();
    private final JLabel etiquetaComprobantes = valorTarjeta();
    private final JLabel etiquetaFacturado = valorTarjeta();

    private final DefaultTableModel modeloHistorial = new DefaultTableModel(
            new Object[]{"Fecha", "Cliente", "Mascota", "Servicio",
                    "Precio", "Comprobante", "Total pagado", "Atendido por"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modeloResumen = new DefaultTableModel(
            new Object[]{"Tipo de servicio", "Atenciones", "Total facturado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaHistorial = new JTable(modeloHistorial);
    private final JTable tablaResumen = new JTable(modeloResumen);
    private final JLabel etiquetaConteo = new JLabel("0 atenciones");
    private final JLabel etiquetaMensaje = new JLabel(" ");

    private final List<RegistroHistorial> historial = new ArrayList<>();
    private final List<ResumenServicio> resumen = new ArrayList<>();
    private TotalesConsulta totales = new TotalesConsulta();

    public ConsultaView() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTablas();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titulo = new JLabel("Consultas e historial");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Consulta atenciones por cliente o mascota y revisa la facturación por servicio.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);
        return panel;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFiltros(), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(crearTarjetas(), BorderLayout.NORTH);
        contenido.add(crearTablas(), BorderLayout.CENTER);
        cuerpo.add(contenido, BorderLayout.CENTER);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaMensaje.setForeground(TEXTO_SUAVE);
        etiquetaMensaje.setHorizontalAlignment(SwingConstants.RIGHT);
        cuerpo.add(etiquetaMensaje, BorderLayout.SOUTH);

        return cuerpo;
    }

    private JPanel crearFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);

        JLabel labelCliente = new JLabel("Cliente:");
        labelCliente.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelCliente.setForeground(TEXTO);

        estilizarCombo(comboCliente);
        comboCliente.setPreferredSize(new Dimension(220, 34));

        JLabel labelMascota = new JLabel("Mascota:");
        labelMascota.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelMascota.setForeground(TEXTO);

        estilizarCombo(comboMascota);
        comboMascota.setPreferredSize(new Dimension(230, 34));
        comboMascota.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                if (value instanceof Mascota mascota) {
                    setText(mascota.getNombreMascota()
                            + (mascota.getNombreCliente() == null
                            ? ""
                            : " - " + mascota.getNombreCliente()));
                } else {
                    setText("Todas las mascotas");
                }
                return this;
            }
        });

        panel.add(labelCliente);
        panel.add(comboCliente);
        panel.add(labelMascota);
        panel.add(comboMascota);
        panel.add(Box.createRigidArea(new Dimension(8, 0)));
        panel.add(botonConsultar);
        panel.add(botonVerTodo);
        panel.add(botonPdf);

        return panel;
    }

    private JPanel crearTarjetas() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 16, 0));
        panel.setOpaque(false);

        panel.add(crearTarjetaResumen("Atenciones", etiquetaAtenciones, AZUL));
        panel.add(crearTarjetaResumen("Comprobantes", etiquetaComprobantes, VERDE));
        panel.add(crearTarjetaResumen("Total facturado", etiquetaFacturado,
                new Color(180, 83, 9)));

        return panel;
    }

    private JPanel crearTarjetaResumen(String titulo, JLabel valor, Color color) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 6));
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(14, 18, 14, 18)));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelTitulo.setForeground(TEXTO_SUAVE);

        valor.setForeground(color);
        tarjeta.add(labelTitulo, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    private JComponent crearTablas() {
        JPanel panelHistorial = new JPanel(new BorderLayout(0, 8));
        panelHistorial.setOpaque(false);

        JPanel encabezadoHistorial = new JPanel(new BorderLayout());
        encabezadoHistorial.setOpaque(false);

        JLabel tituloHistorial = new JLabel("Historial de atenciones");
        tituloHistorial.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tituloHistorial.setForeground(TEXTO);

        etiquetaConteo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaConteo.setForeground(TEXTO_SUAVE);
        etiquetaConteo.setHorizontalAlignment(SwingConstants.RIGHT);

        encabezadoHistorial.add(tituloHistorial, BorderLayout.WEST);
        encabezadoHistorial.add(etiquetaConteo, BorderLayout.EAST);
        panelHistorial.add(encabezadoHistorial, BorderLayout.NORTH);

        JScrollPane scrollHistorial = new JScrollPane(tablaHistorial);
        scrollHistorial.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollHistorial.getViewport().setBackground(Color.WHITE);
        panelHistorial.add(scrollHistorial, BorderLayout.CENTER);

        JPanel panelResumen = new JPanel(new BorderLayout(0, 8));
        panelResumen.setOpaque(false);

        JLabel tituloResumen = new JLabel("Resumen por tipo de servicio");
        tituloResumen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tituloResumen.setForeground(TEXTO);
        panelResumen.add(tituloResumen, BorderLayout.NORTH);

        JScrollPane scrollResumen = new JScrollPane(tablaResumen);
        scrollResumen.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollResumen.getViewport().setBackground(Color.WHITE);
        panelResumen.add(scrollResumen, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, panelHistorial, panelResumen);
        split.setResizeWeight(0.72);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    private void configurarTablas() {
        configurarTabla(tablaHistorial);
        configurarTabla(tablaResumen);

        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(120);
        tablaHistorial.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaHistorial.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaHistorial.getColumnModel().getColumn(3).setPreferredWidth(130);
        tablaHistorial.getColumnModel().getColumn(4).setPreferredWidth(90);
        tablaHistorial.getColumnModel().getColumn(5).setPreferredWidth(90);
        tablaHistorial.getColumnModel().getColumn(6).setPreferredWidth(100);
        tablaHistorial.getColumnModel().getColumn(7).setPreferredWidth(130);

        tablaResumen.getColumnModel().getColumn(0).setPreferredWidth(160);
        tablaResumen.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaResumen.getColumnModel().getColumn(2).setPreferredWidth(110);
    }

    private void configurarTabla(JTable tabla) {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabla.getTableHeader().setReorderingAllowed(false);
    }

    public void setClientes(List<Cliente> lista) {
        comboCliente.removeAllItems();
        comboCliente.addItem("Todos los clientes");
        for (Cliente cliente : lista) {
            comboCliente.addItem(cliente);
        }
        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }
    }

    public void setMascotas(List<Mascota> lista) {
        comboMascota.removeAllItems();
        comboMascota.addItem("Todas las mascotas");
        for (Mascota mascota : lista) {
            comboMascota.addItem(mascota);
        }
        if (comboMascota.getItemCount() > 0) {
            comboMascota.setSelectedIndex(0);
        }
    }

    public Integer getFiltroClienteId() {
        Object item = comboCliente.getSelectedItem();
        return item instanceof Cliente cliente ? cliente.getIdCliente() : null;
    }

    public Integer getFiltroMascotaId() {
        Object item = comboMascota.getSelectedItem();
        return item instanceof Mascota mascota ? mascota.getIdMascota() : null;
    }

    public void setFiltroCliente(Integer idCliente) {
        if (idCliente == null) {
            if (comboCliente.getItemCount() > 0) {
                comboCliente.setSelectedIndex(0);
            }
            return;
        }

        for (int i = 0; i < comboCliente.getItemCount(); i++) {
            Object item = comboCliente.getItemAt(i);
            if (item instanceof Cliente cliente && cliente.getIdCliente() == idCliente) {
                comboCliente.setSelectedIndex(i);
                return;
            }
        }
    }

    public void setFiltroMascota(Integer idMascota) {
        if (idMascota == null) {
            if (comboMascota.getItemCount() > 0) {
                comboMascota.setSelectedIndex(0);
            }
            return;
        }

        for (int i = 0; i < comboMascota.getItemCount(); i++) {
            Object item = comboMascota.getItemAt(i);
            if (item instanceof Mascota mascota && mascota.getIdMascota() == idMascota) {
                comboMascota.setSelectedIndex(i);
                return;
            }
        }
    }

    public String getDescripcionFiltros() {
        Object cliente = comboCliente.getSelectedItem();
        Object mascota = comboMascota.getSelectedItem();

        String textoCliente = cliente instanceof Cliente c
                ? c.getNombreCompleto()
                : "Todos los clientes";
        String textoMascota = mascota instanceof Mascota m
                ? m.getNombreMascota()
                : "Todas las mascotas";

        return textoCliente + " / " + textoMascota;
    }

    public void setHistorial(List<RegistroHistorial> lista) {
        historial.clear();
        historial.addAll(lista);

        modeloHistorial.setRowCount(0);
        for (RegistroHistorial registro : lista) {
            modeloHistorial.addRow(new Object[]{
                    formatearFecha(registro.getFechaHora()),
                    registro.getNombreCliente(),
                    registro.getNombreMascota(),
                    registro.getNombreServicio(),
                    formatearPrecio(registro.getPrecioBase()),
                    registro.getIdComprobante() == null
                            ? "Sin comprobante"
                            : "#" + registro.getIdComprobante(),
                    formatearPrecio(registro.getTotalPagado()),
                    registro.getNombreUsuario()
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " atención" : " atenciones"));
    }

    public void setResumen(List<ResumenServicio> lista) {
        resumen.clear();
        resumen.addAll(lista);

        modeloResumen.setRowCount(0);
        for (ResumenServicio item : lista) {
            modeloResumen.addRow(new Object[]{
                    item.getNombreServicio(),
                    item.getCantidadAtenciones(),
                    formatearPrecio(item.getTotalFacturado())
            });
        }
    }

    public void setTotales(TotalesConsulta totales) {
        this.totales = totales == null ? new TotalesConsulta() : totales;
        etiquetaAtenciones.setText(String.valueOf(this.totales.getAtenciones()));
        etiquetaComprobantes.setText(String.valueOf(this.totales.getComprobantes()));
        etiquetaFacturado.setText(formatearPrecio(this.totales.getFacturado()));
    }

    public List<RegistroHistorial> getHistorial() {
        return historial;
    }

    public List<ResumenServicio> getResumen() {
        return resumen;
    }

    public TotalesConsulta getTotales() {
        return totales;
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error
                ? new Color(185, 28, 28)
                : new Color(21, 128, 61));
    }

    public void alCambiarCliente(ActionListener listener) {
        comboCliente.addActionListener(listener);
    }

    public void alCambiarMascota(ActionListener listener) {
        comboMascota.addActionListener(listener);
    }

    public void alConsultar(ActionListener listener) {
        botonConsultar.addActionListener(listener);
    }

    public void alVerTodo(ActionListener listener) {
        botonVerTodo.addActionListener(listener);
    }

    public void alExportarPdf(ActionListener listener) {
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
        boton.setPreferredSize(new Dimension(0, 34));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
    }

    private static JLabel valorTarjeta() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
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
}
