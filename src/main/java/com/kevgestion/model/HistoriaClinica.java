package com.kevgestion.model;

import java.time.LocalDateTime;

/**
 * Representa una entrada de historia clinica de un paciente (RF04).
 * Este objeto se arma normalmente con HistoriaClinicaBuilder (patron Builder)
 * porque tiene muchos campos opcionales/relacionados (diagnostico, tratamiento).
 */
public class HistoriaClinica {

    private int idHistoria;
    private int idPaciente;
    private LocalDateTime fechaAtencion;
    private String motivoConsulta;
    private String medicoResponsable;
    private Diagnostico diagnostico;
    private Tratamiento tratamiento;
    private String observacionesGenerales;

    // Constructor vacio: lo usa el Builder para ir llenando el objeto
    public HistoriaClinica() {
    }

    public int getIdHistoria() {
        return idHistoria;
    }

    public void setIdHistoria(int idHistoria) {
        this.idHistoria = idHistoria;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public LocalDateTime getFechaAtencion() {
        return fechaAtencion;
    }

    public void setFechaAtencion(LocalDateTime fechaAtencion) {
        this.fechaAtencion = fechaAtencion;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getMedicoResponsable() {
        return medicoResponsable;
    }

    public void setMedicoResponsable(String medicoResponsable) {
        this.medicoResponsable = medicoResponsable;
    }

    public Diagnostico getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(Diagnostico diagnostico) {
        this.diagnostico = diagnostico;
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(Tratamiento tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getObservacionesGenerales() {
        return observacionesGenerales;
    }

    public void setObservacionesGenerales(String observacionesGenerales) {
        this.observacionesGenerales = observacionesGenerales;
    }
}
