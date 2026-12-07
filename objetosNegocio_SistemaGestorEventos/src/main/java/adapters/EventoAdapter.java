/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.DetalleSolicitud;
import modelo.Evento;
import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Andres
 */
public final class EventoAdapter {

    private EventoAdapter() {
    }
    
    
    public static Evento toDomain(DTOEvento dto) {
        if (dto == null) {
            return null;
        }

        List<DetalleSolicitud> detalles = new ArrayList<>();

        if (dto.getDetallesSolicitud() != null) {
            for (DTODetalleSolicitud detalleDTO : dto.getDetallesSolicitud()) {
                detalles.add(DetalleSolicitudAdapter.toDomain(detalleDTO));
            }
        }

        return new Evento(
                dto.getIdEvento(),
                dto.getIdCliente(),
                dto.getTipoEvento(),
                dto.getFechaEvento(),
                dto.getUbicacion(),
                dto.getFechaRegistro(),
                dto.getNumAsistentes(),
                dto.getNecesidadesIniciales(),
                dto.getHoraInicio(),
                dto.getHoraFin(),
                dto.getObservaciones(),
                dto.getEstadoAtencion(),
                dto.getIdLocalEvento(),
                List.copyOf(detalles)
        );
    }

    public static DTOEvento toDTO(Evento dominio) {
        if (dominio == null) {
            return null;
        }

        DTOEvento dto = new DTOEvento();
        dto.setIdEvento(dominio.id());
        dto.setIdCliente(dominio.idCliente());
        dto.setTipoEvento(dominio.tipo());
        dto.setFechaEvento(dominio.fecha());
        dto.setUbicacion(dominio.ubicacion());
        dto.setFechaRegistro(dominio.fechaRegistro());
        dto.setNumAsistentes(dominio.numeroAsistentes());
        dto.setNecesidadesIniciales(dominio.necesidadesIniciales());
        dto.setHoraInicio(dominio.horaInicio());
        dto.setHoraFin(dominio.horaFin());
        dto.setObservaciones(dominio.observaciones());
        dto.setEstadoAtencion(dominio.estadoAtencion());
        dto.setIdLocalEvento(dominio.idLocalEvento());

        List<DTODetalleSolicitud> detalles = new ArrayList<>();

        if (dominio.detalles() != null) {
            for (DetalleSolicitud detalle : dominio.detalles()) {
                detalles.add(DetalleSolicitudAdapter.toDTO(detalle));
            }
        }

        dto.setDetallesSolicitud(detalles);
        return dto;
    }
}
