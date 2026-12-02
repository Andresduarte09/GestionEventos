/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

import java.time.LocalDate; 

/**
 * Representa la cotizacion asociada a una propuesta y su estado general.
 *
 * @author lui
 */
public class DTOCotizacion {
    private int idCotizacion;
    private int idPropuesta;
    private LocalDate fechaCreacion;
    private String estadoGeneral;
    private String reglaDescuento;

    public DTOCotizacion() {
    }

    public DTOCotizacion(int ID, LocalDate fecha, String estadoGeneral) {
        this.idCotizacion = ID;
        this.fechaCreacion = fecha;
        this.estadoGeneral = estadoGeneral;
    }

    public int getID() {
        return idCotizacion;
    }

    public void setID(int ID) {
        this.idCotizacion = ID;
    }

    public int getIdPropuesta() {
        return idPropuesta;
    }

    public void setIdPropuesta(int idPropuesta) {
        this.idPropuesta = idPropuesta;
    }

    public LocalDate getFecha() {
        return fechaCreacion;
    }

    public void setFecha(LocalDate fecha) {
        this.fechaCreacion = fecha;
    }

    public String getEstadoGeneral() {
        return estadoGeneral;
    }

    public void setEstadoGeneral(String estadoGeneral) {
        this.estadoGeneral = estadoGeneral;
    }

    public String getReglaDescuento() {
        return reglaDescuento;
    }

    public void setReglaDescuento(String reglaDescuento) {
        this.reglaDescuento = reglaDescuento;
    }
}