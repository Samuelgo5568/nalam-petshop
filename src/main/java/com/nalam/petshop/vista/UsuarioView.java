package com.nalam.petshop.vista;

import com.nalam.petshop.modelo.Cliente;
import com.nalam.petshop.modelo.Rol;
import com.nalam.petshop.modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
 * Modulo de gestion de usuarios y roles.
 */
public class UsuarioView extends JPanel {

    private static final Color FONDO = new Color(243, 244, 246);
    private static final Color TARJETA = Color.WHITE;
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(185, 28, 28);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color BORDE = new Color(229, 231, 235);

    private final JTextField campoNombre = new JTextField();
    private final JTextField campoCorreo = new JTextField();
    private final JPasswordField campoContrasena = new JPasswordField();
    private final JComboBox<Rol> comboRol = new JComboBox<>();
    private final JComboBox<Object> comboCliente = new JComboBox<>();

    private final JButton botonGuardar = crearBoton("Guardar", AZUL, Color.WHITE);
    private final JButton botonEliminar = crearBoton("Eliminar", ROJO, Color.WHITE);
    private final JButton botonLimpiar = crearBoton("Limpiar", new Color(229, 231, 235), TEXTO);

    private final JTextField campoBusqueda = new JTextField();
    private final JButton botonBuscar = crearBoton("Buscar", AZUL, Color.WHITE);
    private final JButton botonVerTodos = crearBoton("Ver todos", new Color(229, 231, 235), TEXTO);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Correo", "Rol", "Cliente"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);
    private final JLabel etiquetaConteo = new JLabel("0 usuarios");
    private final JLabel etiquetaMensaje = new JLabel(" ");
    private final JLabel etiquetaAyudaClave = new JLabel(
            "Obligatoria al crear. Déjala vacía al editar para conservarla.");
    private final List<Usuario> usuarios = new ArrayList<>();

    private Usuario usuarioSeleccionado;

    public UsuarioView() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCuerpo(), BorderLayout.CENTER);

        configurarTabla();
        comboRol.addActionListener(e -> actualizarClienteSegunRol());
        limpiarFormulario();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titulo = new JLabel("Gestión de usuarios");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Administra las cuentas, los roles y el acceso de los clientes al sistema.");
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

        JLabel titulo = new JLabel("Datos del usuario");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        tarjeta.add(titulo, gbc);

        gbc.gridy = 1;
        JLabel ayuda = new JLabel("El correo es la credencial de acceso.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(ayuda, gbc);

        estilizarCampo(campoNombre);
        estilizarCampo(campoCorreo);
        estilizarCampo(campoContrasena);
        estilizarCombo(comboRol);
        estilizarCombo(comboCliente);

        int fila = 2;
        fila = agregarCampo(tarjeta, gbc, fila, "Nombre completo *", campoNombre);
        fila = agregarCampo(tarjeta, gbc, fila, "Correo electrónico *", campoCorreo);
        fila = agregarCampo(tarjeta, gbc, fila, "Contraseña *", campoContrasena);
        fila = agregarCampo(tarjeta, gbc, fila, "Rol *", comboRol);
        fila = agregarCampo(tarjeta, gbc, fila, "Cliente asociado", comboCliente);

        gbc.gridy = fila;
        etiquetaAyudaClave.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaAyudaClave.setForeground(TEXTO_SUAVE);
        gbc.insets = new Insets(0, 0, 12, 0);
        tarjeta.add(etiquetaAyudaClave, gbc);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonEliminar);
        botones.add(botonLimpiar);

        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(botones, gbc);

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
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(210);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(180);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = tabla.getSelectedRow();
            if (filaVista < 0) {
                return;
            }

            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            if (filaModelo >= 0 && filaModelo < usuarios.size()) {
                usuarioSeleccionado = usuarios.get(filaModelo);
                cargarFormulario(usuarioSeleccionado);
                botonGuardar.setText("Actualizar");
                botonEliminar.setEnabled(true);
            }
        });
    }

    private void cargarFormulario(Usuario usuario) {
        campoNombre.setText(valor(usuario.getNombre()));
        campoCorreo.setText(valor(usuario.getCorreo()));
        campoContrasena.setText("");
        seleccionarRol(usuario.getIdRol());
        setClienteSeleccionado(usuario.getIdCliente());
    }

    public void setRoles(List<Rol> roles) {
        comboRol.removeAllItems();
        for (Rol rol : roles) {
            comboRol.addItem(rol);
        }
        if (comboRol.getItemCount() > 0) {
            comboRol.setSelectedIndex(0);
        }
        actualizarClienteSegunRol();
    }

    public void setClientes(List<Cliente> clientes) {
        comboCliente.removeAllItems();
        comboCliente.addItem("Sin cliente");
        for (Cliente cliente : clientes) {
            comboCliente.addItem(cliente);
        }
        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }
        actualizarClienteSegunRol();
    }

    public void setUsuarios(List<Usuario> lista) {
        usuarios.clear();
        usuarios.addAll(lista);

        modelo.setRowCount(0);
        for (Usuario usuario : lista) {
            modelo.addRow(new Object[]{
                    usuario.getIdUsuario(),
                    usuario.getNombre(),
                    usuario.getCorreo(),
                    usuario.getNombreRol(),
                    valor(usuario.getNombreCliente())
            });
        }

        etiquetaConteo.setText(lista.size()
                + (lista.size() == 1 ? " usuario" : " usuarios"));
        limpiarFormulario();
    }

    public void limpiarFormulario() {
        usuarioSeleccionado = null;
        campoNombre.setText("");
        campoCorreo.setText("");
        campoContrasena.setText("");

        if (comboRol.getItemCount() > 0) {
            comboRol.setSelectedIndex(0);
        }
        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }

        tabla.clearSelection();
        botonGuardar.setText("Guardar");
        botonEliminar.setEnabled(false);
        etiquetaMensaje.setText(" ");
        actualizarClienteSegunRol();
        campoNombre.requestFocusInWindow();
    }

    private void actualizarClienteSegunRol() {
        Rol rol = getRolSeleccionado();
        boolean esCliente = rol != null && "Cliente".equalsIgnoreCase(rol.getNombreRol());

        comboCliente.setEnabled(esCliente);
        if (!esCliente && comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }
    }

    private void seleccionarRol(int idRol) {
        for (int i = 0; i < comboRol.getItemCount(); i++) {
            Rol rol = comboRol.getItemAt(i);
            if (rol != null && rol.getIdRol() == idRol) {
                comboRol.setSelectedIndex(i);
                return;
            }
        }
    }

    public void setClienteSeleccionado(Integer idCliente) {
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

        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }
    }

    public Usuario getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    public String getNombreUsuario() {
        return campoNombre.getText().trim();
    }

    public String getCorreo() {
        return campoCorreo.getText().trim();
    }

    public String getContrasena() {
        return new String(campoContrasena.getPassword());
    }

    public Rol getRolSeleccionado() {
        Object item = comboRol.getSelectedItem();
        return item instanceof Rol rol ? rol : null;
    }

    public Cliente getClienteSeleccionado() {
        Object item = comboCliente.getSelectedItem();
        return item instanceof Cliente cliente ? cliente : null;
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

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
