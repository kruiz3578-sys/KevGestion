package com.kevgestion.servlet;

import com.google.gson.Gson;
import com.kevgestion.facade.GestionClinicaFacade;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * DashboardServlet - pantalla principal despues del login.
 * Muestra indicadores generales (RF: dashboards) y los datos listos
 * en JSON para que Chart.js dibuje los graficos en el navegador.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("totalPacientes", facade.totalPacientesActivos());
        req.setAttribute("totalHistorias", facade.totalHistoriasRegistradas());
        req.setAttribute("historiasHoy", facade.totalHistoriasHoy());

        // Datos ya convertidos a JSON para que el JSP los inyecte directo en el <script>
        req.setAttribute("jsonAtenciones7Dias", gson.toJson(facade.atencionesUltimos7Dias()));
        req.setAttribute("jsonPacientesPorSexo", gson.toJson(facade.pacientesPorSexo()));

        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}
