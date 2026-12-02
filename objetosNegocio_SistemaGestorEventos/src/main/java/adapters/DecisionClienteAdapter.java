/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.ConceptoCotizacion;
import modelo.DecisionCliente;
import dto.DTOConceptoCotizacion;
import dto.DTODecisionCliente;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Andres
 */
public final class DecisionClienteAdapter {

    private DecisionClienteAdapter() {
    }

    public static DecisionCliente toDomain(DTODecisionCliente dto) {
        if (dto == null) {
            return null;
        }

        List<ConceptoCotizacion> conceptos = new ArrayList<>();

        if (dto.getConceptosAutorizados() != null) {
            for (DTOConceptoCotizacion concepto : dto.getConceptosAutorizados()) {
                conceptos.add(ConceptoCotizacionAdapter.toDomain(concepto));
            }
        }

        return new DecisionCliente(
                dto.getIdDecision(),
                dto.getIdCotizacion(),
                dto.getIdVersion(),
                dto.getFecha(),
                dto.getTipoDecision(),
                dto.getObservaciones(),
                List.copyOf(conceptos)
        );
    }

    public static DTODecisionCliente toDTO(DecisionCliente dominio) {
        if (dominio == null) {
            return null;
        }

        DTODecisionCliente dto = new DTODecisionCliente();
        dto.setIdDecision(dominio.id());
        dto.setIdCotizacion(dominio.idCotizacion());
        dto.setIdVersion(dominio.idVersion());
        dto.setFecha(dominio.fecha());
        dto.setTipoDecision(dominio.tipo());
        dto.setObservaciones(dominio.observaciones());

        List<DTOConceptoCotizacion> conceptos = new ArrayList<>();

        if (dominio.conceptosAutorizados() != null) {
            for (ConceptoCotizacion concepto : dominio.conceptosAutorizados()) {
                conceptos.add(ConceptoCotizacionAdapter.toDTO(concepto));
            }
        }

        dto.setConceptosAutorizados(conceptos);
        return dto;
    }
}
