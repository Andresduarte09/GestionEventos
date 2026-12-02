/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Propuesta;
import dto.DTOPropuesta;

/**
 * 
 * @author Andres
 */
public final class PropuestaAdapter {

    private PropuestaAdapter() {
    }

    public static Propuesta toDomain(DTOPropuesta dto) {
        if (dto == null) {
            return null;
        }

        return new Propuesta(
                dto.getIdPropuesta(),
                dto.getIdEvento(),
                dto.getFolio(),
                dto.getHorarioMontaje(),
                dto.getHorarioDesmontaje(),
                dto.getComentarios(),
                dto.getEstadoFolio(),
                InventarioAdapter.toDomain(dto.getInventario())
        );
    }

    public static DTOPropuesta toDTO(Propuesta dominio) {
        if (dominio == null) {
            return null;
        }

        DTOPropuesta dto = new DTOPropuesta();
        dto.setIdPropuesta(dominio.id());
        dto.setIdEvento(dominio.idEvento());
        dto.setFolio(dominio.folio());
        dto.setHorarioMontaje(dominio.horarioMontaje());
        dto.setHorarioDesmontaje(dominio.horarioDesmontaje());
        dto.setComentarios(dominio.comentarios());
        dto.setEstadoFolio(dominio.estado());
        dto.setInventario(InventarioAdapter.toDTO(dominio.inventario()));

        return dto;
    }
}
