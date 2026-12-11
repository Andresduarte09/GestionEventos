package coordinadorAplicacion;

import java.util.List;
import objetosDTO.*;
import negocio.*;

/**
 * Delega las operaciones del caso de uso.
 * @author Andre
 */
public class coordinadorAplicacion {
    private final ISubsistemaAsignarPersonal subsistema = new FachadaAsignarPersonal();

    /**
     * Consulta los eventos registrados.
     * @return resultado de la operación
     */
    public List<DTOEvento> consultarEventos() {
        return subsistema.consultarEventos();
    }

    /**
     * Consulta un evento por su identificador.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    public DTOEvento consultarEvento(int idEvento) {
        return subsistema.consultarEvento(idEvento);
    }

    /**
     * Consulta personal sin conflictos de horario.
     * @param idEvento identificador del evento
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    public List<DTOPersonal> consultarPersonalDisponible(int idEvento, String especialidad) {
        return subsistema.consultarPersonalDisponible(idEvento, especialidad);
    }

    /**
     * Comprueba si se cubren todas las especialidades y cantidades.
     * @param idEvento identificador del evento
     * @param personalSeleccionado personal elegido
     * @return resultado de la operación
     */
    public boolean validarCobertura(int idEvento, List<DTOPersonal> personalSeleccionado) {
        return subsistema.validarCobertura(idEvento, personalSeleccionado);
    }

    /**
     * Guarda la selección confirmada del evento.
     * @param idEvento identificador del evento
     * @param asignaciones asignaciones a registrar
     * @return resultado de la operación
     */
    public List<DTOAsignacionPersonal> guardarAsignacion(int idEvento, List<DTOAsignacionPersonal> asignaciones) {
        return subsistema.guardarAsignacion(idEvento, asignaciones);
    }

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return subsistema.consultarEspecialidadesRequeridas(idEvento);
    }
}
