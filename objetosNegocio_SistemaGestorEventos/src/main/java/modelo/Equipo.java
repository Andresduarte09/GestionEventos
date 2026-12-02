/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record Equipo(
        int id,
        String nombre,
        int disponibilidad,
        int cantidadSeleccionada,
        double precioReferencia
) {
}
