/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.ConceptoCotizacion;
import modelo.DetalleCotizacion;
import modelo.Inventario;
import dto.DTOConceptoCotizacion;
import dto.DTODetalleCotizacion;
import dto.DTOInventario;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Andres
 */
public final class DetalleCotizacionAdapter {

    private DetalleCotizacionAdapter() {
    }

    public static DetalleCotizacion toDomain(DTODetalleCotizacion dto) {
        if (dto == null) {
            return null;
        }

        List<Inventario> inventarios = new ArrayList<>();
        if (dto.getInventario() != null) {
            for (DTOInventario inventario : dto.getInventario()) {
                inventarios.add(InventarioAdapter.toDomain(inventario));
            }
        }

        List<ConceptoCotizacion> conceptos = new ArrayList<>();
        if (dto.getConceptos() != null) {
            for (DTOConceptoCotizacion concepto : dto.getConceptos()) {
                conceptos.add(ConceptoCotizacionAdapter.toDomain(concepto));
            }
        }

        return new DetalleCotizacion(
                dto.getID(),
                dto.getIdVersion(),
                dto.getIdEvento(),
                dto.getHorarioFases(),
                dto.getFechaEvento(),
                dto.getHoraInicioEvento(),
                dto.getHoraFinEvento(),
                dto.getHorarioDesmontaje(),
                dto.getComentariosPropuesta(),
                dto.getIdLocalEvento(),
                dto.getNumAsistentes(),
                dto.getTipoEvento(),
                dto.getUbicacionEvento(),
                dto.getImporte(),
                List.copyOf(inventarios),
                List.copyOf(conceptos)
        );
    }

    public static DTODetalleCotizacion toDTO(DetalleCotizacion dominio) {
        if (dominio == null) {
            return null;
        }

        DTODetalleCotizacion dto = new DTODetalleCotizacion();
        dto.setID(dominio.id());
        dto.setIdVersion(dominio.idVersion());
        dto.setIdEvento(dominio.idEvento());
        dto.setHorarioFases(dominio.horarioFases());
        dto.setFechaEvento(dominio.fechaEvento());
        dto.setHoraInicioEvento(dominio.horaInicioEvento());
        dto.setHoraFinEvento(dominio.horaFinEvento());
        dto.setHorarioDesmontaje(dominio.horarioDesmontaje());
        dto.setComentariosPropuesta(dominio.comentariosPropuesta());
        dto.setIdLocalEvento(dominio.idLocalEvento());
        dto.setNumAsistentes(dominio.numeroAsistentes());
        dto.setTipoEvento(dominio.tipoEvento());
        dto.setUbicacionEvento(dominio.ubicacionEvento());
        dto.setImporte(dominio.importe());

        List<DTOInventario> inventarios = new ArrayList<>();
        if (dominio.inventarios() != null) {
            for (Inventario inventario : dominio.inventarios()) {
                inventarios.add(InventarioAdapter.toDTO(inventario));
            }
        }
        dto.setInventario(inventarios);

        List<DTOConceptoCotizacion> conceptos = new ArrayList<>();
        if (dominio.conceptos() != null) {
            for (ConceptoCotizacion concepto : dominio.conceptos()) {
                conceptos.add(ConceptoCotizacionAdapter.toDTO(concepto));
            }
        }
        dto.setConceptos(conceptos);

        return dto;
    }
}
