package com.kevgestion.facade;

import com.kevgestion.dao.HistoriaClinicaDAO;
import com.kevgestion.dao.PacienteDAO;
import com.kevgestion.dao.UsuarioDAO;
import com.kevgestion.model.HistoriaClinica;
import com.kevgestion.model.Paciente;
import com.kevgestion.model.Usuario;
import com.kevgestion.util.PasswordUtil;

import java.util.List;

/**
 * GestionClinicaFacade - Patron FACADE
 *
 * Esta clase es el UNICO punto de entrada que usan los Servlets para
 * hablar con la logica de negocio. Por dentro coordina varios DAOs
 * (Usuario, Paciente, HistoriaClinica), pero el Servlet no necesita
 * saber nada de eso: solo llama metodos simples como login(), etc.
 *
 * Ventaja: si cambia la logica interna (por ejemplo, se agrega
 * notificacion por correo al registrar un paciente), solo se toca
 * esta clase.
 */
public class GestionClinicaFacade {

    private static final int MAX_INTENTOS = 3;

    private final UsuarioDAO usuarioDAO;
    private final PacienteDAO pacienteDAO;
    private final HistoriaClinicaDAO historiaDAO;

    public GestionClinicaFacade() {
        this.usuarioDAO = new UsuarioDAO();
        this.pacienteDAO = new PacienteDAO();
        this.historiaDAO = new HistoriaClinicaDAO();
    }

    // ---------------------------------------------------------------
    //  LOGIN con control de 3 intentos (RNF03 / requerimiento del login)
    // ---------------------------------------------------------------

    /**
     * Resultado posible del intento de login.
     */
    public enum ResultadoLogin {
        EXITO,
        CREDENCIALES_INVALIDAS,
        USUARIO_BLOQUEADO,
        USUARIO_NO_EXISTE
    }

    public static class RespuestaLogin {
        public ResultadoLogin resultado;
        public Usuario usuario;
        public int intentosRestantes;

        public RespuestaLogin(ResultadoLogin resultado, Usuario usuario, int intentosRestantes) {
            this.resultado = resultado;
            this.usuario = usuario;
            this.intentosRestantes = intentosRestantes;
        }
    }

    public RespuestaLogin login(String username, String passwordPlano) {
        Usuario usuario = usuarioDAO.buscarPorUsername(username);

        if (usuario == null) {
            return new RespuestaLogin(ResultadoLogin.USUARIO_NO_EXISTE, null, 0);
        }

        if (usuarioDAO.estaBloqueado(username)) {
            return new RespuestaLogin(ResultadoLogin.USUARIO_BLOQUEADO, null, 0);
        }

        boolean claveCorrecta = PasswordUtil.verificar(passwordPlano, usuario.getPasswordHash());

        if (claveCorrecta) {
            usuarioDAO.resetearIntentos(username);
            return new RespuestaLogin(ResultadoLogin.EXITO, usuario, MAX_INTENTOS);
        }

        // Clave incorrecta: aumenta el contador de intentos fallidos
        int intentosActuales = usuarioDAO.obtenerIntentosFallidos(username) + 1;
        usuarioDAO.actualizarIntentosFallidos(username, intentosActuales);

        if (intentosActuales >= MAX_INTENTOS) {
            usuarioDAO.bloquearUsuario(username);
            return new RespuestaLogin(ResultadoLogin.USUARIO_BLOQUEADO, null, 0);
        }

        int restantes = MAX_INTENTOS - intentosActuales;
        return new RespuestaLogin(ResultadoLogin.CREDENCIALES_INVALIDAS, null, restantes);
    }

    // ---------------------------------------------------------------
    //  PACIENTES
    // ---------------------------------------------------------------

    public boolean registrarPaciente(Paciente paciente) {
        if (pacienteDAO.buscarPorDni(paciente.getDni()) != null) {
            throw new IllegalStateException("Ya existe un paciente registrado con ese DNI.");
        }
        return pacienteDAO.registrar(paciente);
    }

    public boolean actualizarPaciente(Paciente paciente) {
        return pacienteDAO.actualizar(paciente);
    }

    public boolean eliminarPaciente(int idPaciente) {
        return pacienteDAO.eliminarLogico(idPaciente);
    }

    public Paciente buscarPacientePorDni(String dni) {
        return pacienteDAO.buscarPorDni(dni);
    }

    public Paciente buscarPacientePorId(int idPaciente) {
        return pacienteDAO.buscarPorId(idPaciente);
    }

    public List<Paciente> listarPacientes() {
        return pacienteDAO.listarTodos();
    }

    // ---------------------------------------------------------------
    //  HISTORIAS CLINICAS
    // ---------------------------------------------------------------

    public boolean registrarHistoriaClinica(HistoriaClinica historia) {
        return historiaDAO.registrar(historia);
    }

    public List<HistoriaClinica> obtenerHistorialDePaciente(int idPaciente) {
        return historiaDAO.buscarPorIdPaciente(idPaciente);
    }

    /**
     * Atajo muy usado: buscar directamente el historial completo a
     * partir del DNI del paciente (como pide el requerimiento principal).
     */
    public List<HistoriaClinica> obtenerHistorialPorDni(String dni) {
        Paciente paciente = pacienteDAO.buscarPorDni(dni);
        if (paciente == null) {
            return List.of();
        }
        return historiaDAO.buscarPorIdPaciente(paciente.getIdPaciente());
    }

    // ---------------------------------------------------------------
    //  DASHBOARD
    // ---------------------------------------------------------------

    public int totalPacientesActivos() {
        return pacienteDAO.contarPacientesActivos();
    }

    public int totalHistoriasRegistradas() {
        return historiaDAO.contarHistoriasRegistradas();
    }

    public int totalHistoriasHoy() {
        return historiaDAO.contarHistoriasHoy();
    }

    public java.util.Map<String, Integer> pacientesPorSexo() {
        return pacienteDAO.contarPorSexo();
    }

    public java.util.LinkedHashMap<String, Integer> atencionesUltimos7Dias() {
        return historiaDAO.contarUltimos7Dias();
    }

    // ---------------------------------------------------------------
    //  USUARIOS (gestion de accesos, solo ADMINISTRADOR)
    // ---------------------------------------------------------------

    public boolean registrarUsuario(String username, String passwordPlano, String nombreCompleto, String rolTexto) {
        if (usuarioDAO.existeUsername(username)) {
            throw new IllegalStateException("Ya existe un usuario con ese nombre de usuario.");
        }
        Usuario nuevoUsuario = com.kevgestion.factory.UsuarioFactory.crearUsuario(
                username, passwordPlano, nombreCompleto, rolTexto);
        return usuarioDAO.registrar(nuevoUsuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }

    public boolean desbloquearUsuario(String username) {
        return usuarioDAO.desbloquear(username);
    }
}
