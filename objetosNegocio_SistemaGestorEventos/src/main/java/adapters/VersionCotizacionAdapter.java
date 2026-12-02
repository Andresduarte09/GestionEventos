/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.VersionCotizacion;
import dto.DTOVersionCotizacion;

/**
 * 
 * @author Andres
 */
public final class VersionCotizacionAdapter {

    private VersionCotizacionAdapter() {
    }

    public static VersionCotizacion toDomain(DTOVersionCotizacion dto) {
        if (dto == null) {
            return null;
        }

        return new VersionCotizacion(
                dto.getID(),
                dto.getIdCotizacion(),
                dto.getNumero(),
                dto.getFechaEmision(),
                dto.getEstado(),
                dto.getObservaciones(),
                dto.getDescuento(),
                dto.getImporteDescuento(),
                dto.getSubtotal(),
                dto.getImporteIVA(),
                dto.getTotal()
        );
    }

    public static DTOVersionCotizacion toDTO(VersionCotizacion dominio) {
        if (dominio == null) {
            return null;
        }

        DTOVersionCotizacion dto = new DTOVersionCotizacion();
        dto.setID(dominio.id());
        dto.setIdCotizacion(dominio.idCotizacion());
        dto.setNumero(dominio.numero());
        dto.setFechaEmision(dominio.fechaEmision());
        dto.setEstado(dominio.estado());
        dto.setObservaciones(dominio.observaciones());
        dto.setDescuento(dominio.descuento());
        dto.setImporteDescuento(dominio.importeDescuento());
        dto.setSubtotal(dominio.subtotal());
        dto.setImporteIVA(dominio.importeIVA());
        dto.setTotal(dominio.total());

        return dto;
    }
}
