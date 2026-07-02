package com.kevgestion.repository;

import com.kevgestion.model.Paciente;
import java.util.List;

public interface PacienteRepository {

    boolean registrar(Paciente paciente);

    boolean actualizar(Paciente paciente);

    boolean eliminarLogico(int idPaciente);

    Paciente buscarPorDni(String dni);

    Paciente buscarPorId(int idPaciente);

    List<Paciente> listarTodos();

    int contarPacientesActivos();

    /** Devuelve un mapa "M"/"F" -> cantidad, para el grafico de sexo del dashboard. */
    java.util.Map<String, Integer> contarPorSexo();
}
