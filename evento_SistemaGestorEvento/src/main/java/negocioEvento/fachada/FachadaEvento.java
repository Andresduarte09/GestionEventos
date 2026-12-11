/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.fachada;

import dto.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import negocioEvento.gestor.GestorEventos;
import negocioEvento.interfaces.ISubsistemaEvento;

/**
 *
 * @author Andres
 */
public class FachadaEvento implements ISubsistemaEvento {

    private GestorEventos gestor;

    public FachadaEvento() {
        this.gestor = new GestorEventos();
    }

    @Override
    public DTOCliente ingresarTelefono(String telefono) {
        return gestor.obtenerCliente(telefono);
    }

    @Override
    public DTOCliente registrarCliente(DTOCliente datos) {
        return gestor.crearCliente(datos);
    }
    
    @Override
    public DTOCliente consultarClientePorId(int idCliente) {
        return gestor.consultarClientePorId(idCliente);
    }
    
    @Override
    public DTOEvento registrarDatosEvento(DTOEvento datos) {
        return gestor.crearEvento(datos);
    }
    
    @Override
    public DTOEvento actualizarEvento(DTOEvento evento) {
        return gestor.actualizarEvento(evento);
    }
    
    @Override
    public DTOEvento consultarInformacionEvento(int idEvento) {
        return gestor.consultarEvento(idEvento);
    }

    @Override
    public DTOLevantamiento registrarLevantamiento(
            DTOLevantamiento datos) {

        return gestor.registrarLevantamiento(datos);
    }

    @Override
    public List<DTORecurso> obtenerCatalogoRecursos() {
        return gestor.obtenerCatalogoRecursos();
    }

    @Override
    public void guardarRecursos(int idEvento) {
        gestor.guardarRecursos(idEvento);
    }
    @Override
    public void limpiarRecursosSeleccionados() {
        gestor.limpiarRecursosSeleccionados();
    }
    @Override
    public List<DTOReserva> consultarReservas(LocalDate fecha) {
        return gestor.consultarReservas(fecha);
    }
    
    @Override
    public DTODetalleSolicitud registrarRecurso(DTODetalleSolicitud datos) {
        return gestor.crearRecurso(datos);
    }

    @Override
    public DTORecurso consultarRecurso(int idRecurso) {
        return gestor.obtenerRecurso(idRecurso);
    }

    @Override
    public DTOLocalEvento consultarLocal(int idLocalEvento) {
        return gestor.consultarLocal(idLocalEvento);
    }

    @Override
    public List<DTOLocalEvento> obtenerLocalesDisponibles(DTOEvento evento, String tipoLocal) {
        return gestor.obtenerLocalesDisponibles(evento, tipoLocal);
    }

    @Override
    public void actualizarRecursos(String categoria, Map<Integer, Integer> cantidades) {
        gestor.actualizarRecursos(categoria, cantidades);
    }

    @Override
    public Map<Integer, Integer> obtenerRecursosSeleccionados() {
        return gestor.obtenerRecursosSeleccionados();
    }

    @Override
    public DTOEvento seleccionarLocal(int idEvento, int idLocalEvento) {
        return gestor.seleccionarLocal(idEvento, idLocalEvento);
    }
    
    //metodos de cu modificarevento
    @Override
    public List<DTOEvento> consultarTodosLosEventos() {
        return gestor.consultarTodosLosEventos();
    }

    @Override
    public List<DTODetalleSolicitud> consultarRecursosEvento(int idEvento) {
        return gestor.consultarRecursosEvento(idEvento);
    }

    @Override
    public void reemplazarRecursosEvento(
            int idEvento,
            List<DTODetalleSolicitud> recursos) {
        gestor.reemplazarRecursosEvento(idEvento, recursos);
    }


    /**
     * Registra la ejecución real y cierra el evento seleccionado.
     *
     * @param ejecucion información real del evento.
     * @return registro de ejecución almacenado.
     * @author lui
     */
    @Override
    public DTOEjecucionEvento registrarEjecucionCierre(DTOEjecucionEvento ejecucion) {
        return gestor.registrarEjecucionCierre(ejecucion);
    }

    /**
     * Consulta el registro de ejecución de un evento.
     *
     * @param idEvento identificador del evento.
     * @return ejecución registrada o {@code null}.
     * @author lui
     */
    @Override
    public DTOEjecucionEvento consultarEjecucionPorEvento(int idEvento) {
        return gestor.consultarEjecucionPorEvento(idEvento);
    }
}
