package persistencia;

import java.util.List;
import objetosDTO.*;

/**
 * Contrato de PersistenciaEventosRegistrados.
 * @author Andre
 */
public interface IPersistenciaEventosRegistrados {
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
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    List<String> consultarEspecialidadesRequeridas(int idEvento);

    /**
     * Consulta el personal de la especialidad indicada.
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    List<DTOPersonal> consultarPersonalPorEspecialidad(String especialidad);

    /**
     * Consulta las asignaciones confirmadas del personal indicado.
     * @param idsPersonal identificadores del personal
     * @return resultado de la operación
     */
    List<DTOAsignacionPersonal> consultarAsignacionesPorPersonal(List<Integer> idsPersonal);

    /**
     * Registra las asignaciones del evento y devuelve las guardadas.
     * @param idEvento identificador del evento
     * @param asignaciones asignaciones a registrar
     * @return resultado de la operación
     */
    List<DTOAsignacionPersonal> registrarAsignacion(int idEvento, List<DTOAsignacionPersonal> asignaciones);
}
