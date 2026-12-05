package com.nalam.petshop.modelo;

import java.math.BigDecimal;

/**
 * Representa un servicio del catalogo (tabla tipo_servicio).
 */
public class TipoServicio {

    private int idTipoServicio;
    private String nombreServicio;
    private String descripcion;
    private BigDecimal precioBase;

    public TipoServicio() {
    }

    public TipoServicio(int idTipoServicio, String nombreServicio, String descripcion,
                        BigDecimal precioBase) {
        this.idTipoServicio = idTipoServicio;
        this.nombreServicio = nombreServicio;
        this.descripcion = descripcion;
        this.precioBase = precioBase;
    }

    public int getIdTipoServicio() {
        return idTipoServicio;
    }

    public void setIdTipoServicio(int idTipoServicio) {
        this.idTipoServicio = idTipoServicio;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    @Override
    public String toString() {
        return nombreServicio + " - $" + precioBase;
    }
}
