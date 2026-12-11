/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;

import dto.DTOEvento;
import dto.DTOEjecucionEvento;
import java.util.List;

/**
 * Define las operaciones de negocio disponibles para la administración de eventos.
 *
 * @author Andres
 */
public interface IEventoBO {

    /** Registra un evento nuevo. */
    DTOEvento guardar(DTOEvento evento);

    /** Consulta un evento mediante su identificador. */
    DTOEvento consultar(int idEvento);

    /** Actualiza los datos generales de un evento. */
    void actualizar(DTOEvento evento);

    /** Obtiene todos los eventos registrados. */
    List<DTOEvento> consultarTodos();

    /** Confirma los datos y recursos asociados a un evento. */
    DTOEvento confirmarDatos(DTOEvento datosEvento);

    /**
     * Registra la ejecución real y cambia el estado del evento a Cerrado.
     *
     * @param ejecucion datos reales y referencias del evento y su orden.
     * @return registro de ejecución guardado.
     */
    DTOEjecucionEvento registrarEjecucionCierre(DTOEjecucionEvento ejecucion);

    /**
     * Consulta el registro de ejecución asociado a un evento.
     *
     * @param idEvento identificador del evento.
     * @return ejecución encontrada o {@code null} si no existe.
     */
    DTOEjecucionEvento consultarEjecucionPorEvento(int idEvento);
}
