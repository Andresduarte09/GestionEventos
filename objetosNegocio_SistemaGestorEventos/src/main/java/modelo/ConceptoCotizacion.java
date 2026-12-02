/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record ConceptoCotizacion(
        String tipo,
        String nombre,
        int cantidad,
        float precioUnitario,
        float importe,
        String unidadMedida
) {
}
