package com.nalam.petshop.controlador;

import com.nalam.petshop.util.Sesion;
import com.nalam.petshop.vista.ClienteView;
import com.nalam.petshop.vista.ComprobanteView;
import com.nalam.petshop.vista.ConsultaView;
import com.nalam.petshop.vista.MascotaView;
import com.nalam.petshop.vista.MenuView;
import com.nalam.petshop.vista.PortalClienteView;
import com.nalam.petshop.vista.ServicioRealizadoView;
import com.nalam.petshop.vista.TipoServicioView;
import com.nalam.petshop.vista.UsuarioView;

/**
 * Decide que modulo se abre desde el menu principal.
 */
public class MenuController {

    private final MenuView vista;

    public MenuController(MenuView vista) {
        this.vista = vista;
        this.vista.setAlSeleccionarModulo(this::abrirModulo);
    }

    private void abrirModulo(String clave) {
        switch (clave) {
            case "clientes" -> abrirClientes();
            case "mascotas" -> abrirMascotas(null);
            case "tipos" -> abrirTiposServicio();
            case "servicios" -> abrirServicios();
            case "comprobantes" -> abrirComprobantes();
            case "consultas" -> abrirConsultas();
            case "usuarios" -> abrirUsuarios();
            case "mi-info" -> abrirPortalCliente(0);
            case "mis-mascotas" -> abrirPortalCliente(1);
            case "mi-historial" -> abrirPortalCliente(2);
            case "mis-comprobantes" -> abrirPortalCliente(3);
            default -> vista.mostrarModuloEnConstruccion(clave);
        }
    }

    private void abrirClientes() {
        ClienteView clienteView = new ClienteView();
        new ClienteController(clienteView, this::abrirMascotas);
        vista.mostrarContenido(clienteView);
    }

    private void abrirMascotas(Integer idClienteFiltro) {
        MascotaView mascotaView = new MascotaView();
        MascotaController controlador = new MascotaController(mascotaView);

        if (idClienteFiltro != null) {
            controlador.filtrarPorCliente(idClienteFiltro);
        }

        vista.mostrarContenido(mascotaView);
    }

    private void abrirTiposServicio() {
        boolean soloLectura = !(Sesion.tieneRol("Administrador")
                || Sesion.tieneRol("Encargado de Servicios"));

        TipoServicioView tipoServicioView = new TipoServicioView();
        new TipoServicioController(tipoServicioView, soloLectura);
        vista.mostrarContenido(tipoServicioView);
    }

    private void abrirServicios() {
        boolean puedeEditar = Sesion.tieneRol("Administrador")
                || Sesion.tieneRol("Recepcionista")
                || Sesion.tieneRol("Estilista");
        boolean puedeEliminar = Sesion.tieneRol("Administrador");

        ServicioRealizadoView servicioView = new ServicioRealizadoView();
        new ServicioRealizadoController(servicioView, puedeEditar, puedeEliminar);
        vista.mostrarContenido(servicioView);
    }

    private void abrirComprobantes() {
        boolean puedeGenerar = Sesion.tieneRol("Administrador")
                || Sesion.tieneRol("Recepcionista")
                || Sesion.tieneRol("Cajero");
        boolean puedeGestionar = Sesion.tieneRol("Administrador")
                || Sesion.tieneRol("Cajero");

        ComprobanteView comprobanteView = new ComprobanteView();
        new ComprobanteController(comprobanteView, puedeGenerar, puedeGestionar);
        vista.mostrarContenido(comprobanteView);
    }

    private void abrirConsultas() {
        ConsultaView consultaView = new ConsultaView();
        new ConsultaController(consultaView);
        vista.mostrarContenido(consultaView);
    }

    private void abrirUsuarios() {
        UsuarioView usuarioView = new UsuarioView();
        new UsuarioController(usuarioView);
        vista.mostrarContenido(usuarioView);
    }

    private void abrirPortalCliente(int pestana) {
        PortalClienteView portalView = new PortalClienteView();
        new PortalClienteController(portalView);
        portalView.setTab(pestana);
        vista.mostrarContenido(portalView);
    }
}
