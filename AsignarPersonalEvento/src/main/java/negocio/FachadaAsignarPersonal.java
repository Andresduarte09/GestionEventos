package negocio;

import java.util.List;
import objetosDTO.*;
import negocio.*;

/**
 * Delega las operaciones del caso de uso.
 * @author Andre
 */
public class FachadaAsignarPersonal implements ISubsistemaAsignarPersonal {
    private final ControlAsignarPersonal control = new ControlAsignarPersonal();

    /**
     * Consulta los eventos registrados.
     * @return resultado de la operación
     */
    @Override
    public List<DTOEvento> consultarEventos() {
        return control.consultarEventos();
    }

    /**
     * Consulta un evento por su identificador.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public DTOEvento consultarEvento(int idEvento) {
        return control.consultarEvento(idEvento);
    }

    /**
     * Consulta personal sin conflictos de horario.
     * @param idEvento identificador del evento
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    @Override
    public List<DTOPersonal> consultarPersonalDisponible(int idEvento, String especialidad) {
        return control.consultarPersonalDisponible(idEvento, especialidad);
    }

    /**
     * Comprueba si se cubren todas las especialidades y cantidades.
     * @param idEvento identificador del evento
     * @param personalSeleccionado personal elegido
     * @return resultado de la operación
     */
    @Override
    public boolean validarCobertura(int idEvento, List<DTOPersonal> personalSeleccionado) {
        return control.validarCobertura(idEvento, personalSeleccionado);
    }

    /**
     * Guarda la selección confirmada del evento.
     * @param idEvento identificador del evento
     * @param asignaciones asignaciones a registrar
     * @return resultado de la operación
     */
    @Override
    public List<DTOAsignacionPersonal> guardarAsignacion(int idEvento, List<DTOAsignacionPersonal> asignaciones) {
        return control.guardarAsignacion(idEvento, asignaciones);
    }

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return control.consultarEspecialidadesRequeridas(idEvento);
    }
}
