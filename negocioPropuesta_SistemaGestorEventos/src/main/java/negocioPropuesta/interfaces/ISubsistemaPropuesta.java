/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioPropuesta.interfaces;

import dto.DTOPropuesta;
import dto.DTOInventario;

/**
 * Interfaz pública del subsistema de propuestas. Expone las operaciones para
 * seleccionar recursos, validar la selección y enviar la propuesta a cotización.
 *
 * @author Andre
 */
public interface ISubsistemaPropuesta {

    /**
     * Marca o desmarca un servicio como seleccionado.
     *
     * @param idServicio identificador del servicio.
     * @param seleccionado true para seleccionarlo y falso para quitarlo.
     */
    void seleccionarServicios(int idServicio, boolean seleccionado);

    /**
     * Selecciona la cantidad indicada de un equipo.
     *
     * @param idEquipo identificador del equipo.
     * @param cantidad cantidad a seleccionar.
     * @return true si se pudo seleccionar o false si la cantidad es inválida,
     *         excede la disponibilidad o el equipo no existe.
     */
    boolean seleccionarEquipos(int idEquipo, int cantidad);

    /**
     * Selecciona la cantidad indicada de personal de una especialidad.
     *
     * @param idPersonal identificador de la especialidad del personal.
     * @param cantidad cantidad a seleccionar.
     * @return true si se pudo seleccionar y false si la cantidad es inválida
     *         o la especialidad no existe.
     */
    boolean seleccionarPersonal(int idPersonal, int cantidad);

    /**
     * Verifica que haya al menos un servicio seleccionado.
     *
     * @return true si hay algún servicio seleccionado.
     */
    boolean verificarSeleccionServicios();

    /**
     * Verifica que haya al menos un equipo seleccionado.
     *
     * @return {@code true} si hay algún equipo con cantidad seleccionada mayor a cero.
     */
    boolean verificarSeleccionEquipo();

    /**
     * Verifica que haya al menos un elemento de personal seleccionado.
     *
     * @return true si hay personal con cantidad mayor a cero.
     */
    boolean verificarSeleccionPersonal();

    /**
     * Valida que la cantidad solicitada de un equipo sea positiva y no exceda su disponibilidad.
     *
     * @param idEquipo identificador del equipo.
     * @param cantidad cantidad solicitada.
     * @return true si la cantidad es válida.
     */
    boolean validarCantidadEquipo(int idEquipo, int cantidad);

    /**
     * Valida los horarios y la disponibilidad del local, y guarda la propuesta para cotización.
     *
     * @param horarioMontaje hora de montaje en formato HH:mm.
     * @param horarioDesmontaje hora de desmontaje en formato HH:mm.
     * @param comentarios comentarios adicionales de la propuesta.
     * @return la propuesta guardada.
     */
    DTOPropuesta enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios);

    /**
     * Consulta una propuesta por su identificador.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return la propuesta, o nulo si no existe.
     */
    DTOPropuesta consultarPropuesta(int idPropuesta);

    /**
     * Consulta los recursos incluidos en una propuesta.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return inventario de la propuesta, o nulo si la propuesta no existe.
     */
    DTOInventario consultarRecursosPropuesta(int idPropuesta);
}
