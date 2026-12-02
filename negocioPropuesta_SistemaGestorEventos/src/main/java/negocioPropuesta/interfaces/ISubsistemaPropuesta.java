/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioPropuesta.interfaces;

import dto.DTOPropuesta;
import dto.DTOCotizacion;
import dto.DTOEquipo;
import dto.DTOInventario;
import dto.DTOPersonal;
import dto.DTOServicio;
import java.util.List;

/**
 * Interfaz que establece las operaciones públicas del subsistema
 * de configuración de propuestas.
 *
 * @author Andre
 */
public interface ISubsistemaPropuesta {

    /**
     * Obtiene el resumen de los recursos seleccionados para un evento.
     *
     * @param idEvento Identificador del evento.
     * @return Inventario con los recursos seleccionados.
     */
    DTOInventario obtenerResumen(int idEvento);

    /**
     * Solicita los servicios disponibles.
     *
     * @return Lista de servicios.
     */
    List<DTOServicio> solicitarServicios();

    /**
     * Solicita los equipos disponibles.
     *
     * @return Lista de equipos.
     */
    List<DTOEquipo> solicitarEquipos();

    /**
     * Solicita el personal operativo disponible.
     *
     * @return Lista de personal.
     */
    List<DTOPersonal> solicitarPersonal();

    /**
     * Consulta los inventarios disponibles.
     *
     * @return Lista de inventarios.
     */
    List<DTOInventario> consultarInventariosDisponibles();

    /**
     * Consulta los equipos del proveedor externo.
     *
     * @return Lista de equipos externos.
     */
    List<DTOEquipo> consultarEquiposExternos();

    /**
     * Busca equipos del proveedor externo.
     *
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos encontrados.
     */
    List<DTOEquipo> buscarEquiposExternos(String texto);

    /**
     * Selecciona o deselecciona un servicio.
     *
     * @param idServicio Identificador del servicio.
     * @param seleccionado Estado de selección del servicio.
     */
    void seleccionarServicios(int idServicio, boolean seleccionado);

    /**
     * Actualiza la cantidad seleccionada de un equipo.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad que se desea seleccionar.
     * @return true si se actualizó la selección, false en caso contrario.
     */
    boolean seleccionarEquipos(int idEquipo, int cantidad);

    /**
     * Actualiza la cantidad seleccionada de personal.
     *
     * @param idPersonal Identificador de la especialidad.
     * @param cantidad Cantidad de personal solicitada.
     * @return true si se actualizó la selección, false en caso contrario.
     */
    boolean seleccionarPersonal(int idPersonal, int cantidad);

    /**
     * Verifica si existen servicios seleccionados.
     *
     * @return true si existen servicios seleccionados, false en caso contrario.
     */
    boolean verificarSeleccionServicios();

    /**
     * Verifica si existen equipos seleccionados.
     *
     * @return true si existen equipos seleccionados, false en caso contrario.
     */
    boolean verificarSeleccionEquipo();

    /**
     * Verifica si existe personal seleccionado.
     *
     * @return true si existe personal seleccionado, false en caso contrario.
     */
    boolean verificarSeleccionPersonal();

    /**
     * Valida la cantidad solicitada de un equipo.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si la cantidad es válida y está disponible.
     */
    boolean validarCantidadEquipo(int idEquipo, int cantidad);

    /**
    * Envía la propuesta para su posterior cotización.
    *
    * @param horarioMontaje Horario de inicio del montaje.
    * @param horarioDesmontaje Horario de finalización del desmontaje.
    * @param comentarios Comentarios adicionales.
    * @return Cotización pendiente de cálculo.
    */
   DTOCotizacion enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios);
    /**
     * Actualiza los recursos de la propuesta actual.
     *
     * @param cambios Inventario con los cambios solicitados.
     * @return Propuesta actualizada.
     */
    DTOPropuesta actualizarPropuesta(DTOInventario cambios);

    /**
     * Consulta una propuesta mediante su identificador.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Propuesta encontrada o null si no existe.
     */
    DTOPropuesta consultarPropuesta(int idPropuesta);

    /**
     * Consulta los recursos asociados a una propuesta.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Inventario de la propuesta o null si no existe.
     */
    DTOInventario consultarRecursosPropuesta(int idPropuesta);
    
     /**
     * Prepara la propuesta actual con los recursos seleccionados del evento.
     *
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales.
     * @return Propuesta preparada.
     */
    DTOPropuesta guardarPropuestaActual(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios);
    
}