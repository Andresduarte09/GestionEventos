package objetosDTO;

import java.time.*;

/**
 * Transporta los datos de Evento entre capas.
 * @author Andre
 */
public class DTOEvento {
    private int idEvento;
    private String nombre;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String estado;

    /**
     * Crea un DTO vacío.
     */
    public DTOEvento() {
    }

    /**
     * Crea un DTO con sus datos.
     * @param idEvento valor de idEvento
     * @param nombre valor de nombre
     * @param fecha valor de fecha
     * @param horaInicio valor de horaInicio
     * @param horaFin valor de horaFin
     * @param estado valor de estado
     */
    public DTOEvento(int idEvento, String nombre, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String estado) {
        this.idEvento = idEvento;
        this.nombre = nombre;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
    }

    /**
     * Obtiene idEvento.
     * @return idEvento
     */
    public int getIdEvento() {
        return idEvento;
    }

    /**
     * Establece idEvento.
     * @param idEvento nuevo valor
     */
    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    /**
     * Obtiene nombre.
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece nombre.
     * @param nombre nuevo valor
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene fecha.
     * @return fecha
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Establece fecha.
     * @param fecha nuevo valor
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene horaInicio.
     * @return horaInicio
     */
    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    /**
     * Establece horaInicio.
     * @param horaInicio nuevo valor
     */
    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    /**
     * Obtiene horaFin.
     * @return horaFin
     */
    public LocalTime getHoraFin() {
        return horaFin;
    }

    /**
     * Establece horaFin.
     * @param horaFin nuevo valor
     */
    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    /**
     * Obtiene estado.
     * @return estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece estado.
     * @param estado nuevo valor
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
