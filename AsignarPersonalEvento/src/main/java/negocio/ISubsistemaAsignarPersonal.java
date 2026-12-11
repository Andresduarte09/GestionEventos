package negocio;

import java.util.List;
import objetosDTO.*;

/**
 * Contrato de SubsistemaAsignarPersonal.
 * @author Andre
 */
public interface ISubsistemaAsignarPersonal {
    /**
     * Consulta los eventos registrados.
     * @return resultado de la operación
     */
    List<DTOEvento> consultarEventos();

    /**
     * Consulta un evento por su identificador.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    DTOEvento consultarEvento(int idEvento);

    /**
     * Consulta personal sin conflictos de horario.
     * @param idEvento identificador del evento
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    List<DTOPersonal> consultarPersonalDisponible(int idEvento, String especialidad);

    /**
     * Comprueba si se cubren todas las especialidades y cantidades.
     * @param idEvento identificador del evento
     * @param personalSeleccionado personal elegido
     * @return resultado de la operación
     */
    boolean validarCobertura(int idEvento, List<DTOPersonal> personalSeleccionado);

    /**
     * Guarda la selección confirmada del evento.
     * @param idEvento identificador del evento
     * @param asignaciones asignaciones a registrar
     * @return resultado de la operación
     */
    List<DTOAsignacionPersonal> guardarAsignacion(int idEvento, List<DTOAsignacionPersonal> asignaciones);

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    List<String> consultarEspecialidadesRequeridas(int idEvento);
}
