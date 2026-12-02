/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record Recurso(
        int id,
        String nombre,
        String descripcion,
        int capacidad,
        float precioReferencia,
        String unidadCapacidad,
        String tipo,
        String unidadMedida,
        String estado
) {
}
