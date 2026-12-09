/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;

import dto.DTOInventario;
import dto.DTOPropuesta;

/**
 * Interfaz que define las operaciones para administrar propuestas
 * y selecciones de recursos.
 * @author Andre
 */
public interface IPropuestaBO {
    /**
     * Guarda o actualiza una propuesta.
     * @param propuesta Propuesta que se desea guardar.
     * @return Propuesta guardada.
     */
    DTOPropuesta guardar(DTOPropuesta propuesta);

    /**
     * Consulta una propuesta mediante su identificador.
     * @param idPropuesta Identificador de la propuesta.
     * @return Propuesta encontrada o null si no existe.
     */
    DTOPropuesta consultar(int idPropuesta);

    /**
     * Consulta los recursos seleccionados para un evento.
     * @param idEvento Identificador del evento.
     * @return Inventario con los recursos seleccionados.
     */
    DTOInventario consultarSeleccion(int idEvento);

    /**
     * Actualiza los recursos seleccionados para un evento.
     * @param idEvento Identificador del evento.
     * @param cambios Inventario con los cambios que se aplicarán.
     */
    void actualizarSeleccion(int idEvento, DTOInventario cambios);

    /**
     * Construye una propuesta con los recursos del evento actual.
     * La propuesta es temporal y se prepara para su posterior almacenamiento.
     * @param idEvento Identificador del evento.
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return Propuesta construida.
     * @throws IllegalStateException Si no se ha establecido un evento.
     */
    DTOPropuesta crearPropuesta(int idEvento, String folio, String horarioMontaje, String horarioDesmontaje, String comentarios, DTOInventario seleccion);
}