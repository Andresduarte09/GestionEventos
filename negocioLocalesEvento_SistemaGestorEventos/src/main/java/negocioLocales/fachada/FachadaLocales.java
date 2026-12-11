/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioLocales.fachada;

import dto.DTOLocalEvento;
import interfaces.ILocalEventoBO;
import java.util.List;
import java.util.Objects;
import negocioLocales.gestor.GestorLocalEvento;
import negocioLocales.interfaces.ISubsistemaLocales;

/**
 *
 * @author Ale
 */

public class FachadaLocales implements ISubsistemaLocales{

    private final GestorLocalEvento gestor;

    public FachadaLocales(ILocalEventoBO localEventoBO){
        this.gestor = new GestorLocalEvento(
                Objects.requireNonNull(localEventoBO, 
                        "El BO de locales es obligatorio."));
    }
    
    @Override
    public List<DTOLocalEvento> listarLocales(String nombre, String tipoLocal, int capacidad) {
        return gestor.listarLocales(nombre, tipoLocal, capacidad);
    }

    @Override
    public DTOLocalEvento registrarLocal(DTOLocalEvento datos) {
        return gestor.registrarLocal(datos);
    }

    //falta modificars
    @Override
    public DTOLocalEvento actualizarLocal(DTOLocalEvento datos) {
        return gestor.actualizarLocal(datos);
    }
   
    @Override
    public boolean eliminarLocal(int idLocalEvento) {
        return gestor.eliminarLocal(idLocalEvento);
    }

    @Override
    public DTOLocalEvento consultarLocal(int idLocalEvento) {
        return gestor.consultarLocal(idLocalEvento);
    }

    @Override
    public boolean tieneReservasActivas(int idLocalEvento) {
        return gestor.tieneReservasActivas(idLocalEvento);
    }
    
}
