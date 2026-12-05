package com.nalam.petshop.vista;

import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/**
 * Campo de texto que dibuja un placeholder cuando está vacío.
 */
public class CampoTextoPlaceholder extends JTextField {

    private final String placeholder;

    public CampoTextoPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(156, 163, 175));
            g2.setFont(getFont());
            Insets insets = getInsets();
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2
                    + g2.getFontMetrics().getAscent();
            g2.drawString(placeholder, insets.left, y);
            g2.dispose();
        }
    }
}
