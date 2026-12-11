/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;
import dto.DTOLocalEvento;
import java.util.List;


/**
 *
 * @author Andres
 */
public interface ILocalEventoBO {
    public DTOLocalEvento guardar(DTOLocalEvento local);
    public DTOLocalEvento consultar(int idLocalEvento);
    public List<DTOLocalEvento> obtenerLocalFiltrado(String tipoLocal, int asistentes);
    
    //Metodos para caso individual gestionar localesEvento
    
    /**
     * obtiene los locales que cumplen con los filtros
    */
    public List<DTOLocalEvento> obtenerLocales(String nombre, String tipoLocal, int capacidad);
    public DTOLocalEvento actualizarLocal(DTOLocalEvento datos);
    public boolean existeLocal(String nombre, String tipoLocal);
    public boolean eliminarLocal(int idLocalEvento);
    public boolean tieneReservasActivas(int idLocalEvento);

    
}
