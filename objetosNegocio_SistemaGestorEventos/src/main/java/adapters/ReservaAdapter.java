/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Reserva;
import dto.DTOReserva;

/**
 * 
 * @author Andres
 */
public final class ReservaAdapter {

    private ReservaAdapter() {
    }

    public static Reserva toDomain(DTOReserva dto) {
        if (dto == null) {
            return null;
        }

        return new Reserva(
                dto.getIdReserva(),
                dto.getIdEvento(),
                dto.getFecha(),
                dto.getHoraInicio(),
                dto.getHoraFin(),
                dto.getEstado(),
                dto.getIdLocalEvento()
        );
    }

    public static DTOReserva toDTO(Reserva dominio) {
        if (dominio == null) {
            return null;
        }

        DTOReserva dto = new DTOReserva();
        dto.setIdReserva(dominio.id());
        dto.setIdEvento(dominio.idEvento());
        dto.setFecha(dominio.fecha());
        dto.setHoraInicio(dominio.horaInicio());
        dto.setHoraFin(dominio.horaFin());
        dto.setEstado(dominio.estado());
        dto.setIdLocalEvento(dominio.idLocalEvento());

        return dto;
    }
}
