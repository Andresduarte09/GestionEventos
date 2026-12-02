/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Servicio;
import dto.DTOServicio;

/**
 * 
 * @author Andres
 */
public final class ServicioAdapter {

    private ServicioAdapter() {
    }

    public static Servicio toDomain(DTOServicio dto) {
        if (dto == null) {
            return null;
        }

        return new Servicio(
                dto.getIdServicio(),
                dto.getNombre(),
                dto.getDescripcion(),
                dto.isSeleccionado(),
                dto.getObservaciones(),
                dto.getPrecioReferencia()
        );
    }

    public static DTOServicio toDTO(Servicio dominio) {
        if (dominio == null) {
            return null;
        }

        DTOServicio dto = new DTOServicio();
        dto.setIdServicio(dominio.id());
        dto.setNombre(dominio.nombre());
        dto.setDescripcion(dominio.descripcion());
        dto.setSeleccionado(dominio.seleccionado());
        dto.setObservaciones(dominio.observaciones());
        dto.setPrecioReferencia(dominio.precioReferencia());

        return dto;
    }
}
