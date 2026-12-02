/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record LocalEvento(
        int id,
        String nombre,
        String tipo,
        String dimensiones,
        String distribucion,
        String condicionesAcceso,
        String restricciones,
        String necesidades,
        int capacidad,
        float precio,
        String imagen
) {
}
