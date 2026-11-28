/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioCotizacion.interfaces;

import dto.DTOCotizacion;
import dto.DTODetalleCotizacion;
import dto.DTOVersionCotizacion;
import java.util.List;
import dto.DTORecurso;
import dto.DTOEvento;
import dto.DTOLocalEvento;

/**
 *
 * @author lui
 */
public interface ICotizacionBO {
    int obtenerSiguienteIdCotizacion();

    int obtenerSiguienteIdVersion();

    int obtenerSiguienteIdDetalle();

    DTORecurso consultarRecursoPorNombre(String nombre);

    DTORecurso consultarRecurso(int idRecurso);

    DTOEvento consultarEvento(int idEvento);

    DTOLocalEvento consultarLocal(int idLocal);

    DTOCotizacion guardar(DTOCotizacion cotizacion);

    DTOCotizacion consultar(int idCotizacion);

    DTOCotizacion consultarPorPropuesta(int idPropuesta);

    void actualizar(DTOCotizacion cotizacion);

    DTOVersionCotizacion guardarVersion(DTOVersionCotizacion version);

    DTOVersionCotizacion consultarVersion(int idVersion);

    DTODetalleCotizacion guardarDetalle(DTODetalleCotizacion detalle);

    List<DTODetalleCotizacion> consultarDetallesVersion(int idVersion);

    List<DTOVersionCotizacion> consultarVersionesCotizacion(int idCotizacion);

    void revertirCreacionVersion(int idCotizacion, int idVersion, boolean cotizacionNueva);
}
