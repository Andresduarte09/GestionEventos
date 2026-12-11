package BO;

import java.util.List;
import objetosDTO.*;
import persistencia.*;

/**
 * Objeto de negocio para Personal.
 * @author Andre
 */
public class PersonalBO implements IPersonalBO {
    private static final PersonalBO instancia = new PersonalBO();
    private final IPersistenciaEventosRegistrados persistencia = PersistenciaEventosRegistrados.getInstance();
    private PersonalBO() {
    }

    /**
     * Devuelve la instancia única.
     * @return instancia compartida
     */
    public static PersonalBO getInstance() {
        return instancia;
    }

    /**
     * Consulta el personal de la especialidad indicada.
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    @Override
    public List<DTOPersonal> consultarPorEspecialidad(String especialidad) {
        return persistencia.consultarPersonalPorEspecialidad(especialidad);
    }
}
