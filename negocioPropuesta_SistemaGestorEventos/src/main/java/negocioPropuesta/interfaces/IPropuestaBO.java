/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioPropuesta.interfaces;

import dto.DTOInventario;
import dto.DTOPropuesta;

/**
 * Contrato de la lógica de negocio para la gestión de propuestas.
 * Permite guardar y consultar propuestas, así como consultar y actualizar
 * la selección de recursos de un evento.
 *
 * @author Andre
 */
public interface IPropuestaBO {

    /**
     * Guarda una propuesta, asignándole identificador y folio si no los tiene.
     *
     * @param propuesta propuesta a guardar.
     * @return copia de la propuesta guardada, o nulo si la propuesta recibida es nula.
     */
    DTOPropuesta guardar(DTOPropuesta propuesta);

    /**
     * Consulta una propuesta por su identificador.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return copia de la propuesta, o nulo si no existe.
     */
    DTOPropuesta consultar(int idPropuesta);

    /**
     * Consulta los recursos seleccionados actualmente para un evento.
     *
     * @param idEvento identificador del evento.
     * @return inventario con los servicios, equipos y personal seleccionados.
     */
    DTOInventario consultarSeleccion(int idEvento);

    /**
     * Actualiza la selección de recursos con los cambios recibidos.
     *
     * @param cambios inventario con los cambios a aplicar.
     */
    void actualizarSeleccion(DTOInventario cambios);
}
