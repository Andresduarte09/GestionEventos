/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author Andres
 */
public class DTOOrdenServicio {
    private int idOrden;
    private int idEvento;
    private int idCotizacion;
    // Versión de la cotización que dio origen a la orden.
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
    private LocalDate fechaGeneracion;
    private java.time.LocalDate fechaEvento;
    private java.time.LocalTime horaInicioEvento;
    private java.time.LocalTime horaFinEvento;
    private java.time.LocalTime horarioMontaje;
    private String horarioDesmontaje;
    private String comentariosPropuesta;
    private String ubicacionEvento;
    private int idLocalEvento;
    private int numAsistentes;

    // Conserva las condiciones registradas en la versión autorizada.
    public void setCondiciones(DTODetalleCotizacion detalle) {
        fechaEvento = detalle.getFechaEvento();
        horaInicioEvento = detalle.getHoraInicioEvento();
        horaFinEvento = detalle.getHoraFinEvento();
        horarioMontaje = detalle.getHorarioFases();
        horarioDesmontaje = detalle.getHorarioDesmontaje();
        comentariosPropuesta = detalle.getComentariosPropuesta();
        ubicacionEvento = detalle.getUbicacionEvento();
        idLocalEvento = detalle.getIdLocalEvento();
        numAsistentes = detalle.getNumAsistentes();
    }

    public java.time.LocalDate getFechaEvento() { return fechaEvento; }
    public java.time.LocalTime getHoraInicioEvento() { return horaInicioEvento; }
    public java.time.LocalTime getHoraFinEvento() { return horaFinEvento; }
    public java.time.LocalTime getHorarioMontaje() { return horarioMontaje; }
    public String getHorarioDesmontaje() { return horarioDesmontaje; }
    public String getComentariosPropuesta() { return comentariosPropuesta; }
    public String getUbicacionEvento() { return ubicacionEvento; }
    public int getIdLocalEvento() { return idLocalEvento; }
    public int getNumAsistentes() { return numAsistentes; }

    private float subtotal;
    private float porcentajeDescuento;
    private float importeDescuento;
    private float importeIVA;
    private float total;

    public float getSubtotal() { return subtotal; }
    public float getPorcentajeDescuento() { return porcentajeDescuento; }
    public float getImporteDescuento() { return importeDescuento; }
    public float getImporteIVA() { return importeIVA; }
    public float getTotal() { return total; }

    // Importes correspondientes a los conceptos autorizados.
    public void setImportes(float subtotal, float porcentajeDescuento, float importeDescuento, float importeIVA, float total) {
        this.subtotal = subtotal;
        this.porcentajeDescuento = porcentajeDescuento;
        this.importeDescuento = importeDescuento;
        this.importeIVA = importeIVA;
        this.total = total;
    }
    private List<DTOServicio> serviciosAutorizados;

    public DTOOrdenServicio(int idOrden, int idEvento, int idCotizacion, LocalDate fechaGeneracion, List<DTOServicio> serviciosAutorizados) {
        this.idOrden = idOrden;
        this.idEvento = idEvento;
        this.idCotizacion = idCotizacion;
        this.fechaGeneracion = fechaGeneracion;
        this.serviciosAutorizados = serviciosAutorizados;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    public int getIdCotizacion() {
        return idCotizacion;
    }

    public void setIdCotizacion(int idCotizacion) {
        this.idCotizacion = idCotizacion;
    }

    public LocalDate getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDate fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public List<DTOServicio> getServiciosAutorizados() {
        return serviciosAutorizados;
    }

    public void setServiciosAutorizados(List<DTOServicio> serviciosAutorizados) {
        this.serviciosAutorizados = serviciosAutorizados;
    }
    
    
}
