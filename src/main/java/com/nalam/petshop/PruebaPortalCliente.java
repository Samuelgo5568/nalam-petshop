package com.nalam.petshop;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.ComprobanteDAO;
import com.nalam.petshop.dao.ConsultaDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.dao.UsuarioDAO;
import com.nalam.petshop.modelo.Usuario;
import com.nalam.petshop.util.Sesion;

/**
 * Prueba manual del Paso 10: carga los datos del cliente autenticado.
 */
public class PruebaPortalCliente {

    public static void main(String[] args) {
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario usuario = usuarioDAO
                    .autenticar("cliente@nalam.com", "Cliente123")
                    .orElseThrow();

            Sesion.iniciar(usuario);

            System.out.println("Cliente autenticado: " + usuario.getNombre());
            System.out.println("id_cliente: " + usuario.getIdCliente());

            ClienteDAO clienteDAO = new ClienteDAO();
            MascotaDAO mascotaDAO = new MascotaDAO();
            ConsultaDAO consultaDAO = new ConsultaDAO();
            ComprobanteDAO comprobanteDAO = new ComprobanteDAO();

            System.out.println("Datos del cliente: "
                    + clienteDAO.buscarPorId(usuario.getIdCliente())
                    .orElseThrow()
                    .getNombreCompleto());
            System.out.println("Mascotas: "
                    + mascotaDAO.listarPorCliente(usuario.getIdCliente()).size());
            System.out.println("Atenciones: "
                    + consultaDAO.listarHistorial(usuario.getIdCliente(), null).size());
            System.out.println("Comprobantes: "
                    + comprobanteDAO.listarPorCliente(usuario.getIdCliente()).size());

            System.out.println("Portal del cliente: OK");

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        } finally {
            Sesion.cerrar();
        }
    }
}
