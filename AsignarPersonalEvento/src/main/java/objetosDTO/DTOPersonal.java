package objetosDTO;

import java.time.*;

/**
 * Transporta los datos de Personal entre capas.
 * @author Andre
 */
public class DTOPersonal {
    private int idPersonal;
    private String nombre;
    private String especialidad;

    /**
     * Crea un DTO vacío.
     */
    public DTOPersonal() {
    }

    /**
     * Crea un DTO con sus datos.
     * @param idPersonal valor de idPersonal
     * @param nombre valor de nombre
     * @param especialidad valor de especialidad
     */
    public DTOPersonal(int idPersonal, String nombre, String especialidad) {
        this.idPersonal = idPersonal;
        this.nombre = nombre;
        this.especialidad = especialidad;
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
