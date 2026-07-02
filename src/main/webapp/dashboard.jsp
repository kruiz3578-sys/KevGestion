<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>KevGestion - Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

<%@ include file="/WEB-INF/includes/header.jspf" %>

<div class="contenedor">

    <% if ("1".equals(request.getParameter("sinPermiso"))) { %>
        <div class="alerta-error">No tienes permisos suficientes para acceder a esa seccion. Solo el rol ADMINISTRADOR puede gestionar usuarios.</div>
    <% } %>

    <div class="dashboard-grid">
        <div class="card-metrica">
            <div class="valor">${totalPacientes}</div>
            <div class="etiqueta">Pacientes registrados (activos)</div>
        </div>
        <div class="card-metrica" style="border-left-color:#2fa84f;">
            <div class="valor">${totalHistorias}</div>
            <div class="etiqueta">Historias clinicas totales</div>
        </div>
        <div class="card-metrica" style="border-left-color:#a8641a;">
            <div class="valor">${historiasHoy}</div>
            <div class="etiqueta">Atenciones registradas hoy</div>
        </div>
    </div>

    <div class="panel">
        <h2>Bienvenido a KevGestion</h2>
        <p>
            Desde este panel puedes registrar nuevos pacientes, consultar su historial
            clinico completo mediante su numero de DNI, y registrar nuevas atenciones
            (diagnostico y tratamiento) para cada paciente.
        </p>
        <p>
            Usa el menu superior para navegar entre <strong>Pacientes</strong> e
            <strong>Historias Clinicas</strong>.
        </p>
    </div>

    <div class="dashboard-grid" style="grid-template-columns: 2fr 1fr;">
        <div class="panel">
            <h2>Atenciones registradas (ultimos 7 dias)</h2>
            <canvas id="graficoAtenciones" height="110"></canvas>
        </div>
        <div class="panel">
            <h2>Pacientes por sexo</h2>
            <canvas id="graficoSexo" height="110"></canvas>
        </div>
    </div>

</div>

<footer class="pie">
    &copy; 2026 KevGestion &middot; Sistema de Gestion de Historias Clinicas
</footer>

<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>
<script>
    const datosAtenciones = ${jsonAtenciones7Dias};
    const datosSexo = ${jsonPacientesPorSexo};

    new Chart(document.getElementById('graficoAtenciones'), {
        type: 'line',
        data: {
            labels: Object.keys(datosAtenciones),
            datasets: [{
                label: 'Atenciones',
                data: Object.values(datosAtenciones),
                borderColor: '#1a56a8',
                backgroundColor: 'rgba(26, 86, 168, 0.15)',
                fill: true,
                tension: 0.3
            }]
        },
        options: {
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } }
        }
    });

    new Chart(document.getElementById('graficoSexo'), {
        type: 'doughnut',
        data: {
            labels: ['Masculino', 'Femenino'],
            datasets: [{
                data: [datosSexo['M'] || 0, datosSexo['F'] || 0],
                backgroundColor: ['#1a56a8', '#e07a9a']
            }]
        },
        options: {
            plugins: { legend: { position: 'bottom' } }
        }
    });
</script>

</body>
</html>
