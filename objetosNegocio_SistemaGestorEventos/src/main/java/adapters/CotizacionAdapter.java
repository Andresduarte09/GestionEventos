/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Cotizacion;
import dto.DTOCotizacion;

public final class CotizacionAdapter {

    private CotizacionAdapter() {
    }

    public static Cotizacion toDomain(DTOCotizacion dto) {
        if (dto == null) {
            return null;
        }

        return new Cotizacion(
                dto.getID(),
                dto.getFecha(),
                dto.getEstadoGeneral(),
                dto.getReglaDescuento(),
                dto.getIdPropuesta()
        );
    }

    public static DTOCotizacion toDTO(Cotizacion dominio) {
        if (dominio == null) {
            return null;
        }

        DTOCotizacion dto = new DTOCotizacion();
        dto.setID(dominio.id());
        dto.setFecha(dominio.fecha());
        dto.setEstadoGeneral(dominio.estado());
        dto.setReglaDescuento(dominio.reglaDescuento());
        dto.setIdPropuesta(dominio.idPropuesta());

        return dto;
    }
}
