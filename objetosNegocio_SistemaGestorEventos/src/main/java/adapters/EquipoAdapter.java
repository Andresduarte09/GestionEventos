/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Equipo;
import dto.DTOEquipo;

/**
 * 
 * @author Andres
 */
public final class EquipoAdapter {

    private EquipoAdapter() {
    }

    public static Equipo toDomain(DTOEquipo dto) {
        if (dto == null) {
            return null;
        }

        return new Equipo(
                dto.getIdEquipo(),
                dto.getNombre(),
                dto.getDisponibilidad(),
                dto.getCantidadSeleccionada(),
                dto.getPrecioReferencia()
        );
    }

    public static DTOEquipo toDTO(Equipo dominio) {
        if (dominio == null) {
            return null;
        }

        DTOEquipo dto = new DTOEquipo();
        dto.setIdEquipo(dominio.id());
        dto.setNombre(dominio.nombre());
        dto.setDisponibilidad(dominio.disponibilidad());
        dto.setCantidadSeleccionada(dominio.cantidadSeleccionada());
        dto.setPrecioReferencia(dominio.precioReferencia());

        return dto;
    }
}