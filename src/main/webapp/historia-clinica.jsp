<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.kevgestion.model.Paciente" %>
<%@ page import="com.kevgestion.model.HistoriaClinica" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Historia Clinica</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<%@ include file="/WEB-INF/includes/header.jspf" %>

<div class="contenedor">

    <% if ("1".equals(request.getParameter("registrado"))) { %>
        <div class="alerta-ok">Historia clinica registrada correctamente.</div>
    <% } %>
    <% if (request.getAttribute("mensaje") != null) { %>
        <div class="alerta-error"><%= request.getAttribute("mensaje") %></div>
    <% } %>

    <div class="panel">
        <h2>Buscar paciente por DNI</h2>
        <form action="${pageContext.request.contextPath}/historia-clinica" method="get" class="buscador-dni">
            <input type="text" name="dni" placeholder="Ingresa el DNI del paciente (8 digitos)" maxlength="8"
                   value="<%= request.getParameter("dni") != null ? request.getParameter("dni") : "" %>">
            <button type="submit" class="btn-accion">Buscar</button>
        </form>
    </div>

    <%
        Paciente paciente = (Paciente) request.getAttribute("paciente");
        if (paciente != null) {
    %>
        <div class="panel">
            <h2>Registrar nueva atencion para: <%= paciente.getNombreCompleto() %> (DNI: <%= paciente.getDni() %>)</h2>
            <a href="${pageContext.request.contextPath}/reporte-pdf?dni=<%= paciente.getDni() %>" class="btn-accion" style="text-decoration:none; display:inline-block; background:#a8641a; margin-bottom:16px;">
                Descargar Reporte PDF del historial
            </a>

            <form action="${pageContext.request.contextPath}/historia-clinica" method="post">
                <input type="hidden" name="dni" value="<%= paciente.getDni() %>">

                <div class="form-group">
                    <label>Motivo de consulta *</label>
                    <textarea name="motivoConsulta" rows="2" required></textarea>
                </div>

                <h3 style="color:#a8641a; font-size:0.95rem;">Diagnostico (opcional)</h3>
                <div style="display:grid; grid-template-columns: 1fr 2fr; gap:16px;">
                    <div class="form-group">
                        <label>Codigo CIE-10</label>
                        <input type="text" name="diagnosticoCodigo" placeholder="Ej: J06.9">
                    </div>
                    <div class="form-group">
                        <label>Descripcion</label>
                        <input type="text" name="diagnosticoDescripcion" placeholder="Ej: Infeccion respiratoria aguda">
                    </div>
                </div>
                <div class="form-group">
                    <label>Observaciones del diagnostico</label>
                    <input type="text" name="diagnosticoObservaciones">
                </div>

                <h3 style="color:#1a6fa8; font-size:0.95rem;">Tratamiento (opcional)</h3>
                <div style="display:grid; grid-template-columns: 1fr 1fr 1fr; gap:16px;">
                    <div class="form-group">
                        <label>Medicamento</label>
                        <input type="text" name="medicamento">
                    </div>
                    <div class="form-group">
                        <label>Dosis</label>
                        <input type="text" name="dosis" placeholder="Ej: 500mg">
                    </div>
                    <div class="form-group">
                        <label>Frecuencia</label>
                        <input type="text" name="frecuencia" placeholder="Ej: cada 8 horas">
                    </div>
                    <div class="form-group">
                        <label>Duracion</label>
                        <input type="text" name="duracion" placeholder="Ej: 7 dias">
                    </div>
                    <div class="form-group" style="grid-column: span 2;">
                        <label>Indicaciones</label>
                        <input type="text" name="indicaciones">
                    </div>
                </div>

                <div class="form-group">
                    <label>Observaciones generales</label>
                    <textarea name="observacionesGenerales" rows="2"></textarea>
                </div>

                <button type="submit" class="btn-primario">Guardar Historia Clinica</button>
            </form>
        </div>

        <div class="panel">
            <h2>Historial clinico completo</h2>
            <%
                List<HistoriaClinica> historial = (List<HistoriaClinica>) request.getAttribute("historial");
                if (historial != null && !historial.isEmpty()) {
                    for (HistoriaClinica h : historial) {
            %>
                <div class="historia-item">
                    <div class="fecha"><%= h.getFechaAtencion() %> &middot; Dr(a). <%= h.getMedicoResponsable() %></div>
                    <p><strong>Motivo de consulta:</strong> <%= h.getMotivoConsulta() %></p>
                    <% if (h.getDiagnostico() != null) { %>
                        <span class="badge badge-diagnostico">Diagnostico</span>
                        <p><%= h.getDiagnostico().getDescripcion() %> (<%= h.getDiagnostico().getCodigoCie10() %>)
                        <% if (h.getDiagnostico().getObservaciones() != null) { %> - <%= h.getDiagnostico().getObservaciones() %><% } %></p>
                    <% } %>
                    <% if (h.getTratamiento() != null) { %>
                        <span class="badge badge-tratamiento">Tratamiento</span>
                        <p><%= h.getTratamiento().getMedicamento() %> - <%= h.getTratamiento().getDosis() %>,
                           <%= h.getTratamiento().getFrecuencia() %>, <%= h.getTratamiento().getDuracion() %></p>
                    <% } %>
                    <% if (h.getObservacionesGenerales() != null && !h.getObservacionesGenerales().isBlank()) { %>
                        <p style="color:#7a8699; font-size:0.85rem;"><em><%= h.getObservacionesGenerales() %></em></p>
                    <% } %>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color:#7a8699;">Este paciente aun no tiene historias clinicas registradas.</p>
            <% } %>
        </div>
    <% } %>

</div>

<footer class="pie">&copy; 2026 KevGestion</footer>

<script src="${pageContext.request.contextPath}/js/validaciones.js"></script>

</body>
</html>
