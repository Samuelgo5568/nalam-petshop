package com.nalam.petshop.util;

import com.nalam.petshop.modelo.Usuario;

/**
 * Mantiene el usuario autenticado mientras la aplicacion esta abierta.
 */
public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }

    public static void cerrar() {
        usuarioActual = null;
    }

    public static boolean tieneRol(String nombreRol) {
        return usuarioActual != null
                && usuarioActual.getNombreRol() != null
                && usuarioActual.getNombreRol().equalsIgnoreCase(nombreRol);
    }
}
