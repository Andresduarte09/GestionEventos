/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;
import dto.DTODetalleSolicitud;
import java.util.List;


/**
 *
 * @author Andres
 */
public interface IDetalleSolicitudBO {
    public DTODetalleSolicitud crearDetalleSolicitud(DTODetalleSolicitud detalle);
    public void eliminarPorEvento(int idEvento);
    public List<DTODetalleSolicitud> consultarPorEvento(int idEvento);
}
