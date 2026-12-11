package adapters;

import dto.DTOEjecucionEvento;
import modelo.EjecucionEvento;

/**
 * Convierte los datos de ejecución entre el DTO y el modelo de dominio.
 *
 * @author lui
 */
public final class EjecucionEventoAdapter {

    /** Evita la creación de instancias de esta clase utilitaria. */
    private EjecucionEventoAdapter() {
    }

    /**
     * Convierte un DTO de ejecución al modelo de dominio.
     *
     * @param dto datos transferidos desde la presentación o persistencia.
     * @return representación de dominio, o {@code null} si el DTO es nulo.
     */
    public static EjecucionEvento toDomain(DTOEjecucionEvento dto) {
        if (dto == null) {
            return null;
        }

        return new EjecucionEvento(
                dto.getIdEjecucion(),
                dto.getIdEvento(),
                dto.getIdOrden(),
                dto.getFechaReal(),
                dto.getHoraInicioReal(),
                dto.getHoraTerminoReal(),
                dto.getActividadesRealizadas(),
                dto.getIncidencias(),
                dto.getServiciosFaltantes(),
                dto.getObservacionesGenerales(),
                dto.getFechaRegistro()
        );
    }

    /**
     * Convierte el modelo de dominio a un DTO.
     *
     * @param dominio ejecución registrada en el modelo.
     * @return DTO equivalente, o {@code null} si el modelo es nulo.
     */
    public static DTOEjecucionEvento toDTO(EjecucionEvento dominio) {
        if (dominio == null) {
            return null;
        }

        DTOEjecucionEvento dto = new DTOEjecucionEvento();
        dto.setIdEjecucion(dominio.idEjecucion());
        dto.setIdEvento(dominio.idEvento());
        dto.setIdOrden(dominio.idOrden());
        dto.setFechaReal(dominio.fechaReal());
        dto.setHoraInicioReal(dominio.horaInicioReal());
        dto.setHoraTerminoReal(dominio.horaTerminoReal());
        dto.setActividadesRealizadas(dominio.actividadesRealizadas());
        dto.setIncidencias(dominio.incidencias());
        dto.setServiciosFaltantes(dominio.serviciosFaltantes());
        dto.setObservacionesGenerales(dominio.observacionesGenerales());
        dto.setFechaRegistro(dominio.fechaRegistro());
        return dto;
    }
}
