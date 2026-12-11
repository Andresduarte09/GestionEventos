package BO;

import java.util.List;
import objetosDTO.*;
import persistencia.*;

/**
 * Objeto de negocio para AsignacionPersonal.
 * @author Andre
 */
public class AsignacionPersonalBO implements IAsignacionPersonalBO {
    private static final AsignacionPersonalBO instancia = new AsignacionPersonalBO();
    private final IPersistenciaEventosRegistrados persistencia = PersistenciaEventosRegistrados.getInstance();
    private AsignacionPersonalBO() {
    }

    /**
     * Devuelve la instancia única.
     * @return instancia compartida
     */
    public static AsignacionPersonalBO getInstance() {
        return instancia;
    }

    /**
     * Consulta las asignaciones confirmadas del personal indicado.
     * @param idsPersonal identificadores del personal
     * @return resultado de la operación
     */
    @Override
    public List<DTOAsignacionPersonal> consultarAsignacionesPorPersonal(List<Integer> idsPersonal) {
        return persistencia.consultarAsignacionesPorPersonal(idsPersonal);
    }

    /**
     * Registra las asignaciones del evento y devuelve las guardadas.
     * @param idEvento identificador del evento
     * @param asignaciones asignaciones a registrar
     * @return resultado de la operación
     */
    @Override
    public List<DTOAsignacionPersonal> registrarAsignaciones(int idEvento, List<DTOAsignacionPersonal> asignaciones) {
        return persistencia.registrarAsignacion(idEvento, asignaciones);
    }
}
