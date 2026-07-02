package com.kevgestion.model;

public class Diagnostico {

    private int idDiagnostico;
    private String codigoCie10;   // codigo internacional de la enfermedad
    private String descripcion;
    private String observaciones;

    public Diagnostico() {
    }

    public Diagnostico(int idDiagnostico, String codigoCie10, String descripcion, String observaciones) {
        this.idDiagnostico = idDiagnostico;
        this.codigoCie10 = codigoCie10;
        this.descripcion = descripcion;
        this.observaciones = observaciones;
    }

    public int getIdDiagnostico() {
        return idDiagnostico;
    }

    public void setIdDiagnostico(int idDiagnostico) {
        this.idDiagnostico = idDiagnostico;
    }

    public String getCodigoCie10() {
        return codigoCie10;
    }

    public void setCodigoCie10(String codigoCie10) {
        this.codigoCie10 = codigoCie10;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
