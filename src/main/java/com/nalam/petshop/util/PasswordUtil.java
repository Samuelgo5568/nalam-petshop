package com.nalam.petshop.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/**
 * Utilidades para manejar las contrasenas.
 * El hash SHA-256 en hexadecimal es compatible con SHA2(texto, 256) de MySQL.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Calcula el SHA-256 de un texto y lo devuelve en hexadecimal minusculas.
     */
    public static String sha256(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El texto no puede ser nulo");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("El algoritmo SHA-256 no esta disponible", e);
        }
    }

    /**
     * Compara una contrasena escrita por el usuario con el hash guardado.
     */
    public static boolean coincide(String textoPlano, String hashGuardado) {
        if (textoPlano == null || hashGuardado == null) {
            return false;
        }

        String calculado = sha256(textoPlano);
        String guardado = hashGuardado.toLowerCase(Locale.ROOT);

        return MessageDigest.isEqual(
                calculado.getBytes(StandardCharsets.UTF_8),
                guardado.getBytes(StandardCharsets.UTF_8));
    }
}
