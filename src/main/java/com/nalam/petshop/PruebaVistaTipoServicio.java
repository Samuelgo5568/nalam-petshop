package com.nalam.petshop;

import com.nalam.petshop.controlador.TipoServicioController;
import com.nalam.petshop.vista.TipoServicioView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Prueba de humo: construye la vista del catalogo en modo edicion y en
 * modo consulta sin mostrar las ventanas.
 */
public class PruebaVistaTipoServicio {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            probar(false);
            probar(true);
            System.out.println("Vista de tipos de servicio construida correctamente.");
        });
    }

    private static void probar(boolean soloLectura) {
        TipoServicioView vista = new TipoServicioView();
        new TipoServicioController(vista, soloLectura);

        JFrame ventana = new JFrame("Prueba de vista");
        ventana.setContentPane(vista);
        ventana.pack();
        ventana.dispose();
    }
}
