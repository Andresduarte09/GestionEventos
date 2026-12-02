/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record DetalleSolicitud(
        int id,
        int idEvento,
        int idRecurso,
        String categoria,
        String descripcion,
        String preferencias,
        int cantidad,
        String observaciones
) {
}
