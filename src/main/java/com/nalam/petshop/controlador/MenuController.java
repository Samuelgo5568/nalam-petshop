package com.nalam.petshop.controlador;

import com.nalam.petshop.dao.ClienteDAO;
import com.nalam.petshop.dao.ComprobanteDAO;
import com.nalam.petshop.dao.ConsultaDAO;
import com.nalam.petshop.dao.MascotaDAO;
import com.nalam.petshop.dao.ServicioRealizadoDAO;
import com.nalam.petshop.modelo.RegistroHistorial;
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

import java.sql.SQLException;
import java.util.List;

/**
 * Decide que modulo se abre desde el menu principal.
 */
public class MenuController {

    private final MenuView vista;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final MascotaDAO mascotaDAO = new MascotaDAO();
    private final ServicioRealizadoDAO servicioDAO = new ServicioRealizadoDAO();
    private final ComprobanteDAO comprobanteDAO = new ComprobanteDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    public MenuController(MenuView vista) {
        this.vista = vista;
        this.vista.setAlSeleccionarModulo(this::abrirModulo);
        cargarDashboard();
    }

    private void cargarDashboard() {
        try {
            int clientes = clienteDAO.listar().size();
            int mascotas = mascotaDAO.listar().size();
            int serviciosDia = servicioDAO.contarDelDia();
            int comprobantes = comprobanteDAO.listar().size();
            List<RegistroHistorial> ultimos = consultaDAO.listarHistorial(null, null);

            vista.setResumen(clientes, mascotas, serviciosDia, comprobantes, ultimos);

        } catch (SQLException e) {
            vista.setResumen(0, 0, 0, 0, List.of());
        }
    }

    private void abrirModulo(String clave) {
        vista.marcarActivo(clave);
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
        new ServicioRealizadoController(
                servicioView, puedeEditar, puedeEliminar, this::abrirComprobantes);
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
