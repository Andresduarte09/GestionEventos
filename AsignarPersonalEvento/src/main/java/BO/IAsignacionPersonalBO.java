package BO;

import java.util.List;
import objetosDTO.*;

/**
 * Contrato de AsignacionPersonalBO.
 * @author Andre
 */
public interface IAsignacionPersonalBO {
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
    List<DTOAsignacionPersonal> registrarAsignaciones(int idEvento, List<DTOAsignacionPersonal> asignaciones);
}
