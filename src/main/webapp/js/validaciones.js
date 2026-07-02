/* ============================================================
   KevGestion - Validaciones de formularios (lado cliente)
   Estas validaciones son un COMPLEMENTO visual/UX.
   La validacion real y obligatoria siempre se hace en el servidor
   (Servlets), ya que el frontend puede ser burlado.
   ============================================================ */

document.addEventListener("DOMContentLoaded", function () {

    // ---------- Validar DNI (8 digitos numericos) en cualquier input name="dni" ----------
    document.querySelectorAll('input[name="dni"]').forEach(function (input) {
        input.addEventListener("input", function () {
            this.value = this.value.replace(/\D/g, "").slice(0, 8);
            marcarValidez(this, /^\d{8}$/.test(this.value));
        });
    });

    // ---------- Validar telefono (solo numeros, hasta 9 digitos) ----------
    document.querySelectorAll('input[name="telefono"]').forEach(function (input) {
        input.addEventListener("input", function () {
            this.value = this.value.replace(/\D/g, "").slice(0, 9);
        });
    });

    // ---------- Validar correo con formato basico ----------
    document.querySelectorAll('input[name="correo"]').forEach(function (input) {
        input.addEventListener("blur", function () {
            if (this.value.trim() === "") return; // el correo es opcional
            const patron = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            marcarValidez(this, patron.test(this.value));
        });
    });

    // ---------- No permitir fechas de nacimiento futuras ----------
    document.querySelectorAll('input[name="fechaNacimiento"]').forEach(function (input) {
        const hoy = new Date().toISOString().split("T")[0];
        input.setAttribute("max", hoy);
    });

    // ---------- Validacion general al enviar el formulario de registro/edicion de paciente ----------
    const formNuevoPaciente = document.getElementById("formNuevoPaciente");
    if (formNuevoPaciente) {
        formNuevoPaciente.addEventListener("submit", function (e) {
            const dni = formNuevoPaciente.querySelector('input[name="dni"]');
            if (dni && !/^\d{8}$/.test(dni.value)) {
                e.preventDefault();
                alert("El DNI debe tener exactamente 8 digitos numericos.");
                dni.focus();
            }
        });
    }

    // ---------- Confirmacion antes de guardar una historia clinica ----------
    const formHistoria = document.querySelector('form[action*="historia-clinica"]');
    if (formHistoria && formHistoria.method.toLowerCase() === "post") {
        formHistoria.addEventListener("submit", function (e) {
            const motivo = formHistoria.querySelector('textarea[name="motivoConsulta"]');
            if (motivo && motivo.value.trim().length < 5) {
                e.preventDefault();
                alert("Describe el motivo de consulta con al menos 5 caracteres.");
                motivo.focus();
            }
        });
    }

    function marcarValidez(input, esValido) {
        input.style.borderColor = esValido ? "#2fa84f" : "#c0392b";
    }
});
