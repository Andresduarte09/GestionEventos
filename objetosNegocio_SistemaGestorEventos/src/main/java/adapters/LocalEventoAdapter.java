/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.LocalEvento;
import dto.DTOLocalEvento;

/**
 * 
 * @author Andres
 */
public final class LocalEventoAdapter {

    private LocalEventoAdapter() {
    }

    public static LocalEvento toDomain(DTOLocalEvento dto) {
        if (dto == null) {
            return null;
        }

        return new LocalEvento(
                dto.getIdLocalEvento(),
                dto.getNombreLocal(),
                dto.getTipoLocal(),
                dto.getDimensionesLugar(),
                dto.getDistribucionEspacios(),
                dto.getCondicionesAcceso(),
                dto.getRestriccionesLocal(),
                dto.getNecesidadesDetectadas(),
                dto.getCapacidad(),
                dto.getPrecioLocal(),
                dto.getImagen()
        );
    }

    public static DTOLocalEvento toDTO(LocalEvento dominio) {
        if (dominio == null) {
            return null;
        }

        DTOLocalEvento dto = new DTOLocalEvento();
        dto.setIdLocalEvento(dominio.id());
        dto.setNombreLocal(dominio.nombre());
        dto.setTipoLocal(dominio.tipo());
        dto.setDimensionesLugar(dominio.dimensiones());
        dto.setDistribucionEspacios(dominio.distribucion());
        dto.setCondicionesAcceso(dominio.condicionesAcceso());
        dto.setRestriccionesLocal(dominio.restricciones());
        dto.setNecesidadesDetectadas(dominio.necesidades());
        dto.setCapacidad(dominio.capacidad());
        dto.setPrecioLocal(dominio.precio());
        dto.setImagen(dominio.imagen());

        return dto;
    }
}
