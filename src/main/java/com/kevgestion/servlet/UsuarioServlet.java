package com.kevgestion.servlet;

import com.kevgestion.facade.GestionClinicaFacade;
import com.kevgestion.model.Rol;
import com.kevgestion.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * UsuarioServlet - RF08 (control de acceso por roles).
 * Solo un usuario con rol ADMINISTRADOR puede crear nuevos usuarios
 * o desbloquear cuentas bloqueadas por intentos fallidos.
 *
 * La creacion de usuarios usa el patron FACTORY (UsuarioFactory),
 * invocado desde el Facade.
 */
@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!esAdministrador(req)) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?sinPermiso=1");
            return;
        }

        String accion = req.getParameter("accion");
        if ("desbloquear".equals(accion)) {
            String username = req.getParameter("username");
            if (username != null) {
                facade.desbloquearUsuario(username);
            }
            resp.sendRedirect(req.getContextPath() + "/usuarios?desbloqueado=1");
            return;
        }

        req.setAttribute("listaUsuarios", facade.listarUsuarios());
        req.getRequestDispatcher("/usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!esAdministrador(req)) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?sinPermiso=1");
            return;
        }

        try {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String nombreCompleto = req.getParameter("nombreCompleto");
            String rol = req.getParameter("rol");

            if (esVacio(username) || esVacio(password) || esVacio(nombreCompleto) || esVacio(rol)) {
                req.setAttribute("mensaje", "Todos los campos son obligatorios.");
                req.setAttribute("listaUsuarios", facade.listarUsuarios());
                req.getRequestDispatcher("/usuarios.jsp").forward(req, resp);
                return;
            }

            if (password.length() < 6) {
                req.setAttribute("mensaje", "La contrasena debe tener al menos 6 caracteres.");
                req.setAttribute("listaUsuarios", facade.listarUsuarios());
                req.getRequestDispatcher("/usuarios.jsp").forward(req, resp);
                return;
            }

            facade.registrarUsuario(username.trim(), password, nombreCompleto.trim(), rol);
            resp.sendRedirect(req.getContextPath() + "/usuarios?registrado=1");

        } catch (IllegalStateException e) {
            req.setAttribute("mensaje", e.getMessage());
            req.setAttribute("listaUsuarios", facade.listarUsuarios());
            req.getRequestDispatcher("/usuarios.jsp").forward(req, resp);
        }
    }

    private boolean esAdministrador(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return false;
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.getRol() == Rol.ADMINISTRADOR;
    }

    private boolean esVacio(String s) {
        return s == null || s.isBlank();
    }
}
