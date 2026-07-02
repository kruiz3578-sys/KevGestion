<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Cuenta Bloqueada</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<div class="login-wrapper">
    <div class="login-card" style="border-top: 5px solid #c0392b;">
        <div class="logo-circle-lg" style="background:#c0392b;">&#128274;</div>
        <h1 style="color:#c0392b;">Cuenta Bloqueada</h1>
        <p class="subtitulo">
            Se superaron los 3 intentos permitidos de inicio de sesion.<br>
            Por seguridad, tu cuenta ha sido bloqueada.
        </p>
        <p style="font-size:0.85rem; color:#7a8699; margin-bottom:20px;">
            Comunicate con el administrador del sistema para restablecer tu acceso.
        </p>
        <a href="${pageContext.request.contextPath}/login.jsp" class="btn-primario"
           style="display:block; text-decoration:none; box-sizing:border-box;">
           Volver al inicio de sesion
        </a>
    </div>
</div>

</body>
</html>
