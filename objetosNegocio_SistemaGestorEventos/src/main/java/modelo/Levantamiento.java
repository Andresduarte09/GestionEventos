/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author Andres
 */
public record Levantamiento(
        int id,
        int idEvento,
        LocalDate fecha,
        LocalTime horaMontaje,
        LocalTime horaDesmontaje,
        String estado,
        String observaciones
) {
}