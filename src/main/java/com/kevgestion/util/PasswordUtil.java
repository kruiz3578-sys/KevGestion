package com.kevgestion.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilidad para encriptar contrasenas con SHA-256 (RNF03: Seguridad).
 * Nunca se guarda la contrasena en texto plano en la base de datos.
 */
public class PasswordUtil {

    public static String encriptar(String textoPlano) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(textoPlano.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Error al encriptar la contrasena", e);
        }
    }

    public static boolean verificar(String textoPlano, String hashGuardado) {
        String hashCalculado = encriptar(textoPlano);
        return hashCalculado.equals(hashGuardado);
    }
}
