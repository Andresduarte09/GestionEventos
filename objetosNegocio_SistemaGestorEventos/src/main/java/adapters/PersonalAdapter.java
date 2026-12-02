/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Personal;
import dto.DTOPersonal;

/**
 * 
 * @author Andres
 */
public final class PersonalAdapter {

    private PersonalAdapter() {
    }

    public static Personal toDomain(DTOPersonal dto) {
        if (dto == null) {
            return null;
        }

        return new Personal(
                dto.getIdEspecialidad(),
                dto.getEspecialidad(),
                dto.getCantidad(),
                dto.getHorasMontaje(),
                dto.getHorasOperacion(),
                dto.getHorasDesmontaje(),
                dto.getPrecioReferencia()
        );
    }

    public static DTOPersonal toDTO(Personal dominio) {
        if (dominio == null) {
            return null;
        }

        DTOPersonal dto = new DTOPersonal();
        dto.setIdEspecialidad(dominio.id());
        dto.setEspecialidad(dominio.especialidad());
        dto.setCantidad(dominio.cantidad());
        dto.setHorasMontaje(dominio.horasMontaje());
        dto.setHorasOperacion(dominio.horasOperacion());
        dto.setHorasDesmontaje(dominio.horasDesmontaje());
        dto.setPrecioReferencia(dominio.precioReferencia());

        return dto;
    }
}
