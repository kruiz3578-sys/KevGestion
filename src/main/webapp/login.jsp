<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Iniciar Sesion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<div class="login-wrapper">
    <div class="login-card">
        <div class="logo-circle-lg">KG</div>
        <h1>KevGestion</h1>
        <p class="subtitulo">Sistema de Gestion de Historias Clinicas</p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alerta-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <% if ("1".equals(request.getParameter("expirado"))) { %>
            <div class="alerta-error">Tu sesion expiro o no has iniciado sesion. Vuelve a ingresar.</div>
        <% } %>

        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="form-group">
                <label for="username">Usuario</label>
                <input type="text" id="username" name="username" placeholder="Ingresa tu usuario" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Contrasena</label>
                <input type="password" id="password" name="password" placeholder="Ingresa tu contrasena" required>
            </div>
            <button type="submit" class="btn-primario">Iniciar Sesion</button>
        </form>
    </div>
</div>

</body>
</html>
