package com.kevgestion.servlet;

import com.kevgestion.builder.HistoriaClinicaBuilder;
import com.kevgestion.facade.GestionClinicaFacade;
import com.kevgestion.model.Diagnostico;
import com.kevgestion.model.HistoriaClinica;
import com.kevgestion.model.Paciente;
import com.kevgestion.model.Tratamiento;
import com.kevgestion.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * HistoriaClinicaServlet - RF04, RF06.
 * Registra una nueva entrada de historia clinica para un paciente,
 * usando el patron Builder para armar el objeto.
 */
@WebServlet("/historia-clinica")
public class HistoriaClinicaServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String dni = req.getParameter("dni");
        if (dni != null && !dni.isBlank()) {
            Paciente paciente = facade.buscarPacientePorDni(dni.trim());
            req.setAttribute("paciente", paciente);
            if (paciente != null) {
                req.setAttribute("historial", facade.obtenerHistorialDePaciente(paciente.getIdPaciente()));
            } else {
                req.setAttribute("mensaje", "No se encontro un paciente activo con DNI: " + dni);
            }
        }

        req.getRequestDispatcher("/historia-clinica.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String dni = req.getParameter("dni");
            String motivoConsulta = req.getParameter("motivoConsulta");

            if (dni == null || dni.isBlank() || motivoConsulta == null || motivoConsulta.isBlank()) {
                req.setAttribute("mensaje", "El DNI del paciente y el motivo de consulta son obligatorios (RF06).");
                req.getRequestDispatcher("/historia-clinica.jsp").forward(req, resp);
                return;
            }

            Paciente paciente = facade.buscarPacientePorDni(dni.trim());
            if (paciente == null) {
                req.setAttribute("mensaje", "No existe un paciente activo con el DNI ingresado.");
                req.getRequestDispatcher("/historia-clinica.jsp").forward(req, resp);
                return;
            }

            // Medico responsable = el usuario logueado actualmente
            HttpSession session = req.getSession(false);
            Usuario usuarioLogueado = (Usuario) session.getAttribute("usuario");

            // Diagnostico (opcional)
            Diagnostico diagnostico = null;
            String descDiag = req.getParameter("diagnosticoDescripcion");
            if (descDiag != null && !descDiag.isBlank()) {
                diagnostico = new Diagnostico();
                diagnostico.setCodigoCie10(req.getParameter("diagnosticoCodigo"));
                diagnostico.setDescripcion(descDiag);
                diagnostico.setObservaciones(req.getParameter("diagnosticoObservaciones"));
            }

            // Tratamiento (opcional)
            Tratamiento tratamiento = null;
            String medicamento = req.getParameter("medicamento");
            if (medicamento != null && !medicamento.isBlank()) {
                tratamiento = new Tratamiento();
                tratamiento.setMedicamento(medicamento);
                tratamiento.setDosis(req.getParameter("dosis"));
                tratamiento.setFrecuencia(req.getParameter("frecuencia"));
                tratamiento.setDuracion(req.getParameter("duracion"));
                tratamiento.setIndicaciones(req.getParameter("indicaciones"));
            }

            // Armado del objeto con el patron BUILDER
            HistoriaClinica historia = new HistoriaClinicaBuilder()
                    .paraPaciente(paciente.getIdPaciente())
                    .conFecha(LocalDateTime.now())
                    .conMotivoConsulta(motivoConsulta.trim())
                    .conMedicoResponsable(usuarioLogueado.getNombreCompleto())
                    .conDiagnostico(diagnostico)
                    .conTratamiento(tratamiento)
                    .conObservaciones(req.getParameter("observacionesGenerales"))
                    .build();

            facade.registrarHistoriaClinica(historia);

            resp.sendRedirect(req.getContextPath() + "/historia-clinica?dni=" + dni + "&registrado=1");

        } catch (IllegalStateException e) {
            req.setAttribute("mensaje", e.getMessage());
            req.getRequestDispatcher("/historia-clinica.jsp").forward(req, resp);
        }
    }
}
