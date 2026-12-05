package com.nalam.petshop.vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Tema visual compartido de Nalam Pet Shop.
 */
public final class UiTheme {

    public static final Color TEAL = new Color(15, 118, 110);
    public static final Color TEAL_DARK = new Color(15, 59, 58);
    public static final Color TEAL_ACTIVE = new Color(17, 122, 114);
    public static final Color TEAL_HOVER = new Color(23, 92, 88);
    public static final Color TEAL_LIGHT = new Color(204, 251, 241);
    public static final Color FONDO = new Color(243, 244, 246);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(31, 41, 55);
    public static final Color TEXTO_SUAVE = new Color(107, 114, 128);
    public static final Color BORDE = new Color(229, 231, 235);
    public static final Color ROJO = new Color(220, 38, 38);
    public static final Color VERDE = new Color(21, 128, 61);
    public static final Color AMARILLO = new Color(180, 83, 9);
    public static final Color ENTRADA_BORDE = new Color(209, 213, 219);

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_MEDIA = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font TITULO_GRANDE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font NUMERO = new Font("Segoe UI", Font.BOLD, 30);

    private UiTheme() {
    }

    public static JButton botonPrimario(String texto) {
        return new BotonRedondeado(texto, TEAL, Color.WHITE, TEAL, false);
    }

    public static JButton botonContorno(String texto) {
        return new BotonRedondeado(texto, Color.WHITE, TEAL, TEAL, true);
    }

    public static JButton botonPeligro(String texto) {
        return new BotonRedondeado(texto, ROJO, Color.WHITE, ROJO, false);
    }

    public static JButton botonSecundario(String texto) {
        return new BotonRedondeado(texto, new Color(229, 231, 235), TEXTO, BORDE, false);
    }

    public static JButton enlace(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setForeground(TEAL);
        boton.setBackground(BLANCO);
        boton.setBorder(new EmptyBorder(0, 0, 0, 0));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setOpaque(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        return boton;
    }

    public static JLabel etiquetaCampo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiqueta.setForeground(TEXTO_SUAVE);
        return etiqueta;
    }

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(TITULO);
        label.setForeground(TEXTO);
        return label;
    }

    public static JLabel subtitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_MEDIA);
        label.setForeground(TEXTO_SUAVE);
        return label;
    }

    public static CampoTextoPlaceholder campo(String placeholder) {
        CampoTextoPlaceholder campo = new CampoTextoPlaceholder(placeholder);
        estiloCampo(campo);
        return campo;
    }

    public static void estiloCampo(JTextField campo) {
        campo.setFont(FUENTE);
        campo.setForeground(TEXTO);
        campo.setBackground(BLANCO);
        campo.setPreferredSize(new Dimension(260, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ENTRADA_BORDE),
                new EmptyBorder(6, 8, 6, 8)));

        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(TEAL),
                        new EmptyBorder(6, 8, 6, 8)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ENTRADA_BORDE),
                        new EmptyBorder(6, 8, 6, 8)));
            }
        });
    }

    public static void estiloCombo(JComboBox<?> combo) {
        combo.setFont(FUENTE);
        combo.setForeground(TEXTO);
        combo.setBackground(BLANCO);
        combo.setPreferredSize(new Dimension(260, 34));
    }

    public static void estiloTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setForeground(TEXTO);
        tabla.setBackground(BLANCO);
        tabla.setGridColor(BORDE);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(TEAL_LIGHT);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected,
                                                           boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(TEAL);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                return label;
            }
        });
    }

    public static JScrollPane scrollTabla(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(BLANCO);
        return scroll;
    }

    public static PanelRedondeado tarjeta() {
        PanelRedondeado panel = new PanelRedondeado(BLANCO, BORDE);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        panel.setLayout(new java.awt.BorderLayout());
        return panel;
    }

    public static JLabel separadorHorizontal() {
        JLabel linea = new JLabel(" ");
        linea.setOpaque(true);
        linea.setBackground(BORDE);
        linea.setPreferredSize(new Dimension(0, 1));
        return linea;
    }
}
