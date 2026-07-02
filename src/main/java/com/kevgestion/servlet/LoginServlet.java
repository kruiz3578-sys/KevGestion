package com.kevgestion.servlet;

import com.kevgestion.facade.GestionClinicaFacade;
import com.kevgestion.facade.GestionClinicaFacade.RespuestaLogin;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * LoginServlet - controla el inicio de sesion.
 * Regla del proyecto: al tercer intento fallido, la cuenta se bloquea
 * y se muestra una pantalla de bloqueo (RF05).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Debes ingresar usuario y contrasena.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        RespuestaLogin respuesta = facade.login(username.trim(), password);

        switch (respuesta.resultado) {

            case EXITO -> {
                HttpSession session = req.getSession(true);
                session.setAttribute("usuario", respuesta.usuario);
                session.setMaxInactiveInterval(30 * 60); // 30 minutos
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }

            case CREDENCIALES_INVALIDAS -> {
                req.setAttribute("error", "Usuario o contrasena incorrectos. Intentos restantes: "
                        + respuesta.intentosRestantes);
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }

            case USUARIO_BLOQUEADO -> {
                req.getRequestDispatcher("/error/bloqueado.jsp").forward(req, resp);
            }

            case USUARIO_NO_EXISTE -> {
                req.setAttribute("error", "El usuario ingresado no existe.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        }
    }
}
