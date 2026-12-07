/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 *
 * @author Andres
 */
public record Evento(
        int id,
        int idCliente,
        String tipo,
        LocalDate fecha,
        String ubicacion,
        LocalDate fechaRegistro,
        int numeroAsistentes,
        String necesidadesIniciales,
        LocalTime horaInicio,
        LocalTime horaFin,
        String observaciones,
        String estadoAtencion,
        int idLocalEvento,
        List<DetalleSolicitud> detalles
) {
}