/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.ConceptoCotizacion;
import dto.DTOConceptoCotizacion;

/**
 * 
 * @author Andres
 */
public final class ConceptoCotizacionAdapter {

    private ConceptoCotizacionAdapter() {
    }
    
    
    public static ConceptoCotizacion toDomain(DTOConceptoCotizacion dto) {
        if (dto == null) {
            return null;
        }

        return new ConceptoCotizacion(
                dto.getTipo(),
                dto.getNombre(),
                dto.getCantidad(),
                dto.getPrecioUnitario(),
                dto.getImporte(),
                dto.getUnidadMedida()
        );
    }

    public static DTOConceptoCotizacion toDTO(ConceptoCotizacion dominio) {
        if (dominio == null) {
            return null;
        }

        return new DTOConceptoCotizacion(
                dominio.tipo(),
                dominio.nombre(),
                dominio.cantidad(),
                dominio.precioUnitario(),
                dominio.importe(),
                dominio.unidadMedida()
        );
    }
}
