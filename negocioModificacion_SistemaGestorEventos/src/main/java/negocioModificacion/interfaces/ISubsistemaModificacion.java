/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioModificacion.interfaces;

import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOInventario;
import java.util.List;

public interface ISubsistemaModificacion {

    /**
     * Devuelve todos los eventos cuyo estado indica que ya se generó una orden.
     */
    List<DTOEvento> obtenerEventosConfirmados();

    /**
     * Devuelve los eventos confirmados que cumplen la regla de elegibilidad
     * para modificarse.
     */
    List<DTOEvento> obtenerEventosModificables();

    /**
     * Recupera y valida el evento seleccionado para modificar.
     */
    DTOEvento consultarEventoSeleccionado(int idEvento);

    /**
     * Consulta los recursos solicitados que pertenecen al evento.
     */
    List<DTODetalleSolicitud> consultarRecursosEvento(int idEvento);

    /**
     * Consulta el inventario de propuesta asociado al evento.
     */
    DTOInventario consultarInventarioPropuesta(int idEvento);

    /**
     * Confirma los cambios del evento, sus recursos solicitados y,
     * opcionalmente, su inventario de propuesta.
     *
     * Pasa null en inventarioPropuesta si no se modificó ese inventario.
     */
    boolean confirmar(
            DTOEvento datosEvento,
            List<DTODetalleSolicitud> recursosEvento,
            DTOInventario inventarioPropuesta
    );
}
