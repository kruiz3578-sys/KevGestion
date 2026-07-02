package com.kevgestion.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * AuthFilter - intercepta TODAS las peticiones a paginas privadas
 * (dashboard, pacientes, historia-clinica) y verifica que exista una
 * sesion de usuario activa. Si no la hay, redirige al login.
 */
@WebFilter(urlPatterns = {"/dashboard", "/pacientes", "/historia-clinica", "/usuarios", "/reporte-pdf"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        boolean logueado = (session != null && session.getAttribute("usuario") != null);

        if (logueado) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/login.jsp?expirado=1");
        }
    }
}
