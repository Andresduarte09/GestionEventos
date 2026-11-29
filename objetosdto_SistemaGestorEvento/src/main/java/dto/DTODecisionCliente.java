/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

/**
 *
 * @author armen
 */
import java.time.LocalDate;

public class DTODecisionCliente {

    private int idDecision;
    private int idCotizacion;
    // Versión sobre la que el cliente tomó la decisión.
    private int idVersion;
    private java.util.List<DTOConceptoCotizacion> conceptosAutorizados = java.util.List.of();

    public int getIdVersion() {
        return idVersion;
    }

    public void setIdVersion(int idVersion) {
        this.idVersion = idVersion;
    }

    public java.util.List<DTOConceptoCotizacion> getConceptosAutorizados() {
        return conceptosAutorizados;
    }

    public void setConceptosAutorizados(java.util.List<DTOConceptoCotizacion> conceptos) {
        this.conceptosAutorizados = java.util.List.copyOf(conceptos);
    }
    private LocalDate fecha;
    private String tipoDecision;
    private String observaciones;

    public DTODecisionCliente() {
    }

    // Se conserva este constructor para no afectar los registros anteriores.
    public DTODecisionCliente(int idDecision, LocalDate fecha, String tipoDecision, String observaciones) {
        this(idDecision, 0, fecha, tipoDecision, observaciones);
    }

    public DTODecisionCliente(int idDecision, int idCotizacion, LocalDate fecha, String tipoDecision, String observaciones) {
        this.idDecision = idDecision;
        this.idCotizacion = idCotizacion;
        this.fecha = fecha;
        this.tipoDecision = tipoDecision;
        this.observaciones = observaciones;
    }

    public int getIdDecision() {
        return idDecision;
    }

    public void setIdDecision(int idDecision) {
        this.idDecision = idDecision;
    }

    public int getIdCotizacion() {
        return idCotizacion;
    }

    public void setIdCotizacion(int idCotizacion) {
        this.idCotizacion = idCotizacion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipoDecision() {
        return tipoDecision;
    }

    public void setTipoDecision(String tipoDecision) {
        this.tipoDecision = tipoDecision;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}

