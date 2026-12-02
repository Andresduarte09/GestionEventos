/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author Andres
 */
public record DecisionCliente(
        int id,
        int idCotizacion,
        int idVersion,
        LocalDate fecha,
        String tipo,
        String observaciones,
        List<ConceptoCotizacion> conceptosAutorizados
) {
}
