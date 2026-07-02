package com.kevgestion.builder;

import com.kevgestion.model.Diagnostico;
import com.kevgestion.model.HistoriaClinica;
import com.kevgestion.model.Tratamiento;

import java.time.LocalDateTime;

/**
 * HistoriaClinicaBuilder - Patron BUILDER
 *
 * Una historia clinica tiene muchos campos (paciente, diagnostico,
 * tratamiento, observaciones...). En vez de un constructor gigante con
 * 8-10 parametros, se arma "paso a paso" con metodos encadenados y al
 * final se llama a build().
 *
 * Uso desde un Servlet:
 *
 *   HistoriaClinica historia = new HistoriaClinicaBuilder()
 *           .paraPaciente(idPaciente)
 *           .conFecha(LocalDateTime.now())
 *           .conMotivoConsulta("Dolor abdominal")
 *           .conMedicoResponsable("Dr. Perez")
 *           .conDiagnostico(diagnostico)
 *           .conTratamiento(tratamiento)
 *           .conObservaciones("Paciente estable")
 *           .build();
 */
public class HistoriaClinicaBuilder {

    private final HistoriaClinica historia;

    public HistoriaClinicaBuilder() {
        this.historia = new HistoriaClinica();
    }

    public HistoriaClinicaBuilder paraPaciente(int idPaciente) {
        historia.setIdPaciente(idPaciente);
        return this;
    }

    public HistoriaClinicaBuilder conFecha(LocalDateTime fecha) {
        historia.setFechaAtencion(fecha);
        return this;
    }

    public HistoriaClinicaBuilder conMotivoConsulta(String motivo) {
        historia.setMotivoConsulta(motivo);
        return this;
    }

    public HistoriaClinicaBuilder conMedicoResponsable(String medico) {
        historia.setMedicoResponsable(medico);
        return this;
    }

    public HistoriaClinicaBuilder conDiagnostico(Diagnostico diagnostico) {
        historia.setDiagnostico(diagnostico);
        return this;
    }

    public HistoriaClinicaBuilder conTratamiento(Tratamiento tratamiento) {
        historia.setTratamiento(tratamiento);
        return this;
    }

    public HistoriaClinicaBuilder conObservaciones(String observaciones) {
        historia.setObservacionesGenerales(observaciones);
        return this;
    }

    /**
     * Valida lo minimo necesario y devuelve el objeto ya armado.
     */
    public HistoriaClinica build() {
        if (historia.getIdPaciente() <= 0) {
            throw new IllegalStateException("La historia clinica debe estar asociada a un paciente valido.");
        }
        if (historia.getFechaAtencion() == null) {
            historia.setFechaAtencion(LocalDateTime.now());
        }
        if (historia.getMotivoConsulta() == null || historia.getMotivoConsulta().isBlank()) {
            throw new IllegalStateException("El motivo de consulta es obligatorio (RF06).");
        }
        return historia;
    }
}
