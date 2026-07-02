package com.kevgestion.dao;

import com.kevgestion.config.DatabaseConnection;
import com.kevgestion.model.Paciente;
import com.kevgestion.repository.PacienteRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO implements PacienteRepository {

    @Override
    public boolean registrar(Paciente p) {
        String sql = "INSERT INTO Paciente (dni, nombres, apellidos, fecha_nacimiento, "
                + "sexo, telefono, direccion, correo, activo) VALUES (?,?,?,?,?,?,?,?,1)";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getDni());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellidos());
            ps.setDate(4, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(5, p.getSexo());
            ps.setString(6, p.getTelefono());
            ps.setString(7, p.getDireccion());
            ps.setString(8, p.getCorreo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Paciente p) {
        String sql = "UPDATE Paciente SET nombres=?, apellidos=?, fecha_nacimiento=?, "
                + "sexo=?, telefono=?, direccion=?, correo=? WHERE id_paciente=?";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombres());
            ps.setString(2, p.getApellidos());
            ps.setDate(3, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(4, p.getSexo());
            ps.setString(5, p.getTelefono());
            ps.setString(6, p.getDireccion());
            ps.setString(7, p.getCorreo());
            ps.setInt(8, p.getIdPaciente());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminarLogico(int idPaciente) {
        String sql = "UPDATE Paciente SET activo = 0 WHERE id_paciente = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public Paciente buscarPorDni(String dni) {
        String sql = "SELECT * FROM Paciente WHERE dni = ? AND activo = 1";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por DNI: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Paciente buscarPorId(int idPaciente) {
        String sql = "SELECT * FROM Paciente WHERE id_paciente = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Paciente> listarTodos() {
        List<Paciente> lista = new ArrayList<>();
        String sql = "SELECT * FROM Paciente WHERE activo = 1 ORDER BY apellidos, nombres";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearPaciente(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar pacientes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public int contarPacientesActivos() {
        String sql = "SELECT COUNT(*) AS total FROM Paciente WHERE activo = 1";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar pacientes: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public java.util.Map<String, Integer> contarPorSexo() {
        java.util.Map<String, Integer> resultado = new java.util.LinkedHashMap<>();
        resultado.put("M", 0);
        resultado.put("F", 0);
        String sql = "SELECT sexo, COUNT(*) AS total FROM Paciente WHERE activo = 1 GROUP BY sexo";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("sexo"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar pacientes por sexo: " + e.getMessage(), e);
        }
        return resultado;
    }

    private Paciente mapearPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setIdPaciente(rs.getInt("id_paciente"));
        p.setDni(rs.getString("dni"));
        p.setNombres(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
        p.setSexo(rs.getString("sexo"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        p.setCorreo(rs.getString("correo"));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
}
