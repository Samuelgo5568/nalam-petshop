package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;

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
 * Modulo de gestion de clientes.
 */
public class ClienteView extends JPanel {

    private final JTextField campoIdentificacion = new JTextField();
    private final JTextField campoNombre = new JTextField();
    private final JTextField campoApellidos = new JTextField();
    private final JTextField campoTelefono = new JTextField();
    private final JTextField campoDireccion = new JTextField();
    private final JTextField campoCorreo = new JTextField();

    private final JButton botonGuardar = UiTheme.botonPrimario("Guardar");
    private final JButton botonActualizar = UiTheme.botonContorno("Actualizar");
    private final JButton botonEliminar = UiTheme.botonPeligro("Eliminar");
    private final JButton botonLimpiar = UiTheme.botonContorno("Limpiar");
    private final JButton botonVerMascotas = UiTheme.enlace("Ver mascotas del cliente >");

    private final JTextField campoBusqueda = UiTheme.campo("Buscar por nombre...");
    private final JButton botonBuscar = UiTheme.botonPrimario("Buscar");
    private final JButton botonVerTodos = UiTheme.botonContorno("Ver todos");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre completo", "Teléfono", "Correo"}, 0) {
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
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.FONDO);
        setBorder(new EmptyBorder(22, 28, 20, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        limpiarFormulario();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titulo = UiTheme.titulo("Gestión de clientes");
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                titulo.getPreferredSize().height));

        JLabel subtitulo = UiTheme.subtitulo(
                "Administra la información de los clientes de Nalam Pet Shop.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                subtitulo.getPreferredSize().height));

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(subtitulo);
        return panel;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearPanelTabla(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.setPreferredSize(new Dimension(330, 0));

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

        JLabel titulo = new JLabel("Datos del cliente");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(UiTheme.TEAL);
        tarjeta.add(titulo, gbc);

        UiTheme.estiloCampo(campoIdentificacion);
        UiTheme.estiloCampo(campoNombre);
        UiTheme.estiloCampo(campoApellidos);
        UiTheme.estiloCampo(campoTelefono);
        UiTheme.estiloCampo(campoDireccion);
        UiTheme.estiloCampo(campoCorreo);

        int fila = 1;
        fila = agregarCampo(tarjeta, gbc, fila, "Identificación", campoIdentificacion);
        fila = agregarCampo(tarjeta, gbc, fila, "Nombres", campoNombre);
        fila = agregarCampo(tarjeta, gbc, fila, "Apellidos", campoApellidos);
        fila = agregarCampo(tarjeta, gbc, fila, "Teléfono", campoTelefono);
        fila = agregarCampo(tarjeta, gbc, fila, "Dirección", campoDireccion);
        fila = agregarCampo(tarjeta, gbc, fila, "Correo electrónico", campoCorreo);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonActualizar);
        botones.add(botonEliminar);
        botones.add(botonLimpiar);

        gbc.gridy = fila;
        gbc.insets = new Insets(4, 0, 0, 0);
        tarjeta.add(botones, gbc);

        contenedor.add(tarjeta, BorderLayout.NORTH);
        return contenedor;
    }

    private int agregarCampo(JPanel panel, GridBagConstraints gbc, int fila,
                             String etiqueta, JTextField campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 3, 0);

        JLabel label = UiTheme.etiquetaCampo(etiqueta);
        panel.add(label, gbc);

        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 9, 0);
        panel.add(campo, gbc);

        return fila + 2;
    }

    private JPanel crearPanelTabla() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 10));
        contenedor.setOpaque(false);

        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraBusqueda.setOpaque(false);
        campoBusqueda.setPreferredSize(new Dimension(330, 34));
        barraBusqueda.add(campoBusqueda);
        barraBusqueda.add(botonBuscar);
        contenedor.add(barraBusqueda, BorderLayout.NORTH);

        JScrollPane scroll = UiTheme.scrollTabla(tabla);
        contenedor.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);

        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setOpaque(false);
        etiquetaConteo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaConteo.setForeground(UiTheme.TEXTO_SUAVE);
        izquierda.add(etiquetaConteo);
        izquierda.add(Box.createRigidArea(new Dimension(0, 4)));
        izquierda.add(botonVerMascotas);

        etiquetaMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaMensaje.setForeground(UiTheme.TEXTO_SUAVE);
        etiquetaMensaje.setHorizontalAlignment(SwingConstants.RIGHT);

        pie.add(izquierda, BorderLayout.WEST);
        pie.add(etiquetaMensaje, BorderLayout.CENTER);
        contenedor.add(pie, BorderLayout.SOUTH);

        return contenedor;
    }

    private void configurarTabla() {
        UiTheme.estiloTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(200);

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
                    cliente.getNombreCompleto(),
                    cliente.getTelefono(),
                    valor(cliente.getCorreo())
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " cliente" : " clientes"));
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
        etiquetaMensaje.setForeground(error ? UiTheme.ROJO : UiTheme.VERDE);
    }

    public void alGuardar(ActionListener listener) {
        botonGuardar.addActionListener(listener);
    }

    public void alActualizar(ActionListener listener) {
        botonActualizar.addActionListener(listener);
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

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
