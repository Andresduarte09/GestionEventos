/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.ConceptoCotizacion;
import modelo.OrdenServicio;
import modelo.Servicio;
import dto.DTOConceptoCotizacion;
import dto.DTOOrdenServicio;
import dto.DTOServicio;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Andres
 */
public final class OrdenServicioAdapter {

    private OrdenServicioAdapter() {
    }

    public static OrdenServicio toDomain(DTOOrdenServicio dto) {
        if (dto == null) {
            return null;
        }

        List<Servicio> servicios = new ArrayList<>();
        if (dto.getServiciosAutorizados() != null) {
            for (DTOServicio servicio : dto.getServiciosAutorizados()) {
                servicios.add(ServicioAdapter.toDomain(servicio));
            }
        }

        List<ConceptoCotizacion> conceptos = new ArrayList<>();
        if (dto.getConceptosAutorizados() != null) {
            for (DTOConceptoCotizacion concepto : dto.getConceptosAutorizados()) {
                conceptos.add(ConceptoCotizacionAdapter.toDomain(concepto));
            }
        }

        return new OrdenServicio(
                dto.getIdOrden(),
                dto.getIdEvento(),
                dto.getIdCotizacion(),
                dto.getIdVersion(),
                dto.getFechaGeneracion(),
                dto.getFechaEvento(),
                dto.getHoraInicioEvento(),
                dto.getHoraFinEvento(),
                dto.getHorarioMontaje(),
                dto.getHorarioDesmontaje(),
                dto.getComentariosPropuesta(),
                dto.getUbicacionEvento(),
                dto.getIdLocalEvento(),
                dto.getNumAsistentes(),
                dto.getSubtotal(),
                dto.getPorcentajeDescuento(),
                dto.getImporteDescuento(),
                dto.getImporteIVA(),
                dto.getTotal(),
                List.copyOf(servicios),
                List.copyOf(conceptos)
        );
    }

    public static DTOOrdenServicio toDTO(OrdenServicio dominio) {
        if (dominio == null) {
            return null;
        }

        List<DTOServicio> servicios = new ArrayList<>();
        if (dominio.serviciosAutorizados() != null) {
            for (Servicio servicio : dominio.serviciosAutorizados()) {
                servicios.add(ServicioAdapter.toDTO(servicio));
            }
        }

        List<DTOConceptoCotizacion> conceptos = new ArrayList<>();
        if (dominio.conceptosAutorizados() != null) {
            for (ConceptoCotizacion concepto : dominio.conceptosAutorizados()) {
                conceptos.add(ConceptoCotizacionAdapter.toDTO(concepto));
            }
        }

        DTOOrdenServicio dto = new DTOOrdenServicio(
                dominio.id(),
                dominio.idEvento(),
                dominio.idCotizacion(),
                dominio.fechaGeneracion(),
                servicios
        );

        dto.setIdVersion(dominio.idVersion());
        dto.setConceptosAutorizados(conceptos);

        if (dominio.fechaEvento() != null
                || dominio.horaInicioEvento() != null
                || dominio.horaFinEvento() != null) {
            dto.setCondiciones(
                    DetalleCotizacionAdapter.toDTO(
                            new modelo.DetalleCotizacion(
                                    0,
                                    dominio.idVersion(),
                                    dominio.idEvento(),
                                    dominio.horarioMontaje(),
                                    dominio.fechaEvento(),
                                    dominio.horaInicioEvento(),
                                    dominio.horaFinEvento(),
                                    dominio.horarioDesmontaje(),
                                    dominio.comentariosPropuesta(),
                                    dominio.idLocalEvento(),
                                    dominio.numeroAsistentes(),
                                    null,
                                    dominio.ubicacionEvento(),
                                    dominio.subtotal(),
                                    List.of(),
                                    List.copyOf(dominio.conceptosAutorizados())
                            )
                    )
            );
        }

        dto.setImportes(
                dominio.subtotal(),
                dominio.porcentajeDescuento(),
                dominio.importeDescuento(),
                dominio.importeIVA(),
                dominio.total()
        );

        return dto;
    }
}
