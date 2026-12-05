package com.nalam.petshop.modelo;

import java.math.BigDecimal;

/**
 * Totales generales de una consulta de historial.
 */
public class TotalesConsulta {

    private int atenciones;
    private int comprobantes;
    private BigDecimal facturado;

    public TotalesConsulta() {
        this.facturado = BigDecimal.ZERO;
    }

    public TotalesConsulta(int atenciones, int comprobantes, BigDecimal facturado) {
        this.atenciones = atenciones;
        this.comprobantes = comprobantes;
        this.facturado = facturado == null ? BigDecimal.ZERO : facturado;
    }

    public int getAtenciones() {
        return atenciones;
    }

    public void setAtenciones(int atenciones) {
        this.atenciones = atenciones;
    }

    public int getComprobantes() {
        return comprobantes;
    }

    public void setComprobantes(int comprobantes) {
        this.comprobantes = comprobantes;
    }

    public BigDecimal getFacturado() {
        return facturado;
    }

    public void setFacturado(BigDecimal facturado) {
        this.facturado = facturado == null ? BigDecimal.ZERO : facturado;
    }
}
