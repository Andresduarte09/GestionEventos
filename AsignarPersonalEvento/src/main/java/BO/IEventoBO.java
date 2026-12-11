package BO;

import java.util.List;
import objetosDTO.*;

/**
 * Contrato de EventoBO.
 * @author Andre
 */
public interface IEventoBO {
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
}
