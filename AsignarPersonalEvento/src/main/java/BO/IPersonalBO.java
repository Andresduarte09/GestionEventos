package BO;

import java.util.List;
import objetosDTO.*;

/**
 * Contrato de PersonalBO.
 * @author Andre
 */
public interface IPersonalBO {
    /**
     * Consulta el personal de la especialidad indicada.
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    List<DTOPersonal> consultarPorEspecialidad(String especialidad);
}
