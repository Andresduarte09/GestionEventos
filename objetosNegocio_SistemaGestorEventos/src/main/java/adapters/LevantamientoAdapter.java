/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Levantamiento;
import dto.DTOLevantamiento;

/**
 * 
 * @author Andres
 */
public final class LevantamientoAdapter {

    private LevantamientoAdapter() {
    }

    public static Levantamiento toDomain(DTOLevantamiento dto) {
        if (dto == null) {
            return null;
        }

        return new Levantamiento(
                dto.getIdLevantamiento(),
                dto.getIdEvento(),
                dto.getFechaLevantamiento(),
                dto.getHorarioMontaje(),
                dto.getHorarioDesmontaje(),
                dto.getEstadoLevantamiento(),
                dto.getObservaciones()
        );
    }

    public static DTOLevantamiento toDTO(Levantamiento dominio) {
        if (dominio == null) {
            return null;
        }

        DTOLevantamiento dto = new DTOLevantamiento();
        dto.setIdLevantamiento(dominio.id());
        dto.setIdEvento(dominio.idEvento());
        dto.setFechaLevantamiento(dominio.fecha());
        dto.setHorarioMontaje(dominio.horaMontaje());
        dto.setHorarioDesmontaje(dominio.horaDesmontaje());
        dto.setEstadoLevantamiento(dominio.estado());
        dto.setObservaciones(dominio.observaciones());

        return dto;
    }
}
