package com.nalam.petshop.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa una atencion realizada a una mascota (tabla servicio_realizado).
 */
public class ServicioRealizado {

    private int idServicioRealizado;
    private LocalDateTime fechaHora;
    private String observaciones;
    private int idMascota;
    private int idUsuario;
    private int idTipoServicio;

    // Campos auxiliares para las consultas con JOIN.
    private String nombreMascota;
    private String nombreCliente;
    private String nombreServicio;
    private String nombreUsuario;
    private BigDecimal precioBase;

    public ServicioRealizado() {
    }

    public ServicioRealizado(int idServicioRealizado, LocalDateTime fechaHora,
                             String observaciones, int idMascota, int idUsuario,
                             int idTipoServicio) {
        this.idServicioRealizado = idServicioRealizado;
        this.fechaHora = fechaHora;
        this.observaciones = observaciones;
        this.idMascota = idMascota;
        this.idUsuario = idUsuario;
        this.idTipoServicio = idTipoServicio;
    }

    public int getIdServicioRealizado() {
        return idServicioRealizado;
    }

    public void setIdServicioRealizado(int idServicioRealizado) {
        this.idServicioRealizado = idServicioRealizado;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdTipoServicio() {
        return idTipoServicio;
    }

    public void setIdTipoServicio(int idTipoServicio) {
        this.idTipoServicio = idTipoServicio;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        this.nombreMascota = nombreMascota;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    @Override
    public String toString() {
        return "Servicio #" + idServicioRealizado + " - " + nombreServicio;
    }
}
