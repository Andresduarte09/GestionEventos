/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioCotizacion.fachada;

import dto.DTOCotizacion;
import negocioCotizacion.gestor.GestorCotizacion;
import negocioCotizacion.interfaces.ISubsistemaCotizacion;
import dto.DTOVersionCotizacion;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;
import dto.DTODetalleCotizacion;
import java.util.List;

/**
 *
 * @author lui
 */
public class FachadaCotizacion implements ISubsistemaCotizacion {

    // Delega las operaciones del subsistema al gestor de cotización.
    private final GestorCotizacion gestor;

    /**
     * Inicializa la fachada con el subsistema de propuesta.
     *
     * @param subsistemaPropuesta subsistema que proporciona las propuestas
     */
    public FachadaCotizacion(ISubsistemaPropuesta subsistemaPropuesta) {
        this.gestor = new GestorCotizacion(subsistemaPropuesta);
    }

    /**
     * Consulta la version con el mayor numero de una cotizacion.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return ultima version o null si no existen versiones
     */
    @Override
    public DTOVersionCotizacion consultarUltimaVersion(int idCotizacion) {
        return gestor.consultarUltimaVersion(idCotizacion);
    }

    /**
     * Genera la cotizacion de una propuesta o reutiliza la existente segun sus cambios y estado.
     *
     * @param idPropuesta identificador de la propuesta
     * @return cotizacion correspondiente a la propuesta
     */
    @Override
    public DTOCotizacion calcularCotizacion(int idPropuesta) {
        return gestor.calcularCotizacion(idPropuesta);
    }

    /**
     * Actualiza el descuento de una version editable y recalcula sus importes.
     *
     * @param idVersion identificador de la version
     * @param porcentaje porcentaje de descuento
     * @return version con los importes actualizados
     */
    @Override
    public DTOVersionCotizacion actualizarDescuentoVersion(int idVersion, float porcentaje) {
        return gestor.actualizarDescuentoVersion(idVersion, porcentaje);
    }

    /**
     * Recupera los detalles registrados para una version.
     *
     * @param idVersion identificador de la version
     * @return lista de detalles de la version
     */
    @Override
    public List<DTODetalleCotizacion> consultarDetallesVersion(int idVersion) {
        return gestor.consultarDetallesVersion(idVersion);
    }

}
