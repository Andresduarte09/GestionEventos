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
// Contrato de consulta y registro de cotizaciones, versiones y detalles.
public interface ICotizacionBO {
    /**
     * Obtiene un identificador posterior a los de las cotizaciones registradas.
     *
     * @return siguiente identificador de cotizacion
     */
    int obtenerSiguienteIdCotizacion();

    /**
     * Obtiene un identificador posterior a los de las versiones registradas.
     *
     * @return siguiente identificador de version
     */
    int obtenerSiguienteIdVersion();

    /**
     * Obtiene un identificador posterior a los de los detalles registrados.
     *
     * @return siguiente identificador de detalle
     */
    int obtenerSiguienteIdDetalle();

    /**
     * Busca un recurso por nombre sin distinguir mayusculas y detecta coincidencias duplicadas.
     *
     * @param nombre nombre del recurso o servicio
     * @return recurso encontrado o null si no existe
     */
    DTORecurso consultarRecursoPorNombre(String nombre);

    /**
     * Consulta un recurso del catalogo por su identificador.
     *
     * @param idRecurso identificador del recurso
     * @return recurso encontrado o null si no existe
     */
    DTORecurso consultarRecurso(int idRecurso);

    /**
     * Consulta el evento asociado por su identificador.
     *
     * @param idEvento identificador del evento
     * @return evento encontrado o null si no existe
     */
    DTOEvento consultarEvento(int idEvento);

    /**
     * Consulta un local del catalogo por su identificador.
     *
     * @param idLocal identificador del local
     * @return local encontrado o null si no existe
     */
    DTOLocalEvento consultarLocal(int idLocal);

    /**
     * Registra una cotizacion evitando identificadores y propuestas duplicados.
     *
     * @param cotizacion cotizacion a procesar
     * @return cotizacion registrada
     */
    DTOCotizacion guardar(DTOCotizacion cotizacion);

    /**
     * Consulta una cotizacion por su identificador.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return cotizacion encontrada o null si no existe
     */
    DTOCotizacion consultar(int idCotizacion);

    /**
     * Consulta la cotizacion asociada a una propuesta.
     *
     * @param idPropuesta identificador de la propuesta
     * @return cotizacion asociada o null si no existe
     */
    DTOCotizacion consultarPorPropuesta(int idPropuesta);

    /**
     * Actualiza los datos de una cotizacion existente sin duplicar su asociacion con una propuesta.
     *
     * @param cotizacion cotizacion a procesar
     */
    void actualizar(DTOCotizacion cotizacion);

    /**
     * Registra una version con una cotizacion existente y un numero de version no repetido.
     *
     * @param version version de cotizacion
     * @return version registrada
     */
    DTOVersionCotizacion guardarVersion(DTOVersionCotizacion version);

    /**
     * Consulta una version por su identificador.
     *
     * @param idVersion identificador de la version
     * @return version encontrada o null si no existe
     */
    DTOVersionCotizacion consultarVersion(int idVersion);

    /**
     * Registra un detalle validando su version asociada y sus datos.
     *
     * @param detalle detalle de la cotizacion
     * @return detalle registrado
     */
    DTODetalleCotizacion guardarDetalle(DTODetalleCotizacion detalle);

    /**
     * Recupera los detalles registrados para una version.
     *
     * @param idVersion identificador de la version
     * @return lista de detalles de la version
     */
    List<DTODetalleCotizacion> consultarDetallesVersion(int idVersion);

    /**
     * Recupera las versiones de una cotizacion en orden ascendente de numero.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return lista de versiones ordenadas
     */
    List<DTOVersionCotizacion> consultarVersionesCotizacion(int idCotizacion);

    /**
     * Revierte el registro incompleto de la ultima version pendiente y, cuando corresponde, de la cotizacion nueva.
     *
     * @param idCotizacion identificador de la cotizacion
     * @param idVersion identificador de la version
     * @param cotizacionNueva indica si tambien se registro una cotizacion nueva
     */
    void revertirCreacionVersion(int idCotizacion, int idVersion, boolean cotizacionNueva);
}
