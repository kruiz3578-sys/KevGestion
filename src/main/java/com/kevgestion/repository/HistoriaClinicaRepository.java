package com.kevgestion.repository;

import com.kevgestion.model.HistoriaClinica;
import java.util.List;

public interface HistoriaClinicaRepository {

    boolean registrar(HistoriaClinica historia);

    List<HistoriaClinica> buscarPorIdPaciente(int idPaciente);

    HistoriaClinica buscarPorId(int idHistoria);

    int contarHistoriasRegistradas();

    int contarHistoriasHoy();

    /** Devuelve, en orden, la cantidad de atenciones de los ultimos 7 dias (hoy incluido). */
    java.util.LinkedHashMap<String, Integer> contarUltimos7Dias();
}
