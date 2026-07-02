package com.kevgestion.repository;

import com.kevgestion.model.Usuario;

/**
 * REPOSITORY (interfaz) - define QUE operaciones existen sobre Usuario,
 * sin decir COMO se hacen. La implementacion real (con SQL) esta en
 * com.kevgestion.dao.UsuarioDAO.
 *
 * Esto permite, por ejemplo, cambiar de SQL Server a otra base de datos
 * en el futuro sin tocar los Servlets ni el Facade.
 */
public interface UsuarioRepository {

    Usuario buscarPorUsername(String username);

    boolean actualizarIntentosFallidos(String username, int intentos);

    boolean bloquearUsuario(String username);

    boolean resetearIntentos(String username);

    boolean registrar(Usuario usuario);

    java.util.List<Usuario> listarTodos();

    boolean existeUsername(String username);

    boolean desbloquear(String username);
}
