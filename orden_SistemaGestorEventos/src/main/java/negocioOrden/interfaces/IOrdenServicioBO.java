/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package negocioOrden.interfaces;



/**
 *
 * @author Andres
 */
import dto.DTOOrdenServicio;
import java.util.List;

public interface IOrdenServicioBO {

    DTOOrdenServicio guardar(DTOOrdenServicio orden);

    DTOOrdenServicio consultarOrdenPorId(int idOrden);

    List<DTOOrdenServicio> consultarTodasOrdenes();
}
