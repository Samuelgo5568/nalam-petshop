package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.ServicioRealizado;
import com.nalam.petshop.modelo.TipoServicio;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
 * Modulo de registro de servicios realizados y consulta del historial.
 */
public class ServicioRealizadoView extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_DIA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Mascota> comboMascota = new JComboBox<>();
    private final JComboBox<TipoServicio> comboTipo = new JComboBox<>();

    private final JTextField campoFecha = new JTextField();
    private final JTextField campoPrecio = new JTextField();
    private final JTextArea campoObservaciones = new JTextArea(4, 20);

    private final JButton botonGuardar = UiTheme.botonPrimario("Registrar");
    private final JButton botonGenerarComprobante = UiTheme.botonContorno("Generar comprobante");
    private final JButton botonEliminar = UiTheme.botonPeligro("Eliminar");
    private final JButton botonNuevo = UiTheme.botonSecundario("Nuevo");

    private final DefaultTableModel modeloHistorial = new DefaultTableModel(
            new Object[]{"Fecha", "Servicio", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaHistorial = new JTable(modeloHistorial);
    private final JLabel etiquetaTituloHistorial = new JLabel("Historial de la mascota");
    private final JTextArea areaObservaciones = new JTextArea();
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JLabel etiquetaSoloLectura = new JLabel(
            "Modo consulta: tu rol puede revisar el historial, pero no registrar servicios.");
    private final List<ServicioRealizado> historial = new ArrayList<>();

    private ServicioRealizado servicioSeleccionado;
    private boolean puedeEditar;
    private boolean puedeEliminar;

    public ServicioRealizadoView() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.FONDO);
        setBorder(new EmptyBorder(22, 28, 20, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        setModoNuevo();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titulo = UiTheme.titulo("Registrar servicio realizado");
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                titulo.getPreferredSize().height));

        JLabel subtitulo = UiTheme.subtitulo(
                "Registra la atención de una mascota y consulta su historial.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                subtitulo.getPreferredSize().height));

        etiquetaSoloLectura.setFont(new Font("Segoe UI", Font.BOLD, 11));
        etiquetaSoloLectura.setForeground(UiTheme.AMARILLO);
        etiquetaSoloLectura.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaSoloLectura.setVisible(false);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaMensaje.setForeground(UiTheme.VERDE);
        etiquetaMensaje.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(subtitulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(etiquetaSoloLectura);
        panel.add(etiquetaMensaje);
        return panel;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearPanelHistorial(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(380, 0));

        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, UiTheme.BORDE);
        tarjeta.setLayout(new GridBagLayout());
        tarjeta.setBorder(new EmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 12, 0);

        JLabel titulo = new JLabel("Datos de la atención");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(UiTheme.TEAL);
        tarjeta.add(titulo, gbc);

        UiTheme.estiloCombo(comboCliente);
        UiTheme.estiloCombo(comboMascota);
        UiTheme.estiloCombo(comboTipo);
        UiTheme.estiloCampo(campoFecha);
        campoFecha.setEditable(false);
        campoFecha.setBackground(new Color(249, 250, 251));
        UiTheme.estiloCampo(campoPrecio);
        campoPrecio.setEditable(false);
        campoPrecio.setBackground(new Color(249, 250, 251));

        campoObservaciones.setFont(UiTheme.FUENTE);
        campoObservaciones.setForeground(UiTheme.TEXTO);
        campoObservaciones.setLineWrap(true);
        campoObservaciones.setWrapStyleWord(true);
        campoObservaciones.setBorder(new EmptyBorder(6, 8, 6, 8));

        campoObservaciones.setRows(3);
        JScrollPane scrollObservaciones = new JScrollPane(campoObservaciones);
        scrollObservaciones.setPreferredSize(new Dimension(300, 70));
        scrollObservaciones.setMinimumSize(new Dimension(300, 70));
        scrollObservaciones.setBorder(javax.swing.BorderFactory.createLineBorder(
                UiTheme.ENTRADA_BORDE));

        int fila = 1;
        fila = agregarCampo(tarjeta, gbc, fila, "Cliente", comboCliente);
        fila = agregarCampo(tarjeta, gbc, fila, "Mascota", comboMascota);
        fila = agregarCampo(tarjeta, gbc, fila, "Tipo de servicio", comboTipo);

        JPanel filaFechaValor = new JPanel(new GridLayout(1, 2, 10, 0));
        filaFechaValor.setOpaque(false);

        JPanel panelFecha = new JPanel();
        panelFecha.setLayout(new BoxLayout(panelFecha, BoxLayout.Y_AXIS));
        panelFecha.setOpaque(false);
        JLabel labelFecha = UiTheme.etiquetaCampo("Fecha y hora");
        labelFecha.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelFecha.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelFecha.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelFecha.getPreferredSize().height));
        campoFecha.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoFecha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panelFecha.add(labelFecha);
        panelFecha.add(Box.createRigidArea(new Dimension(0, 4)));
        panelFecha.add(campoFecha);

        JPanel panelValor = new JPanel();
        panelValor.setLayout(new BoxLayout(panelValor, BoxLayout.Y_AXIS));
        panelValor.setOpaque(false);
        JLabel labelValor = UiTheme.etiquetaCampo("Valor (COP)");
        labelValor.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelValor.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelValor.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                labelValor.getPreferredSize().height));
        campoPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoPrecio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panelValor.add(labelValor);
        panelValor.add(Box.createRigidArea(new Dimension(0, 4)));
        panelValor.add(campoPrecio);

        filaFechaValor.add(panelFecha);
        filaFechaValor.add(panelValor);

        gbc.gridy = fila;
        gbc.insets = new Insets(0, 0, 12, 0);
        tarjeta.add(filaFechaValor, gbc);
        fila++;

        fila = agregarCampo(tarjeta, gbc, fila, "Observaciones", scrollObservaciones);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(botonGuardar);
        acciones.add(botonGenerarComprobante);

        JPanel accionesSecundarias = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        accionesSecundarias.setOpaque(false);
        accionesSecundarias.add(botonEliminar);
        accionesSecundarias.add(botonNuevo);

        gbc.gridy = fila;
        gbc.insets = new Insets(2, 0, 4, 0);
        tarjeta.add(acciones, gbc);
        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(accionesSecundarias, gbc);

        contenedor.add(tarjeta, BorderLayout.NORTH);
        return contenedor;
    }

    private int agregarCampo(JPanel panel, GridBagConstraints gbc, int fila,
                             String etiqueta, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 3, 0);

        JLabel label = UiTheme.etiquetaCampo(etiqueta);
        panel.add(label, gbc);

        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(campo, gbc);

        return fila + 2;
    }

    private JPanel crearPanelHistorial() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 10));
        contenedor.setOpaque(false);

        etiquetaTituloHistorial.setFont(new Font("Segoe UI", Font.BOLD, 18));
        etiquetaTituloHistorial.setForeground(UiTheme.TEAL);
        contenedor.add(etiquetaTituloHistorial, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(UiTheme.scrollTabla(tablaHistorial), BorderLayout.CENTER);

        JPanel observaciones = new JPanel(new BorderLayout(0, 6));
        observaciones.setOpaque(false);

        JLabel tituloObservaciones = new JLabel("Últimas observaciones");
        tituloObservaciones.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tituloObservaciones.setForeground(UiTheme.TEXTO);

        areaObservaciones.setEditable(false);
        areaObservaciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        areaObservaciones.setForeground(UiTheme.TEXTO_SUAVE);
        areaObservaciones.setBackground(new Color(249, 250, 251));
        areaObservaciones.setBorder(new EmptyBorder(8, 10, 8, 10));
        areaObservaciones.setLineWrap(true);
        areaObservaciones.setWrapStyleWord(true);
        areaObservaciones.setRows(4);

        JScrollPane scrollObservaciones = new JScrollPane(areaObservaciones);
        scrollObservaciones.setBorder(javax.swing.BorderFactory.createLineBorder(
                UiTheme.BORDE));

        observaciones.add(tituloObservaciones, BorderLayout.NORTH);
        observaciones.add(scrollObservaciones, BorderLayout.CENTER);
        centro.add(observaciones, BorderLayout.SOUTH);

        contenedor.add(centro, BorderLayout.CENTER);
        return contenedor;
    }

    private void configurarTabla() {
        UiTheme.estiloTabla(tablaHistorial);
        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorial.setAutoCreateRowSorter(true);

        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(120);
        tablaHistorial.getColumnModel().getColumn(1).setPreferredWidth(220);
        tablaHistorial.getColumnModel().getColumn(2).setPreferredWidth(120);

        tablaHistorial.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = tablaHistorial.getSelectedRow();
            if (filaVista < 0) {
                return;
            }

            int filaModelo = tablaHistorial.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < historial.size()) {
                servicioSeleccionado = historial.get(filaModelo);
                cargarServicioEnFormulario(servicioSeleccionado);
                aplicarEstadoControles();
            }
        });
    }

    private void cargarServicioEnFormulario(ServicioRealizado servicio) {
        seleccionarTipoServicio(servicio.getIdTipoServicio());
        campoObservaciones.setText(valor(servicio.getObservaciones()));
        campoObservaciones.setCaretPosition(0);
        setFecha(servicio.getFechaHora());
    }

    public void setPermisos(boolean puedeEditar, boolean puedeEliminar) {
        this.puedeEditar = puedeEditar;
        this.puedeEliminar = puedeEliminar;
        etiquetaSoloLectura.setVisible(!puedeEditar);
        aplicarEstadoControles();
    }

    private void aplicarEstadoControles() {
        boolean editando = servicioSeleccionado != null;
        boolean registrando = puedeEditar && !editando;

        comboCliente.setEnabled(!editando || !puedeEditar);
        comboMascota.setEnabled(!editando || !puedeEditar);
        comboTipo.setEnabled(registrando);
        campoObservaciones.setEnabled(puedeEditar);

        botonGuardar.setEnabled(puedeEditar);
        botonEliminar.setEnabled(puedeEliminar && editando);
        botonNuevo.setEnabled(puedeEditar);
        botonGenerarComprobante.setEnabled(true);
        botonGuardar.setText(editando ? "Actualizar observaciones" : "Registrar");
    }

    public void setClientes(List<Cliente> lista) {
        comboCliente.removeAllItems();
        for (Cliente cliente : lista) {
            comboCliente.addItem(cliente);
        }
        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }
    }

    public void setMascotas(List<Mascota> lista) {
        comboMascota.removeAllItems();
        for (Mascota mascota : lista) {
            comboMascota.addItem(mascota);
        }
        if (comboMascota.getItemCount() > 0) {
            comboMascota.setSelectedIndex(0);
        }
    }

    public void setTiposServicio(List<TipoServicio> lista) {
        comboTipo.removeAllItems();
        for (TipoServicio tipo : lista) {
            comboTipo.addItem(tipo);
        }
        if (comboTipo.getItemCount() > 0) {
            comboTipo.setSelectedIndex(0);
        }
    }

    public void setHistorial(List<ServicioRealizado> lista) {
        historial.clear();
        historial.addAll(lista);

        modeloHistorial.setRowCount(0);
        for (ServicioRealizado servicio : lista) {
            modeloHistorial.addRow(new Object[]{
                    servicio.getFechaHora() == null
                            ? ""
                            : FORMATO_DIA.format(servicio.getFechaHora()),
                    servicio.getNombreServicio(),
                    formatearPrecio(servicio.getPrecioBase())
            });
        }

        Mascota mascota = getMascotaSeleccionada();
        etiquetaTituloHistorial.setText("Historial de "
                + (mascota == null ? "la mascota" : mascota.getNombreMascota()));

        StringBuilder texto = new StringBuilder();
        int mostradas = 0;
        for (ServicioRealizado servicio : lista) {
            if (servicio.getObservaciones() == null
                    || servicio.getObservaciones().isBlank()) {
                continue;
            }
            if (mostradas > 0) {
                texto.append('\n');
            }
            texto.append(servicio.getFechaHora() == null
                            ? ""
                            : FORMATO_DIA.format(servicio.getFechaHora()))
                    .append(": ")
                    .append(servicio.getObservaciones());
            mostradas++;
            if (mostradas == 2) {
                break;
            }
        }
        areaObservaciones.setText(mostradas == 0
                ? "Sin observaciones registradas."
                : texto.toString());
        areaObservaciones.setCaretPosition(0);

        servicioSeleccionado = null;
        tablaHistorial.clearSelection();
        aplicarEstadoControles();
    }

    public void setModoNuevo() {
        servicioSeleccionado = null;
        tablaHistorial.clearSelection();
        campoObservaciones.setText("");
        campoFecha.setText("Fecha actual");
        botonGuardar.setText("Registrar");
        aplicarEstadoControles();
    }

    public Cliente getClienteSeleccionado() {
        Object item = comboCliente.getSelectedItem();
        return item instanceof Cliente cliente ? cliente : null;
    }

    public Mascota getMascotaSeleccionada() {
        Object item = comboMascota.getSelectedItem();
        return item instanceof Mascota mascota ? mascota : null;
    }

    public TipoServicio getTipoServicioSeleccionado() {
        Object item = comboTipo.getSelectedItem();
        return item instanceof TipoServicio tipo ? tipo : null;
    }

    public ServicioRealizado getServicioSeleccionado() {
        return servicioSeleccionado;
    }

    public String getObservaciones() {
        return campoObservaciones.getText().trim();
    }

    public void setPrecio(BigDecimal precio) {
        campoPrecio.setText(formatearPrecio(precio));
    }

    public void setFecha(LocalDateTime fecha) {
        campoFecha.setText(fecha == null ? " " : FORMATO_FECHA.format(fecha));
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error ? UiTheme.ROJO : UiTheme.VERDE);
    }

    public void alCambiarCliente(ActionListener listener) {
        comboCliente.addActionListener(listener);
    }

    public void alCambiarMascota(ActionListener listener) {
        comboMascota.addActionListener(listener);
    }

    public void alCambiarTipoServicio(ActionListener listener) {
        comboTipo.addActionListener(listener);
    }

    public void alGuardar(ActionListener listener) {
        botonGuardar.addActionListener(listener);
    }

    public void alEliminar(ActionListener listener) {
        botonEliminar.addActionListener(listener);
    }

    public void alNuevo(ActionListener listener) {
        botonNuevo.addActionListener(listener);
    }

    public void alGenerarComprobante(ActionListener listener) {
        botonGenerarComprobante.addActionListener(listener);
    }

    private void seleccionarTipoServicio(int idTipoServicio) {
        for (int i = 0; i < comboTipo.getItemCount(); i++) {
            TipoServicio tipo = comboTipo.getItemAt(i);
            if (tipo != null && tipo.getIdTipoServicio() == idTipoServicio) {
                comboTipo.setSelectedIndex(i);
                return;
            }
        }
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
