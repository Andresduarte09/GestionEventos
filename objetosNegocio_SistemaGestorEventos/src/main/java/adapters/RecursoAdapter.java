/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Recurso;
import dto.DTORecurso;

/**
 * 
 * @author Andres
 */
public final class RecursoAdapter {

    private RecursoAdapter() {
    }

    public static Recurso toDomain(DTORecurso dto) {
        if (dto == null) {
            return null;
        }

        return new Recurso(
                dto.getIdRecurso(),
                dto.getNombre(),
                dto.getDescripcion(),
                dto.getCapacidad(),
                dto.getPrecioReferencia(),
                dto.getUnidadCapacidad(),
                dto.getTipoRecurso(),
                dto.getUnidadMedida(),
                dto.getEstadoEnCatalogo()
        );
    }

    public static DTORecurso toDTO(Recurso dominio) {
        if (dominio == null) {
            return null;
        }

        return new DTORecurso(
                dominio.id(),
                dominio.nombre(),
                dominio.descripcion(),
                dominio.capacidad(),
                dominio.precioReferencia(),
                dominio.unidadCapacidad(),
                dominio.tipo(),
                dominio.unidadMedida(),
                dominio.estado()
        );
    }
}
