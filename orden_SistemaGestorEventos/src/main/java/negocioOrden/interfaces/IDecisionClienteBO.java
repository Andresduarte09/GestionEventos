/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.interfaces;

/**
 *
 * @author Andres
 */
public interface IDecisionClienteBO {
    dto.DTOCotizacion consultarCotizacion(int idCotizacion);

    dto.DTOEvento consultarEvento(int idEvento);

    dto.DTODecisionCliente consultarDecisionVersion(int idVersion);

    dto.DTODecisionCliente guardar(dto.DTODecisionCliente decision);

    java.util.List<dto.DTODecisionCliente> consultarDecisiones();
}
