package com.nalam.petshop.modelo;

import java.math.BigDecimal;

/**
 * Resumen de atenciones y facturacion por tipo de servicio.
 */
public class ResumenServicio {

    private String nombreServicio;
    private int cantidadAtenciones;
    private BigDecimal totalFacturado;

    public ResumenServicio() {
    }

    public ResumenServicio(String nombreServicio, int cantidadAtenciones,
                           BigDecimal totalFacturado) {
        this.nombreServicio = nombreServicio;
        this.cantidadAtenciones = cantidadAtenciones;
        this.totalFacturado = totalFacturado;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public int getCantidadAtenciones() {
        return cantidadAtenciones;
    }

    public void setCantidadAtenciones(int cantidadAtenciones) {
        this.cantidadAtenciones = cantidadAtenciones;
    }

    public BigDecimal getTotalFacturado() {
        return totalFacturado;
    }

    public void setTotalFacturado(BigDecimal totalFacturado) {
        this.totalFacturado = totalFacturado;
    }
}
