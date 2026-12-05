package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Mascota;
import com.nalam.petshop.modelo.ServicioRealizado;
import com.nalam.petshop.modelo.TipoServicio;

import javax.swing.BorderFactory;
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

    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Mascota> comboMascota = new JComboBox<>();
    private final JComboBox<TipoServicio> comboTipo = new JComboBox<>();

    private final JTextField campoPrecio = new JTextField();
    private final JLabel etiquetaFecha = new JLabel(" ");
    private final JTextArea campoObservaciones = new JTextArea(4, 20);

    private final JButton botonGuardar = crearBoton("Registrar servicio", AZUL, Color.WHITE);
    private final JButton botonEliminar = crearBoton("Eliminar", ROJO, Color.WHITE);
    private final JButton botonNuevo = crearBoton("Nuevo", new Color(229, 231, 235), TEXTO);

    private final DefaultTableModel modeloHistorial = new DefaultTableModel(
            new Object[]{"ID", "Fecha", "Servicio", "Precio", "Atendido por", "Observaciones"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tablaHistorial = new JTable(modeloHistorial);
    private final JLabel etiquetaConteo = new JLabel("0 atenciones");
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JLabel etiquetaSoloLectura = new JLabel(
            "Modo consulta: tu rol puede revisar el historial, pero no registrar servicios.");
    private final List<ServicioRealizado> historial = new ArrayList<>();

    private ServicioRealizado servicioSeleccionado;
    private boolean puedeEditar;
    private boolean puedeEliminar;

    public ServicioRealizadoView() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        setModoNuevo();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titulo = new JLabel("Servicios realizados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Registra las atenciones y consulta el historial de cada mascota.");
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
        cuerpo.add(crearPanelHistorial(), BorderLayout.CENTER);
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

        JLabel titulo = new JLabel("Datos de la atención");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy = 1;
        JLabel ayuda = new JLabel("Selecciona cliente, mascota y servicio.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 16, 0);
        tarjeta.add(ayuda, gbc);

        estilizarCombo(comboCliente);
        estilizarCombo(comboMascota);
        estilizarCombo(comboTipo);
        estilizarCampo(campoPrecio);
        campoPrecio.setEditable(false);
        campoPrecio.setBackground(new Color(249, 250, 251));

        campoObservaciones.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campoObservaciones.setForeground(TEXTO);
        campoObservaciones.setLineWrap(true);
        campoObservaciones.setWrapStyleWord(true);
        campoObservaciones.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scrollObservaciones = new JScrollPane(campoObservaciones);
        scrollObservaciones.setPreferredSize(new Dimension(300, 85));
        scrollObservaciones.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));

        etiquetaFecha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaFecha.setForeground(TEXTO_SUAVE);

        int fila = 2;
        fila = agregarCampo(tarjeta, gbc, fila, "Cliente *", comboCliente);
        fila = agregarCampo(tarjeta, gbc, fila, "Mascota *", comboMascota);
        fila = agregarCampo(tarjeta, gbc, fila, "Tipo de servicio *", comboTipo);
        fila = agregarCampo(tarjeta, gbc, fila, "Precio base", campoPrecio);
        fila = agregarCampo(tarjeta, gbc, fila, "Fecha", etiquetaFecha);
        fila = agregarCampo(tarjeta, gbc, fila, "Observaciones", scrollObservaciones);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonEliminar);
        botones.add(botonNuevo);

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
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(campo, gbc);

        return fila + 2;
    }

    private JPanel crearPanelHistorial() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);
        encabezado.setBorder(new EmptyBorder(4, 0, 0, 0));

        JLabel titulo = new JLabel("Historial de la mascota");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ayuda = new JLabel("Selecciona una fila para actualizar sus observaciones.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        ayuda.setAlignmentX(Component.LEFT_ALIGNMENT);

        encabezado.add(titulo);
        encabezado.add(Box.createRigidArea(new Dimension(0, 4)));
        encabezado.add(ayuda);
        contenedor.add(encabezado, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tablaHistorial);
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
        tablaHistorial.setRowHeight(28);
        tablaHistorial.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorial.setAutoCreateRowSorter(true);
        tablaHistorial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaHistorial.getTableHeader().setReorderingAllowed(false);

        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaHistorial.getColumnModel().getColumn(1).setPreferredWidth(125);
        tablaHistorial.getColumnModel().getColumn(2).setPreferredWidth(130);
        tablaHistorial.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaHistorial.getColumnModel().getColumn(4).setPreferredWidth(120);
        tablaHistorial.getColumnModel().getColumn(5).setPreferredWidth(220);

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
        etiquetaFecha.setText(servicio.getFechaHora() == null
                ? " "
                : FORMATO_FECHA.format(servicio.getFechaHora()));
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
        botonGuardar.setText(editando ? "Actualizar observaciones" : "Registrar servicio");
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
                    servicio.getIdServicioRealizado(),
                    servicio.getFechaHora() == null
                            ? ""
                            : FORMATO_FECHA.format(servicio.getFechaHora()),
                    servicio.getNombreServicio(),
                    formatearPrecio(servicio.getPrecioBase()),
                    valor(servicio.getNombreUsuario()),
                    valor(servicio.getObservaciones())
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " atención" : " atenciones"));

        servicioSeleccionado = null;
        tablaHistorial.clearSelection();
        aplicarEstadoControles();
    }

    public void setModoNuevo() {
        servicioSeleccionado = null;
        tablaHistorial.clearSelection();
        campoObservaciones.setText("");
        etiquetaFecha.setText("Se registrará con la fecha y hora actual.");
        botonGuardar.setText("Registrar servicio");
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
        etiquetaFecha.setText(fecha == null ? " " : FORMATO_FECHA.format(fecha));
    }

    public void mostrarMensaje(String mensaje, boolean error) {
        etiquetaMensaje.setText(mensaje);
        etiquetaMensaje.setForeground(error ? ROJO : VERDE);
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

    private void seleccionarTipoServicio(int idTipoServicio) {
        for (int i = 0; i < comboTipo.getItemCount(); i++) {
            TipoServicio tipo = comboTipo.getItemAt(i);
            if (tipo != null && tipo.getIdTipoServicio() == idTipoServicio) {
                comboTipo.setSelectedIndex(i);
                return;
            }
        }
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
        campo.setPreferredSize(new Dimension(300, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(6, 8, 6, 8)));
    }

    private static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(300, 34));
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
