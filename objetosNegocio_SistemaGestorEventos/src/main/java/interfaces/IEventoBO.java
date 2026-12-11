/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;
import dto.DTOEvento;
import java.util.List;


/**
 *
 * @author Andres
 */
public interface IEventoBO {
    public DTOEvento guardar(DTOEvento evento);
    public DTOEvento consultar(int idEvento);
    public void actualizar(DTOEvento evento);
    public List<DTOEvento> consultarTodos();
    public DTOEvento confirmarDatos(DTOEvento datosEvento);
}
