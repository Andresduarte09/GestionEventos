package dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Transporta la información real de ejecución y cierre de un evento.
 *
 * @author lui
 */
public class DTOEjecucionEvento {

    private int idEjecucion;
    private int idEvento;
    private int idOrden;
    private LocalDate fechaReal;
    private LocalTime horaInicioReal;
    private LocalTime horaTerminoReal;
    private String actividadesRealizadas;
    private String incidencias;
    private String serviciosFaltantes;
    private String observacionesGenerales;
    private LocalDateTime fechaRegistro;

    /** Crea un DTO vacío para capturar o transferir los datos de ejecución. */
    public DTOEjecucionEvento() {
    }

    /** @return identificador único del registro de ejecución. */
    public int getIdEjecucion() { return idEjecucion; }

    /** @param idEjecucion identificador único del registro. */
    public void setIdEjecucion(int idEjecucion) { this.idEjecucion = idEjecucion; }

    /** @return identificador del evento que se está cerrando. */
    public int getIdEvento() { return idEvento; }

    /** @param idEvento identificador del evento. */
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }

    /** @return identificador de la orden asociada al evento. */
    public int getIdOrden() { return idOrden; }

    /** @param idOrden identificador de la orden de servicio. */
    public void setIdOrden(int idOrden) { this.idOrden = idOrden; }

    /** @return fecha en la que ocurrió realmente el evento. */
    public LocalDate getFechaReal() { return fechaReal; }

    /** @param fechaReal fecha real de realización. */
    public void setFechaReal(LocalDate fechaReal) { this.fechaReal = fechaReal; }

    /** @return hora real de inicio. */
    public LocalTime getHoraInicioReal() { return horaInicioReal; }

    /** @param horaInicioReal hora real de inicio. */
    public void setHoraInicioReal(LocalTime horaInicioReal) { this.horaInicioReal = horaInicioReal; }

    /** @return hora real de término. */
    public LocalTime getHoraTerminoReal() { return horaTerminoReal; }

    /** @param horaTerminoReal hora real de término. */
    public void setHoraTerminoReal(LocalTime horaTerminoReal) { this.horaTerminoReal = horaTerminoReal; }

    /** @return descripción de las actividades realizadas. */
    public String getActividadesRealizadas() { return actividadesRealizadas; }

    /** @param actividadesRealizadas actividades que sí se llevaron a cabo. */
    public void setActividadesRealizadas(String actividadesRealizadas) { this.actividadesRealizadas = actividadesRealizadas; }

    /** @return incidencias ocurridas durante el evento. */
    public String getIncidencias() { return incidencias; }

    /** @param incidencias incidencias registradas por el asesor. */
    public void setIncidencias(String incidencias) { this.incidencias = incidencias; }

    /** @return servicios que no pudieron proporcionarse. */
    public String getServiciosFaltantes() { return serviciosFaltantes; }

    /** @param serviciosFaltantes servicios no proporcionados y su motivo. */
    public void setServiciosFaltantes(String serviciosFaltantes) { this.serviciosFaltantes = serviciosFaltantes; }

    /** @return observaciones generales del cierre. */
    public String getObservacionesGenerales() { return observacionesGenerales; }

    /** @param observacionesGenerales observaciones adicionales. */
    public void setObservacionesGenerales(String observacionesGenerales) { this.observacionesGenerales = observacionesGenerales; }

    /** @return fecha y hora en que se registró el cierre. */
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }

    /** @param fechaRegistro fecha y hora de registro del cierre. */
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
