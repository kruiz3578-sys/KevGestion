package com.kevgestion.dao;

import com.kevgestion.config.DatabaseConnection;
import com.kevgestion.model.Rol;
import com.kevgestion.model.Usuario;
import com.kevgestion.repository.UsuarioRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO (Data Access Object) - implementacion REAL de UsuarioRepository
 * usando JDBC + SQL Server.
 */
public class UsuarioDAO implements UsuarioRepository {

    @Override
    public Usuario buscarPorUsername(String username) {
        String sql = "SELECT id_usuario, username, password_hash, nombre_completo, "
                + "rol, activo, intentos_fallidos, bloqueado "
                + "FROM Usuario WHERE username = ?";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setRol(Rol.valueOf(rs.getString("rol")));
                    u.setActivo(rs.getBoolean("activo"));
                    return u;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Devuelve true si el usuario esta bloqueado por intentos fallidos.
     */
    public boolean estaBloqueado(String username) {
        String sql = "SELECT bloqueado FROM Usuario WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("bloqueado");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar bloqueo: " + e.getMessage(), e);
        }
        return false;
    }

    public int obtenerIntentosFallidos(String username) {
        String sql = "SELECT intentos_fallidos FROM Usuario WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("intentos_fallidos");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener intentos: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean actualizarIntentosFallidos(String username, int intentos) {
        String sql = "UPDATE Usuario SET intentos_fallidos = ? WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, intentos);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar intentos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean bloquearUsuario(String username) {
        String sql = "UPDATE Usuario SET bloqueado = 1 WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al bloquear usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean resetearIntentos(String username) {
        String sql = "UPDATE Usuario SET intentos_fallidos = 0 WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al resetear intentos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean registrar(Usuario u) {
        String sql = "INSERT INTO Usuario (username, password_hash, nombre_completo, rol, activo) "
                + "VALUES (?,?,?,?,1)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getNombreCompleto());
            ps.setString(4, u.getRol().name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public java.util.List<Usuario> listarTodos() {
        java.util.List<Usuario> lista = new java.util.ArrayList<>();
        String sql = "SELECT id_usuario, username, nombre_completo, rol, activo, bloqueado "
                + "FROM Usuario ORDER BY nombre_completo";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setUsername(rs.getString("username"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setRol(Rol.valueOf(rs.getString("rol")));
                u.setActivo(rs.getBoolean("activo"));
                lista.add(u);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar usuarios: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public boolean existeUsername(String username) {
        String sql = "SELECT COUNT(*) AS total FROM Usuario WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total") > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar username: " + e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean desbloquear(String username) {
        String sql = "UPDATE Usuario SET bloqueado = 0, intentos_fallidos = 0 WHERE username = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al desbloquear usuario: " + e.getMessage(), e);
        }
    }
}
