package com.nalam.petshop;

import com.nalam.petshop.controlador.ComprobanteController;
import com.nalam.petshop.vista.ComprobanteView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista de comprobantes con permisos de
 * generacion y gestion, y en modo solo consulta.
 */
public class PruebaVistaComprobante {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            probar(true, true);
            probar(true, false);
            probar(false, false);
            System.out.println("Vista de comprobantes construida correctamente.");
        });
    }

    private static void probar(boolean puedeGenerar, boolean puedeGestionar) {
        ComprobanteView vista = new ComprobanteView();
        new ComprobanteController(vista, puedeGenerar, puedeGestionar);

        JFrame ventana = new JFrame("Prueba de vista");
        ventana.setContentPane(vista);
        ventana.pack();
        ventana.dispose();
    }
}
