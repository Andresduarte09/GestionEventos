package negocioPropuesta.interfaces;

import dto.DTODetalleSolicitud;
import dto.DTOEquipo;
import dto.DTOInventario;
import dto.DTOPersonal;
import dto.DTOServicio;
import java.util.List;

/**
 * Contrato de la lógica de negocio para la configuración de una propuesta.
 * Permite consultar los recursos disponibles (servicios, equipos y personal),
 * guardar detalles de solicitud y verificar la disponibilidad de una selección.
 *
 * @author Andre
 */
public interface IConfigPropuestaBO {

    /**
     * Guarda el detalle de una solicitud.
     *
     * @param detalle detalle de la solicitud a guardar.
     * @return el detalle guardado, o nulo si el detalle recibido es nulo.
     */
    DTODetalleSolicitud guardarDetalleSolicitud(DTODetalleSolicitud detalle);

    /**
     * Consulta los detalles de solicitud asociados a un evento.
     *
     * @param idEvento identificador del evento.
     * @return lista de detalles del evento; vacía si el evento no existe o no tiene detalles.
     */
    List<DTODetalleSolicitud> consultarDetallesPorEvento(int idEvento);

    /**
     * Consulta los servicios disponibles.
     *
     * @return lista de servicios.
     */
    List<DTOServicio> consultarServicios();

    /**
     * Consulta los equipos disponibles, tanto propios como de proveedores externos.
     *
     * @return lista de equipos.
     */
    List<DTOEquipo> consultarEquipos();

    /**
     * Consulta el personal disponible.
     *
     * @return lista de personal.
     */
    List<DTOPersonal> consultarPersonal();

    /**
     * Verifica que los equipos de una selección estén disponibles en la cantidad solicitada.
     *
     * @param seleccion inventario con los recursos seleccionados.
     * @return true si todos los equipos están disponibles o false en caso contrario.
     */
    boolean verificarDisponibilidad(DTOInventario seleccion);
}
