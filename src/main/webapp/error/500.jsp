<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>KevGestion - Error interno</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css"></head>
<body>
<div class="login-wrapper">
    <div class="login-card">
        <h1 style="color:#c0392b;">Ocurrio un error</h1>
        <p class="subtitulo">Hubo un problema al procesar tu solicitud. Intenta nuevamente o contacta al administrador.</p>
        <a href="${pageContext.request.contextPath}/login.jsp" class="btn-primario" style="display:block; text-decoration:none;">Volver al inicio</a>
    </div>
</div>
</body>
</html>
