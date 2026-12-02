/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record Personal(
        int id,
        String especialidad,
        int cantidad,
        int horasMontaje,
        int horasOperacion,
        int horasDesmontaje,
        double precioReferencia
) {
}
