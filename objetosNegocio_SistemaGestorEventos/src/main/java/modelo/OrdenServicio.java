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
public record OrdenServicio(
        int id,
        int idEvento,
        int idCotizacion,
        int idVersion,
        LocalDate fechaGeneracion,
        LocalDate fechaEvento,
        LocalTime horaInicioEvento,
        LocalTime horaFinEvento,
        LocalTime horarioMontaje,
        String horarioDesmontaje,
        String comentariosPropuesta,
        String ubicacionEvento,
        int idLocalEvento,
        int numeroAsistentes,
        float subtotal,
        float porcentajeDescuento,
        float importeDescuento,
        float importeIVA,
        float total,
        List<Servicio> serviciosAutorizados,
        List<ConceptoCotizacion> conceptosAutorizados
) {
}
