package objetosDTO;

import java.time.*;

/**
 * Transporta los datos de AsignacionPersonal entre capas.
 * @author Andre
 */
public class DTOAsignacionPersonal {
    private int idAsignacion;
    private int idEvento;
    private int idPersonal;
    private String especialidad;

    /**
     * Crea un DTO vacío.
     */
    public DTOAsignacionPersonal() {
    }

    /**
     * Crea un DTO con sus datos.
     * @param idAsignacion valor de idAsignacion
     * @param idEvento valor de idEvento
     * @param idPersonal valor de idPersonal
     * @param especialidad valor de especialidad
     */
    public DTOAsignacionPersonal(int idAsignacion, int idEvento, int idPersonal, String especialidad) {
        this.idAsignacion = idAsignacion;
        this.idEvento = idEvento;
        this.idPersonal = idPersonal;
        this.especialidad = especialidad;
    }

    /**
     * Obtiene idAsignacion.
     * @return idAsignacion
     */
    public int getIdAsignacion() {
        return idAsignacion;
    }

    /**
     * Establece idAsignacion.
     * @param idAsignacion nuevo valor
     */
    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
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
     * Obtiene idPersonal.
     * @return idPersonal
     */
    public int getIdPersonal() {
        return idPersonal;
    }

    /**
     * Establece idPersonal.
     * @param idPersonal nuevo valor
     */
    public void setIdPersonal(int idPersonal) {
        this.idPersonal = idPersonal;
    }

    /**
     * Obtiene especialidad.
     * @return especialidad
     */
    public String getEspecialidad() {
        return especialidad;
    }

    /**
     * Establece especialidad.
     * @param especialidad nuevo valor
     */
    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }
}
