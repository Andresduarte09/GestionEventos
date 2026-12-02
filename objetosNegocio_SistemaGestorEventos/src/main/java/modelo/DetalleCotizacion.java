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
public record DetalleCotizacion(
        int id,
        int idVersion,
        int idEvento,
        LocalTime horarioFases,
        LocalDate fechaEvento,
        LocalTime horaInicioEvento,
        LocalTime horaFinEvento,
        String horarioDesmontaje,
        String comentariosPropuesta,
        int idLocalEvento,
        int numeroAsistentes,
        String tipoEvento,
        String ubicacionEvento,
        float importe,
        List<Inventario> inventarios,
        List<ConceptoCotizacion> conceptos
) {
}
