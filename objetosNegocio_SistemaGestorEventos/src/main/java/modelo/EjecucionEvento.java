package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Representa el resultado real de la ejecución de un evento.
 *
 * @param idEjecucion identificador del registro de ejecución.
 * @param idEvento identificador del evento atendido.
 * @param idOrden identificador de la orden de servicio relacionada.
 * @param fechaReal fecha en que se realizó el evento.
 * @param horaInicioReal hora real de inicio.
 * @param horaTerminoReal hora real de término.
 * @param actividadesRealizadas actividades que se llevaron a cabo.
 * @param incidencias incidencias presentadas.
 * @param serviciosFaltantes servicios que no pudieron ofrecerse.
 * @param observacionesGenerales observaciones adicionales del asesor.
 * @param fechaRegistro fecha y hora en que se guardó el cierre.
 * @author lui
 */
public record EjecucionEvento(
        int idEjecucion,
        int idEvento,
        int idOrden,
        LocalDate fechaReal,
        LocalTime horaInicioReal,
        LocalTime horaTerminoReal,
        String actividadesRealizadas,
        String incidencias,
        String serviciosFaltantes,
        String observacionesGenerales,
        LocalDateTime fechaRegistro
) {
}
