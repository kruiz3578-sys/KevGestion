<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.kevgestion.model.Usuario" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Gestion de Usuarios</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<%@ include file="/WEB-INF/includes/header.jspf" %>

<div class="contenedor">

    <% if ("1".equals(request.getParameter("registrado"))) { %>
        <div class="alerta-ok">Usuario registrado correctamente.</div>
    <% } %>
    <% if ("1".equals(request.getParameter("desbloqueado"))) { %>
        <div class="alerta-ok">Usuario desbloqueado correctamente.</div>
    <% } %>
    <% if (request.getAttribute("mensaje") != null) { %>
        <div class="alerta-error"><%= request.getAttribute("mensaje") %></div>
    <% } %>

    <div class="panel">
        <h2>Registrar nuevo usuario del sistema</h2>
        <form action="${pageContext.request.contextPath}/usuarios" method="post" id="formNuevoUsuario">
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap:16px;">
                <div class="form-group">
                    <label>Usuario (username) *</label>
                    <input type="text" name="username" required>
                </div>
                <div class="form-group">
                    <label>Contrasena * (minimo 6 caracteres)</label>
                    <input type="password" name="password" minlength="6" required>
                </div>
                <div class="form-group">
                    <label>Nombre completo *</label>
                    <input type="text" name="nombreCompleto" required>
                </div>
                <div class="form-group">
                    <label>Rol *</label>
                    <select name="rol" required>
                        <option value="ADMINISTRADOR">Administrador</option>
                        <option value="MEDICO">Medico</option>
                        <option value="ASISTENTE" selected>Asistente</option>
                    </select>
                </div>
            </div>
            <button type="submit" class="btn-primario" style="margin-top:8px;">Registrar Usuario</button>
        </form>
    </div>

    <div class="panel">
        <h2>Usuarios del sistema</h2>
        <table class="tabla-datos">
            <tr><th>Usuario</th><th>Nombre completo</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr>
            <%
                List<Usuario> lista = (List<Usuario>) request.getAttribute("listaUsuarios");
                if (lista != null) {
                    for (Usuario u : lista) {
            %>
                <tr>
                    <td><%= u.getUsername() %></td>
                    <td><%= u.getNombreCompleto() %></td>
                    <td><%= u.getRol() %></td>
                    <td><%= u.isActivo() ? "Activo" : "Inactivo" %></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/usuarios?accion=desbloquear&username=<%= u.getUsername() %>"
                           style="color:#1a56a8; text-decoration:none;"
                           onclick="return confirm('¿Desbloquear al usuario <%= u.getUsername() %>?');">
                           Desbloquear
                        </a>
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
