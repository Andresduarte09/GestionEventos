package subsistemaInfraestructura.dto;

import dto.DTORecurso;

public record DTORecursoProveedor(
        int idRecursoProveedor, 
        String nombre, 
        String descripcion,
        int capacidad, 
        float precioReferencia,
        String unidadCapacidad, 
        String tipoRecurso,
        String unidadMedida,
        String estadoEnCatalogo) {
    public DTORecursoProveedor {
        if (idRecursoProveedor <= 0 || nombre == null || nombre.isBlank() || capacidad < 0
                || !Float.isFinite(precioReferencia) || precioReferencia < 0
                || descripcion == null || unidadCapacidad == null || tipoRecurso == null
                || unidadMedida == null || estadoEnCatalogo == null) {
            throw new IllegalArgumentException("Recurso externo inválido");
        }
    }

    public DTORecurso aDTORecurso() {
        return new DTORecurso(idRecursoProveedor, nombre, descripcion, capacidad, precioReferencia,
                unidadCapacidad, tipoRecurso, unidadMedida, estadoEnCatalogo);
    }
}
