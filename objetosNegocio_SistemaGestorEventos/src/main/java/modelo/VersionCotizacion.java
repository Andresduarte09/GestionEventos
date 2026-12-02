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
public record VersionCotizacion(
        int id,
        int idCotizacion,
        int numero,
        LocalDate fechaEmision,
        String estado,
        String observaciones,
        float descuento,
        float importeDescuento,
        float subtotal,
        float importeIVA,
        float total
) {
}
