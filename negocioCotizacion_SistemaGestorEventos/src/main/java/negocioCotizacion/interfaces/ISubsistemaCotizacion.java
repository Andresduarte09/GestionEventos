/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioCotizacion.interfaces;

import dto.DTOCotizacion;
import dto.DTOVersionCotizacion;
import dto.DTODetalleCotizacion;
import java.util.List;

/**
 *
 * @author lui
 */
// Operaciones de cotización disponibles para presentación y otros subsistemas.
public interface ISubsistemaCotizacion {

    /**
     * Genera la cotizacion de una propuesta o reutiliza la existente segun sus cambios y estado.
     *
     * @param idPropuesta identificador de la propuesta
     * @return cotizacion correspondiente a la propuesta
     */
    DTOCotizacion calcularCotizacion(int idPropuesta);

    /**
     * Actualiza el descuento de una version editable y recalcula sus importes.
     *
     * @param idVersion identificador de la version
     * @param porcentaje porcentaje de descuento
     * @return version con los importes actualizados
     */
    DTOVersionCotizacion actualizarDescuentoVersion(int idVersion, float porcentaje);

    /**
     * Consulta la version con el mayor numero de una cotizacion.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return ultima version o null si no existen versiones
     */
    DTOVersionCotizacion consultarUltimaVersion(int idCotizacion);

    /**
     * Recupera los detalles registrados para una version.
     *
     * @param idVersion identificador de la version
     * @return lista de detalles de la version
     */
    List<DTODetalleCotizacion> consultarDetallesVersion(int idVersion);

}
