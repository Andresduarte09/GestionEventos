/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioEvento.interfaces;
import dto.DTOCliente;
import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOEjecucionEvento;
import dto.DTOLevantamiento;
import dto.DTOLocalEvento;
import dto.DTORecurso;
import dto.DTOReserva;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Andres
 */
public interface ISubsistemaEvento {
    //metodos para el cu base 
    public DTOCliente ingresarTelefono(String telefono);
    public DTOCliente registrarCliente(DTOCliente datos);
    public DTOCliente consultarClientePorId(int idCliente);
    public DTOEvento registrarDatosEvento(DTOEvento datos);
    public DTOEvento actualizarEvento(DTOEvento evento);
    public DTOEvento consultarInformacionEvento(int idEvento);
    public DTOLevantamiento registrarLevantamiento(DTOLevantamiento datos);
    public List<DTORecurso> obtenerCatalogoRecursos();
    public void limpiarRecursosSeleccionados();
    public DTODetalleSolicitud registrarRecurso(DTODetalleSolicitud datos);
    public void guardarRecursos(int idEvento);
    public DTORecurso consultarRecurso(int idRecurso);
    public DTOLocalEvento consultarLocal(int idLocalEvento);
    public List<DTOReserva> consultarReservas(LocalDate fecha);
    public List<DTOLocalEvento> obtenerLocalesDisponibles(DTOEvento evento, String tipoLocal);
    public void actualizarRecursos(String categoria, Map<Integer, Integer> cantidades);
    public Map<Integer, Integer> obtenerRecursosSeleccionados();
    public DTOEvento seleccionarLocal(int idEvento, int idLocalEvento);
    
    //metodos para el cu modificarEvento
    public List<DTOEvento> consultarTodosLosEventos();
    public List<DTODetalleSolicitud> consultarRecursosEvento(int idEvento);
    public void reemplazarRecursosEvento(int idEvento, List<DTODetalleSolicitud> recursos);


    /**
     * Registra la ejecución real y solicita el cierre del evento.
     *
     * @param ejecucion información capturada para el cierre.
     * @return ejecución registrada.
     * @author lui
     */
    public DTOEjecucionEvento registrarEjecucionCierre(DTOEjecucionEvento ejecucion);

    /**
     * Consulta la ejecución asociada a un evento.
     *
     * @param idEvento identificador del evento.
     * @return ejecución registrada o {@code null}.
     * @author lui
     */
    public DTOEjecucionEvento consultarEjecucionPorEvento(int idEvento);
}
