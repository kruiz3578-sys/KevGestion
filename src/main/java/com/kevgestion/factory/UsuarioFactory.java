package com.kevgestion.factory;

import com.kevgestion.model.Rol;
import com.kevgestion.model.Usuario;
import com.kevgestion.util.PasswordUtil;

/**
 * UsuarioFactory - Patron FACTORY
 *
 * Centraliza la creacion de objetos Usuario segun el rol (RF08).
 * Si en el futuro cada rol necesita reglas distintas al crearse
 * (por ejemplo, un ADMINISTRADOR requiere doble verificacion), el
 * cambio se hace aqui, sin tocar los Servlets.
 */
public class UsuarioFactory {

    public static Usuario crearUsuario(String username, String passwordPlano,
                                        String nombreCompleto, String rolTexto) {

        Rol rol = obtenerRol(rolTexto);
        String hash = PasswordUtil.encriptar(passwordPlano);

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(hash);
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }

    private static Rol obtenerRol(String rolTexto) {
        try {
            return Rol.valueOf(rolTexto.trim().toUpperCase());
        } catch (Exception e) {
            // Rol por defecto si viene un texto invalido
            return Rol.ASISTENTE;
        }
    }
}
