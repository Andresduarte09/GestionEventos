/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioEvento.interfaces;
import dto.DTODetalleSolicitud;


/**
 *
 * @author Andres
 */
public interface IDetalleSolicitudBO {
    public DTODetalleSolicitud crearDetalleSolicitud(DTODetalleSolicitud detalle);
     public void eliminarPorEvento(int idEvento);
}
