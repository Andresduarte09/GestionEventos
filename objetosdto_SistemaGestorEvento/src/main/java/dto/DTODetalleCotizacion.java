package dto;

import java.time.LocalTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Conserva los recursos, conceptos y condiciones del evento asociados a una version.
 *
 * @author lui
 */
public class DTODetalleCotizacion {

    private int ID;
    private LocalTime horarioFases;
    // Condiciones del evento al momento de generar la versión.
    private LocalDate fechaEvento;
    private LocalTime horaInicioEvento;
    private LocalTime horaFinEvento;
    private String horarioDesmontaje;
    private String comentariosPropuesta;
    private int idLocalEvento;
    private int idEvento;

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }
    private int numAsistentes;
    private String tipoEvento;
    private String ubicacionEvento;
    List<DTOInventario> inventario = new ArrayList<>();
    private float importe;
    // Desglose económico registrado para esta versión.
    private List<DTOConceptoCotizacion> conceptos = new ArrayList<>();

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public LocalTime getHorarioFases() {
        return horarioFases;
    }

    public void setHorarioFases(LocalTime horarioFases) {
        this.horarioFases = horarioFases;
    }

    public LocalDate getFechaEvento() {
        return fechaEvento;
    }

    public void setFechaEvento(LocalDate fechaEvento) {
        this.fechaEvento = fechaEvento;
    }

    public LocalTime getHoraInicioEvento() {
        return horaInicioEvento;
    }

    public void setHoraInicioEvento(LocalTime horaInicioEvento) {
        this.horaInicioEvento = horaInicioEvento;
    }

    public LocalTime getHoraFinEvento() {
        return horaFinEvento;
    }

    public void setHoraFinEvento(LocalTime horaFinEvento) {
        this.horaFinEvento = horaFinEvento;
    }

    public String getHorarioDesmontaje() {
        return horarioDesmontaje;
    }

    public void setHorarioDesmontaje(String horarioDesmontaje) {
        this.horarioDesmontaje = horarioDesmontaje;
    }

    public String getComentariosPropuesta() {
        return comentariosPropuesta;
    }

    public void setComentariosPropuesta(String comentariosPropuesta) {
        this.comentariosPropuesta = comentariosPropuesta;
    }

    public int getIdLocalEvento() {
        return idLocalEvento;
    }

    public void setIdLocalEvento(int idLocalEvento) {
        this.idLocalEvento = idLocalEvento;
    }

    public int getNumAsistentes() {
        return numAsistentes;
    }

    public void setNumAsistentes(int numAsistentes) {
        this.numAsistentes = numAsistentes;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public String getUbicacionEvento() {
        return ubicacionEvento;
    }

    public void setUbicacionEvento(String ubicacionEvento) {
        this.ubicacionEvento = ubicacionEvento;
    }

    public List<DTOInventario> getInventario() {
        return inventario;
    }

    public void setInventario(List<DTOInventario> inventario) {
        this.inventario = inventario;
    }

    public float getImporte() {
        return importe;
    }

    public void setImporte(float importe) {
        this.importe = importe;
    }

    private int idVersion;

    public int getIdVersion() {
        return idVersion;
    }

    public void setIdVersion(int idVersion) {
        this.idVersion = idVersion;

    }

    public List<DTOConceptoCotizacion> getConceptos() {
        return java.util.Collections.unmodifiableList(conceptos);
    }

    public void setConceptos(List<DTOConceptoCotizacion> conceptos) {
        if (conceptos == null || conceptos.isEmpty()) {
            throw new IllegalArgumentException("El desglose económico no puede estar vacío.");
        }

        double suma = 0;

        for (DTOConceptoCotizacion concepto : conceptos) {
            if (concepto == null || concepto.getCantidad() <= 0
                    || !Float.isFinite(concepto.getImporte()) || concepto.getImporte() < 0) {
                throw new IllegalArgumentException("Existe un concepto económico inválido.");
            }

            suma += concepto.getImporte();
        }

        if (!Double.isFinite(suma) || Math.abs(suma - importe) > 0.01) {
            throw new IllegalArgumentException("El desglose no coincide con el importe del detalle.");
        }

        this.conceptos = new ArrayList<>(conceptos);
    }

}
