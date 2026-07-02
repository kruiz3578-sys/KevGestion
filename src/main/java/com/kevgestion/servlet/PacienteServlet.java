package com.kevgestion.servlet;

import com.kevgestion.facade.GestionClinicaFacade;
import com.kevgestion.model.Paciente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/**
 * PacienteServlet - RF01, RF02, RF03, RF04, RF06.
 * Maneja: registrar, buscar por DNI (para ver su historial), listar.
 *
 * action=registrar   -> guarda un nuevo paciente
 * action=buscar       -> busca un paciente por DNI y muestra su historial
 * (sin action)        -> lista todos los pacientes activos
 */
@WebServlet("/pacientes")
public class PacienteServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String accion = req.getParameter("accion");

        // Eliminacion logica (RF03) - se hace por GET con confirmacion en el frontend
        if ("eliminar".equals(accion)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                facade.eliminarPaciente(Integer.parseInt(idStr));
            }
            resp.sendRedirect(req.getContextPath() + "/pacientes?eliminado=1");
            return;
        }

        // Cargar formulario de edicion (RF02)
        if ("editar".equals(accion)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                Paciente paciente = facade.buscarPacientePorId(Integer.parseInt(idStr));
                req.setAttribute("pacienteEditar", paciente);
            }
            req.setAttribute("listaPacientes", facade.listarPacientes());
            req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
            return;
        }

        String dni = req.getParameter("dni");

        if (dni != null && !dni.isBlank()) {
            Paciente paciente = facade.buscarPacientePorDni(dni.trim());
            req.setAttribute("pacienteEncontrado", paciente);
            if (paciente != null) {
                req.setAttribute("historial", facade.obtenerHistorialDePaciente(paciente.getIdPaciente()));
            } else {
                req.setAttribute("mensaje", "No se encontro ningun paciente activo con el DNI: " + dni);
            }
        }

        req.setAttribute("listaPacientes", facade.listarPacientes());
        req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String accion = req.getParameter("accion");

        // Actualizacion de paciente existente (RF02)
        if ("actualizar".equals(accion)) {
            try {
                Paciente paciente = new Paciente();
                paciente.setIdPaciente(Integer.parseInt(req.getParameter("idPaciente")));
                paciente.setNombres(req.getParameter("nombres").trim());
                paciente.setApellidos(req.getParameter("apellidos").trim());
                paciente.setFechaNacimiento(LocalDate.parse(req.getParameter("fechaNacimiento")));
                paciente.setSexo(req.getParameter("sexo"));
                paciente.setTelefono(req.getParameter("telefono"));
                paciente.setDireccion(req.getParameter("direccion"));
                paciente.setCorreo(req.getParameter("correo"));

                facade.actualizarPaciente(paciente);
                resp.sendRedirect(req.getContextPath() + "/pacientes?actualizado=1");
            } catch (Exception e) {
                req.setAttribute("mensaje", "No se pudo actualizar el paciente: " + e.getMessage());
                req.setAttribute("listaPacientes", facade.listarPacientes());
                req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
            }
            return;
        }

        try {
            // Validacion de campos obligatorios (RF06)
            String dni = req.getParameter("dni");
            String nombres = req.getParameter("nombres");
            String apellidos = req.getParameter("apellidos");
            String fechaNacStr = req.getParameter("fechaNacimiento");
            String sexo = req.getParameter("sexo");

            if (isVacio(dni) || isVacio(nombres) || isVacio(apellidos)
                    || isVacio(fechaNacStr) || isVacio(sexo)) {
                req.setAttribute("mensaje", "Todos los campos obligatorios deben completarse (RF06).");
                req.setAttribute("listaPacientes", facade.listarPacientes());
                req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
                return;
            }

            if (!dni.matches("\\d{8}")) {
                req.setAttribute("mensaje", "El DNI debe tener exactamente 8 digitos numericos.");
                req.setAttribute("listaPacientes", facade.listarPacientes());
                req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
                return;
            }

            Paciente paciente = new Paciente();
            paciente.setDni(dni.trim());
            paciente.setNombres(nombres.trim());
            paciente.setApellidos(apellidos.trim());
            paciente.setFechaNacimiento(LocalDate.parse(fechaNacStr));
            paciente.setSexo(sexo);
            paciente.setTelefono(req.getParameter("telefono"));
            paciente.setDireccion(req.getParameter("direccion"));
            paciente.setCorreo(req.getParameter("correo"));

            facade.registrarPaciente(paciente);
            resp.sendRedirect(req.getContextPath() + "/pacientes?registrado=1");

        } catch (IllegalStateException e) {
            req.setAttribute("mensaje", e.getMessage());
            req.setAttribute("listaPacientes", facade.listarPacientes());
            req.getRequestDispatcher("/pacientes.jsp").forward(req, resp);
        }
    }

    private boolean isVacio(String s) {
        return s == null || s.isBlank();
    }
}
