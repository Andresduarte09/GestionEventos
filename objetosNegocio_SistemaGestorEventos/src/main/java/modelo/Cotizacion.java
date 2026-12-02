/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;

/**
 *
 * @author Andres
 */
public record Cotizacion(
        int id,
        LocalDate fecha,
        String estado,
        String reglaDescuento,
        int idPropuesta
) {
}
