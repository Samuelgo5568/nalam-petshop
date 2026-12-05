package com.nalam.petshop.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa el comprobante de un servicio realizado (tabla comprobante).
 */
public class Comprobante {

    private int idComprobante;
    private LocalDateTime fechaEmision;
    private BigDecimal totalPagado;
    private int idServicioRealizado;

    // Campos auxiliares para la consulta completa con JOIN.
    private String nombreCliente;
    private String identificacionCliente;
    private String nombreMascota;
    private String nombreServicio;
    private String descripcionServicio;
    private LocalDateTime fechaServicio;
    private BigDecimal precioBase;
    private String nombreUsuario;

    public Comprobante() {
    }

    public Comprobante(int idComprobante, LocalDateTime fechaEmision,
                       BigDecimal totalPagado, int idServicioRealizado) {
        this.idComprobante = idComprobante;
        this.fechaEmision = fechaEmision;
        this.totalPagado = totalPagado;
        this.idServicioRealizado = idServicioRealizado;
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public BigDecimal getTotalPagado() {
        return totalPagado;
    }

    public void setTotalPagado(BigDecimal totalPagado) {
        this.totalPagado = totalPagado;
    }

    public int getIdServicioRealizado() {
        return idServicioRealizado;
    }

    public void setIdServicioRealizado(int idServicioRealizado) {
        this.idServicioRealizado = idServicioRealizado;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getIdentificacionCliente() {
        return identificacionCliente;
    }

    public void setIdentificacionCliente(String identificacionCliente) {
        this.identificacionCliente = identificacionCliente;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        this.nombreMascota = nombreMascota;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public String getDescripcionServicio() {
        return descripcionServicio;
    }

    public void setDescripcionServicio(String descripcionServicio) {
        this.descripcionServicio = descripcionServicio;
    }

    public LocalDateTime getFechaServicio() {
        return fechaServicio;
    }

    public void setFechaServicio(LocalDateTime fechaServicio) {
        this.fechaServicio = fechaServicio;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    @Override
    public String toString() {
        return "Comprobante #" + idComprobante + " - $" + totalPagado;
    }
}
