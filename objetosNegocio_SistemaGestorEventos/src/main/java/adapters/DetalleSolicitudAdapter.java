/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.DetalleSolicitud;
import dto.DTODetalleSolicitud;

/**
 * 
 * @author Andres
 */
public final class DetalleSolicitudAdapter {

    private DetalleSolicitudAdapter() {
    }

    public static DetalleSolicitud toDomain(DTODetalleSolicitud dto) {
        if (dto == null) {
            return null;
        }

        return new DetalleSolicitud(
                dto.getIdDetalleSolicitud(),
                dto.getIdEvento(),
                dto.getIdRecurso(),
                dto.getCategoriaSolicitada(),
                dto.getDescripcionSolicitud(),
                dto.getPreferencias(),
                dto.getCantidadEstimada(),
                dto.getObservaciones()
        );
    }

    public static DTODetalleSolicitud toDTO(DetalleSolicitud dominio) {
        if (dominio == null) {
            return null;
        }

        DTODetalleSolicitud dto = new DTODetalleSolicitud();
        dto.setIdDetalleSolicitud(dominio.id());
        dto.setIdEvento(dominio.idEvento());
        dto.setIdRecurso(dominio.idRecurso());
        dto.setCategoriaSolicitada(dominio.categoria());
        dto.setDescripcionSolicitud(dominio.descripcion());
        dto.setPreferencias(dominio.preferencias());
        dto.setCantidadEstimada(dominio.cantidad());
        dto.setObservaciones(dominio.observaciones());

        return dto;
    }
}

