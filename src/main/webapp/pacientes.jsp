<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.kevgestion.model.Paciente" %>
<%@ page import="com.kevgestion.model.HistoriaClinica" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Pacientes</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<%@ include file="/WEB-INF/includes/header.jspf" %>

<div class="contenedor">

    <% if ("1".equals(request.getParameter("registrado"))) { %>
        <div class="alerta-ok">Paciente registrado correctamente.</div>
    <% } %>
    <% if ("1".equals(request.getParameter("actualizado"))) { %>
        <div class="alerta-ok">Paciente actualizado correctamente.</div>
    <% } %>
    <% if ("1".equals(request.getParameter("eliminado"))) { %>
        <div class="alerta-ok">Paciente eliminado correctamente.</div>
    <% } %>
    <% if (request.getAttribute("mensaje") != null) { %>
        <div class="alerta-error"><%= request.getAttribute("mensaje") %></div>
    <% } %>

    <!-- Buscador por DNI -->
    <div class="panel">
        <h2>Buscar paciente por DNI</h2>
        <form action="${pageContext.request.contextPath}/pacientes" method="get" class="buscador-dni">
            <input type="text" name="dni" placeholder="Ingresa el DNI del paciente (8 digitos)" maxlength="8">
            <button type="submit" class="btn-accion">Buscar</button>
        </form>

        <%
            Paciente encontrado = (Paciente) request.getAttribute("pacienteEncontrado");
            if (encontrado != null) {
        %>
            <table class="tabla-datos" style="margin-bottom:16px;">
                <tr><th>DNI</th><th>Nombre completo</th><th>Fecha Nac.</th><th>Sexo</th><th>Telefono</th><th>Correo</th></tr>
                <tr>
                    <td><%= encontrado.getDni() %></td>
                    <td><%= encontrado.getNombreCompleto() %></td>
                    <td><%= encontrado.getFechaNacimiento() %></td>
                    <td><%= encontrado.getSexo() %></td>
                    <td><%= encontrado.getTelefono() != null ? encontrado.getTelefono() : "-" %></td>
                    <td><%= encontrado.getCorreo() != null ? encontrado.getCorreo() : "-" %></td>
                </tr>
            </table>

            <a href="${pageContext.request.contextPath}/historia-clinica?dni=<%= encontrado.getDni() %>" class="btn-accion" style="text-decoration:none; display:inline-block;">
                Ver / Registrar Historia Clinica
            </a>
            <a href="${pageContext.request.contextPath}/reporte-pdf?dni=<%= encontrado.getDni() %>" class="btn-accion" style="text-decoration:none; display:inline-block; background:#a8641a; margin-left:8px;">
                Descargar Reporte PDF
            </a>

            <%
                List<HistoriaClinica> historial = (List<HistoriaClinica>) request.getAttribute("historial");
                if (historial != null && !historial.isEmpty()) {
            %>
                <h2 style="margin-top:24px;">Historial clinico (<%= historial.size() %> registro(s))</h2>
                <% for (HistoriaClinica h : historial) { %>
                    <div class="historia-item">
                        <div class="fecha"><%= h.getFechaAtencion() %> &middot; Dr(a). <%= h.getMedicoResponsable() %></div>
                        <p><strong>Motivo de consulta:</strong> <%= h.getMotivoConsulta() %></p>
                        <% if (h.getDiagnostico() != null) { %>
                            <span class="badge badge-diagnostico">Diagnostico</span>
                            <p><%= h.getDiagnostico().getDescripcion() %> (<%= h.getDiagnostico().getCodigoCie10() %>)</p>
                        <% } %>
                        <% if (h.getTratamiento() != null) { %>
                            <span class="badge badge-tratamiento">Tratamiento</span>
                            <p><%= h.getTratamiento().getMedicamento() %> - <%= h.getTratamiento().getDosis() %>, <%= h.getTratamiento().getFrecuencia() %></p>
                        <% } %>
                    </div>
                <% } %>
            <% } else if (historial != null) { %>
                <p style="color:#7a8699;">Este paciente aun no tiene historias clinicas registradas.</p>
            <% } %>
        <% } %>
    </div>

    <!-- Edicion de paciente existente (RF02) -->
    <%
        Paciente pacienteEditar = (Paciente) request.getAttribute("pacienteEditar");
        if (pacienteEditar != null) {
    %>
    <div class="panel" style="border-left:5px solid #a8641a;">
        <h2>Editar paciente: <%= pacienteEditar.getNombreCompleto() %> (DNI: <%= pacienteEditar.getDni() %>)</h2>
        <form action="${pageContext.request.contextPath}/pacientes" method="post" id="formEditarPaciente">
            <input type="hidden" name="accion" value="actualizar">
            <input type="hidden" name="idPaciente" value="<%= pacienteEditar.getIdPaciente() %>">
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap:16px;">
                <div class="form-group">
                    <label>DNI (no editable)</label>
                    <input type="text" value="<%= pacienteEditar.getDni() %>" disabled>
                </div>
                <div class="form-group">
                    <label>Sexo *</label>
                    <select name="sexo" required>
                        <option value="M" <%= "M".equals(pacienteEditar.getSexo()) ? "selected" : "" %>>Masculino</option>
                        <option value="F" <%= "F".equals(pacienteEditar.getSexo()) ? "selected" : "" %>>Femenino</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Nombres *</label>
                    <input type="text" name="nombres" value="<%= pacienteEditar.getNombres() %>" required>
                </div>
                <div class="form-group">
                    <label>Apellidos *</label>
                    <input type="text" name="apellidos" value="<%= pacienteEditar.getApellidos() %>" required>
                </div>
                <div class="form-group">
                    <label>Fecha de nacimiento *</label>
                    <input type="date" name="fechaNacimiento" value="<%= pacienteEditar.getFechaNacimiento() %>" required>
                </div>
                <div class="form-group">
                    <label>Telefono</label>
                    <input type="text" name="telefono" value="<%= pacienteEditar.getTelefono() != null ? pacienteEditar.getTelefono() : "" %>">
                </div>
                <div class="form-group" style="grid-column: span 2;">
                    <label>Direccion</label>
                    <input type="text" name="direccion" value="<%= pacienteEditar.getDireccion() != null ? pacienteEditar.getDireccion() : "" %>">
                </div>
                <div class="form-group" style="grid-column: span 2;">
                    <label>Correo</label>
                    <input type="email" name="correo" value="<%= pacienteEditar.getCorreo() != null ? pacienteEditar.getCorreo() : "" %>">
                </div>
            </div>
            <button type="submit" class="btn-primario" style="margin-top:8px;">Guardar Cambios</button>
            <a href="${pageContext.request.contextPath}/pacientes" class="btn-accion" style="background:#7a8699; text-decoration:none; display:inline-block; margin-left:8px;">Cancelar</a>
        </form>
    </div>
    <% } %>

    <!-- Registro de nuevo paciente -->
    <div class="panel">
        <h2>Registrar nuevo paciente</h2>
        <form action="${pageContext.request.contextPath}/pacientes" method="post" id="formNuevoPaciente">
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap:16px;">
                <div class="form-group">
                    <label>DNI *</label>
                    <input type="text" name="dni" maxlength="8" pattern="\d{8}" required>
                </div>
                <div class="form-group">
                    <label>Sexo *</label>
                    <select name="sexo" required>
                        <option value="">Seleccione</option>
                        <option value="M">Masculino</option>
                        <option value="F">Femenino</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Nombres *</label>
                    <input type="text" name="nombres" required>
                </div>
                <div class="form-group">
                    <label>Apellidos *</label>
                    <input type="text" name="apellidos" required>
                </div>
                <div class="form-group">
                    <label>Fecha de nacimiento *</label>
                    <input type="date" name="fechaNacimiento" required>
                </div>
                <div class="form-group">
                    <label>Telefono</label>
                    <input type="text" name="telefono">
                </div>
                <div class="form-group" style="grid-column: span 2;">
                    <label>Direccion</label>
                    <input type="text" name="direccion">
                </div>
                <div class="form-group" style="grid-column: span 2;">
                    <label>Correo</label>
                    <input type="email" name="correo">
                </div>
            </div>
            <button type="submit" class="btn-primario" style="margin-top:8px;">Registrar Paciente</button>
        </form>
    </div>

    <!-- Listado general -->
    <div class="panel">
        <h2>Pacientes registrados</h2>
        <table class="tabla-datos">
            <tr><th>DNI</th><th>Nombre completo</th><th>Fecha Nac.</th><th>Sexo</th><th>Telefono</th><th>Acciones</th></tr>
            <%
                List<Paciente> lista = (List<Paciente>) request.getAttribute("listaPacientes");
                if (lista != null) {
                    for (Paciente p : lista) {
            %>
                <tr>
                    <td><%= p.getDni() %></td>
                    <td><%= p.getNombreCompleto() %></td>
                    <td><%= p.getFechaNacimiento() %></td>
                    <td><%= p.getSexo() %></td>
                    <td><%= p.getTelefono() != null ? p.getTelefono() : "-" %></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/pacientes?accion=editar&id=<%= p.getIdPaciente() %>" style="color:#1a56a8; text-decoration:none; margin-right:10px;">Editar</a>
                        <a href="${pageContext.request.contextPath}/pacientes?accion=eliminar&id=<%= p.getIdPaciente() %>"
                           style="color:#c0392b; text-decoration:none;"
                           onclick="return confirm('¿Seguro que deseas eliminar a <%= p.getNombreCompleto() %>?');">Eliminar</a>
                    </td>
                </tr>
            <%
                    }
                }
            %>
        </table>
    </div>

</div>

<footer class="pie">&copy; 2026 KevGestion</footer>

<script src="${pageContext.request.contextPath}/js/validaciones.js"></script>

</body>
</html>
