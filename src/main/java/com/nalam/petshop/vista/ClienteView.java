package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Modulo de gestion de clientes: formulario, tabla y busqueda.
 */
public class ClienteView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(185, 28, 28);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color BORDE = new Color(229, 231, 235);

    private final JTextField campoIdentificacion = new JTextField();
    private final JTextField campoNombre = new JTextField();
    private final JTextField campoApellidos = new JTextField();
    private final JTextField campoTelefono = new JTextField();
    private final JTextField campoDireccion = new JTextField();
    private final JTextField campoCorreo = new JTextField();

    private final JButton botonGuardar = crearBoton("Guardar", AZUL, Color.WHITE);
    private final JButton botonEliminar = crearBoton("Eliminar", ROJO, Color.WHITE);
    private final JButton botonVerMascotas = crearBoton("Ver mascotas", VERDE, Color.WHITE);
    private final JButton botonLimpiar = crearBoton("Limpiar", new Color(229, 231, 235), TEXTO);

    private final JTextField campoBusqueda = new JTextField();
    private final JButton botonBuscar = crearBoton("Buscar", AZUL, Color.WHITE);
    private final JButton botonVerTodos = crearBoton("Ver todos", new Color(229, 231, 235), TEXTO);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Identificación", "Nombre", "Apellidos",
                    "Teléfono", "Correo", "Dirección"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);
    private final JLabel etiquetaConteo = new JLabel("0 clientes");
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final List<Cliente> clientes = new ArrayList<>();

    private Cliente clienteSeleccionado;

    public ClienteView() {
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

        JLabel titulo = new JLabel("Gestión de clientes");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Registra, busca y actualiza la información de los clientes de Nalam Pet Shop.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitulo);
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

        JLabel titulo = new JLabel("Datos del cliente");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy = 1;
        JLabel ayuda = new JLabel("Completa los campos y pulsa Guardar.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 16, 0);
        tarjeta.add(ayuda, gbc);

        estilizarCampo(campoIdentificacion);
        estilizarCampo(campoNombre);
        estilizarCampo(campoApellidos);
        estilizarCampo(campoTelefono);
        estilizarCampo(campoDireccion);
        estilizarCampo(campoCorreo);

        int fila = 2;
        fila = agregarCampo(tarjeta, gbc, fila, "Identificación *", campoIdentificacion);
        fila = agregarCampo(tarjeta, gbc, fila, "Nombre *", campoNombre);
        fila = agregarCampo(tarjeta, gbc, fila, "Apellidos *", campoApellidos);
        fila = agregarCampo(tarjeta, gbc, fila, "Teléfono *", campoTelefono);
        fila = agregarCampo(tarjeta, gbc, fila, "Dirección", campoDireccion);
        fila = agregarCampo(tarjeta, gbc, fila, "Correo electrónico", campoCorreo);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonEliminar);
        botones.add(botonVerMascotas);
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
                             String etiqueta, JTextField campo) {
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

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.setOpaque(false);

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izquierda.setOpaque(false);

        JLabel labelBuscar = new JLabel("Buscar:");
        labelBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelBuscar.setForeground(TEXTO);

        estilizarCampo(campoBusqueda);
        campoBusqueda.setPreferredSize(new Dimension(250, 34));

        izquierda.add(labelBuscar);
        izquierda.add(campoBusqueda);
        izquierda.add(botonBuscar);
        izquierda.add(botonVerTodos);

        barraBusqueda.add(izquierda, BorderLayout.WEST);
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
        tabla.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(180);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = tabla.getSelectedRow();
            if (filaVista < 0) {
                return;
            }

            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < clientes.size()) {
                clienteSeleccionado = clientes.get(filaModelo);
                cargarFormulario(clienteSeleccionado);
                botonGuardar.setText("Actualizar");
                botonEliminar.setEnabled(true);
                botonVerMascotas.setEnabled(true);
            }
        });
    }

    private void cargarFormulario(Cliente cliente) {
        campoIdentificacion.setText(valor(cliente.getIdentificacion()));
        campoNombre.setText(valor(cliente.getNombre()));
        campoApellidos.setText(valor(cliente.getApellidos()));
        campoTelefono.setText(valor(cliente.getTelefono()));
        campoDireccion.setText(valor(cliente.getDireccion()));
        campoCorreo.setText(valor(cliente.getCorreo()));
    }

    public void setClientes(List<Cliente> lista) {
        clientes.clear();
        clientes.addAll(lista);

        modelo.setRowCount(0);
        for (Cliente cliente : lista) {
            modelo.addRow(new Object[]{
                    cliente.getIdCliente(),
                    cliente.getIdentificacion(),
                    cliente.getNombre(),
                    cliente.getApellidos(),
                    cliente.getTelefono(),
                    valor(cliente.getCorreo()),
                    valor(cliente.getDireccion())
            });
        }

        etiquetaConteo.setText(lista.size() + (lista.size() == 1 ? " cliente" : " clientes"));
        limpiarFormulario();
    }

    public void limpiarFormulario() {
        clienteSeleccionado = null;
        campoIdentificacion.setText("");
        campoNombre.setText("");
        campoApellidos.setText("");
        campoTelefono.setText("");
        campoDireccion.setText("");
        campoCorreo.setText("");
        tabla.clearSelection();
        botonGuardar.setText("Guardar");
        botonEliminar.setEnabled(false);
        botonVerMascotas.setEnabled(false);
        etiquetaMensaje.setText(" ");
        campoIdentificacion.requestFocusInWindow();
    }

    public Cliente getClienteSeleccionado() {
        return clienteSeleccionado;
    }

    public String getIdentificacion() {
        return campoIdentificacion.getText().trim();
    }

    public String getNombre() {
        return campoNombre.getText().trim();
    }

    public String getApellidos() {
        return campoApellidos.getText().trim();
    }

    public String getTelefono() {
        return campoTelefono.getText().trim();
    }

    public String getDireccion() {
        return campoDireccion.getText().trim();
    }

    public String getCorreo() {
        return campoCorreo.getText().trim();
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

    public void alVerMascotas(ActionListener listener) {
        botonVerMascotas.addActionListener(listener);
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

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
