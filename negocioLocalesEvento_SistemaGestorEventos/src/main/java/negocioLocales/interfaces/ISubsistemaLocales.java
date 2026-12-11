/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioLocales.interfaces;

import dto.DTOLocalEvento;
import java.util.List;

/**
 *
 * @author Ale
 */
public interface ISubsistemaLocales {

    /**
     * Devuelve los locales que cumplen con los filtros indicados.
     */
    List<DTOLocalEvento> listarLocales(String nombre, String tipoLocal, int capacidad);

    DTOLocalEvento registrarLocal(DTOLocalEvento datos);

    DTOLocalEvento consultarLocal(int idLocalEvento);

    DTOLocalEvento actualizarLocal(DTOLocalEvento datos);

    /**
     * Elimina un local que no tenga reservas activas. Devuelve true si se
     * elimino correctamente y false en caso contrario.
     */
    boolean eliminarLocal(int idLocalEvento);
    
    boolean tieneReservasActivas(int idLocalEvento);

}
