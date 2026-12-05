package com.nalam.petshop.vista;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Boton con esquinas redondeadas y variante de contorno.
 */
public class BotonRedondeado extends JButton {

    private final Color fondo;
    private final Color fondoHover;
    private final Color colorBorde;
    private final boolean contorno;

    public BotonRedondeado(String texto, Color fondo, Color colorTexto,
                           Color colorBorde, boolean contorno) {
        super(texto);
        this.fondo = fondo;
        this.fondoHover = contorno ? new Color(240, 253, 250) : fondo.brighter();
        this.colorBorde = colorBorde;
        this.contorno = contorno;

        setFont(UiTheme.FUENTE_BOLD);
        setForeground(colorTexto);
        setBackground(fondo);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(new EmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(fondoHover);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(fondo);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color actual = getBackground() == null ? fondo : getBackground();
        if (contorno) {
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(actual);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        if (contorno) {
            g2.setColor(colorBorde);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
