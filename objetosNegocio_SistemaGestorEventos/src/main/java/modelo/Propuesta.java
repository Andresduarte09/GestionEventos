/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Andres
 */
public record Propuesta(
        int id,
        int idEvento,
        String folio,
        String horarioMontaje,
        String horarioDesmontaje,
        String comentarios,
        String estado,
        Inventario inventario
) {
}
