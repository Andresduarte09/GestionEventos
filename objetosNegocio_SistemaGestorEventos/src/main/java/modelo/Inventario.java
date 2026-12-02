/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.util.List;

/**
 *
 * @author Andres
 */
public record Inventario(
        List<Equipo> equipos,
        List<Personal> personal,
        List<Servicio> servicios,
        int disponibilidad
) {
}
