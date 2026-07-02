package com.kevgestion.dao;

import com.kevgestion.config.DatabaseConnection;
import com.kevgestion.model.Diagnostico;
import com.kevgestion.model.HistoriaClinica;
import com.kevgestion.model.Tratamiento;
import com.kevgestion.repository.HistoriaClinicaRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistoriaClinicaDAO implements HistoriaClinicaRepository {

    @Override
    public boolean registrar(HistoriaClinica h) {
        String sqlDiag = "INSERT INTO Diagnostico (codigo_cie10, descripcion, observaciones) "
                + "OUTPUT INSERTED.id_diagnostico VALUES (?,?,?)";
        String sqlTrat = "INSERT INTO Tratamiento (medicamento, dosis, frecuencia, duracion, indicaciones) "
                + "OUTPUT INSERTED.id_tratamiento VALUES (?,?,?,?,?)";
        String sqlHist = "INSERT INTO HistoriaClinica (id_paciente, fecha_atencion, motivo_consulta, "
                + "medico_responsable, id_diagnostico, id_tratamiento, observaciones_generales) "
                + "VALUES (?,?,?,?,?,?,?)";

        Connection con = null;
        try {
            con = DatabaseConnection.getInstance().getConnection();
            con.setAutoCommit(false); // transaccion: o se guarda todo, o nada (RNF03)

            Integer idDiagnostico = null;
            if (h.getDiagnostico() != null) {
                try (PreparedStatement ps = con.prepareStatement(sqlDiag)) {
                    ps.setString(1, h.getDiagnostico().getCodigoCie10());
                    ps.setString(2, h.getDiagnostico().getDescripcion());
                    ps.setString(3, h.getDiagnostico().getObservaciones());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) idDiagnostico = rs.getInt(1);
                    }
                }
            }

            Integer idTratamiento = null;
            if (h.getTratamiento() != null) {
                try (PreparedStatement ps = con.prepareStatement(sqlTrat)) {
                    ps.setString(1, h.getTratamiento().getMedicamento());
                    ps.setString(2, h.getTratamiento().getDosis());
                    ps.setString(3, h.getTratamiento().getFrecuencia());
                    ps.setString(4, h.getTratamiento().getDuracion());
                    ps.setString(5, h.getTratamiento().getIndicaciones());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) idTratamiento = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlHist)) {
                ps.setInt(1, h.getIdPaciente());
                ps.setTimestamp(2, Timestamp.valueOf(h.getFechaAtencion()));
                ps.setString(3, h.getMotivoConsulta());
                ps.setString(4, h.getMedicoResponsable());
                if (idDiagnostico != null) ps.setInt(5, idDiagnostico); else ps.setNull(5, Types.INTEGER);
                if (idTratamiento != null) ps.setInt(6, idTratamiento); else ps.setNull(6, Types.INTEGER);
                ps.setString(7, h.getObservacionesGenerales());
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { /* ignorado */ }
            }
            throw new RuntimeException("Error al registrar historia clinica: " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ex) { /* ignorado */ }
            }
        }
    }

    @Override
    public List<HistoriaClinica> buscarPorIdPaciente(int idPaciente) {
        List<HistoriaClinica> lista = new ArrayList<>();
        String sql = "SELECT h.*, d.codigo_cie10, d.descripcion AS diag_descripcion, d.observaciones AS diag_obs, "
                + "t.medicamento, t.dosis, t.frecuencia, t.duracion, t.indicaciones "
                + "FROM HistoriaClinica h "
                + "LEFT JOIN Diagnostico d ON h.id_diagnostico = d.id_diagnostico "
                + "LEFT JOIN Tratamiento t ON h.id_tratamiento = t.id_tratamiento "
                + "WHERE h.id_paciente = ? ORDER BY h.fecha_atencion DESC";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearHistoria(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar historias por paciente: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public HistoriaClinica buscarPorId(int idHistoria) {
        String sql = "SELECT h.*, d.codigo_cie10, d.descripcion AS diag_descripcion, d.observaciones AS diag_obs, "
                + "t.medicamento, t.dosis, t.frecuencia, t.duracion, t.indicaciones "
                + "FROM HistoriaClinica h "
                + "LEFT JOIN Diagnostico d ON h.id_diagnostico = d.id_diagnostico "
                + "LEFT JOIN Tratamiento t ON h.id_tratamiento = t.id_tratamiento "
                + "WHERE h.id_historia = ?";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearHistoria(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar historia: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public int contarHistoriasRegistradas() {
        String sql = "SELECT COUNT(*) AS total FROM HistoriaClinica";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar historias: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public int contarHistoriasHoy() {
        String sql = "SELECT COUNT(*) AS total FROM HistoriaClinica WHERE CAST(fecha_atencion AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar historias de hoy: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public java.util.LinkedHashMap<String, Integer> contarUltimos7Dias() {
        java.util.LinkedHashMap<String, Integer> resultado = new java.util.LinkedHashMap<>();

        // Inicializa los ultimos 7 dias en 0, para que el grafico muestre huecos correctamente
        java.time.LocalDate hoy = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            resultado.put(hoy.minusDays(i).format(fmt), 0);
        }

        String sql = "SELECT CAST(fecha_atencion AS DATE) AS dia, COUNT(*) AS total "
                + "FROM HistoriaClinica "
                + "WHERE fecha_atencion >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) "
                + "GROUP BY CAST(fecha_atencion AS DATE)";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.time.LocalDate dia = rs.getDate("dia").toLocalDate();
                resultado.put(dia.format(fmt), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar historias de los ultimos 7 dias: " + e.getMessage(), e);
        }
        return resultado;
    }

    private HistoriaClinica mapearHistoria(ResultSet rs) throws SQLException {
        HistoriaClinica h = new HistoriaClinica();
        h.setIdHistoria(rs.getInt("id_historia"));
        h.setIdPaciente(rs.getInt("id_paciente"));
        h.setFechaAtencion(rs.getTimestamp("fecha_atencion").toLocalDateTime());
        h.setMotivoConsulta(rs.getString("motivo_consulta"));
        h.setMedicoResponsable(rs.getString("medico_responsable"));
        h.setObservacionesGenerales(rs.getString("observaciones_generales"));

        if (rs.getString("diag_descripcion") != null) {
            Diagnostico d = new Diagnostico();
            d.setCodigoCie10(rs.getString("codigo_cie10"));
            d.setDescripcion(rs.getString("diag_descripcion"));
            d.setObservaciones(rs.getString("diag_obs"));
            h.setDiagnostico(d);
        }

        if (rs.getString("medicamento") != null) {
            Tratamiento t = new Tratamiento();
            t.setMedicamento(rs.getString("medicamento"));
            t.setDosis(rs.getString("dosis"));
            t.setFrecuencia(rs.getString("frecuencia"));
            t.setDuracion(rs.getString("duracion"));
            t.setIndicaciones(rs.getString("indicaciones"));
            h.setTratamiento(t);
        }

        return h;
    }
}
