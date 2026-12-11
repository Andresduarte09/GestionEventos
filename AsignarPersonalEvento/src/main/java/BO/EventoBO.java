package BO;

import java.util.List;
import objetosDTO.*;
import persistencia.*;

/**
 * Objeto de negocio para Evento.
 * @author Andre
 */
public class EventoBO implements IEventoBO {
    private static final EventoBO instancia = new EventoBO();
    private final IPersistenciaEventosRegistrados persistencia = PersistenciaEventosRegistrados.getInstance();
    private EventoBO() {
    }

    /**
     * Devuelve la instancia única.
     * @return instancia compartida
     */
    public static EventoBO getInstance() {
        return instancia;
    }

    /**
     * Consulta los eventos registrados.
     * @return resultado de la operación
     */
    @Override
    public List<DTOEvento> consultarEventos() {
        return persistencia.consultarEventos();
    }

    /**
     * Consulta un evento por su identificador.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public DTOEvento consultarEvento(int idEvento) {
        return persistencia.consultarEvento(idEvento);
    }

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return persistencia.consultarEspecialidadesRequeridas(idEvento);
    }
}
