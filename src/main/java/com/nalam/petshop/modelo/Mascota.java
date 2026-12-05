package com.nalam.petshop.modelo;

/**
 * Representa una mascota asociada a un cliente (tabla mascota).
 */
public class Mascota {

    private int idMascota;
    private String nombreMascota;
    private String especie;
    private String raza;
    private Integer edad;
    private int idCliente;

    // Campo auxiliar que se llena con un JOIN a la tabla cliente.
    private String nombreCliente;

    public Mascota() {
    }

    public Mascota(int idMascota, String nombreMascota, String especie, String raza,
                   Integer edad, int idCliente) {
        this.idMascota = idMascota;
        this.nombreMascota = nombreMascota;
        this.especie = especie;
        this.raza = raza;
        this.edad = edad;
        this.idCliente = idCliente;
    }

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        this.nombreMascota = nombreMascota;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    @Override
    public String toString() {
        return nombreMascota + " (" + especie + ")";
    }
}
