package control;

import java.util.List;
import objetosDTO.*;
import coordinadorAplicacion.coordinadorAplicacion;
import validaciones.Validaciones;

/**
 * Controla el caso de uso Asignar Personal a Evento desde presentación.
 * @author Andre
 */
public class controlPresentacion {
    private final coordinadorAplicacion coordinador = new coordinadorAplicacion();
    private final Validaciones validacion = new Validaciones();

    /**
     * Consulta todos los eventos registrados.
     * @return lista de eventos registrados
     */
    public List<DTOEvento> consultarEventos() {
        return coordinador.consultarEventos();
    }

    /**
     * Busca un evento por su folio.
     * @param folio folio ingresado por el usuario
     * @return evento encontrado en una lista o lista vacía si no existe
     * @throws IllegalArgumentException si el folio es inválido
     */
    public List<DTOEvento> consultarEventos(String folio) {
        if (folio == null || folio.isBlank()) {
            return consultarEventos();
        }

        folio = folio.trim();
        if (!validacion.validarFolio(folio)) {
            throw new IllegalArgumentException("Ingresa un folio numérico válido.");
        }

        DTOEvento evento = coordinador.consultarEvento(Integer.parseInt(folio));
        return evento == null ? List.of() : List.of(evento);
    }

    /**
     * Consulta el evento seleccionado para abrir su asignación.
     * @param idEvento identificador del evento seleccionado
     * @return evento seleccionado o null si no existe
     */
    public DTOEvento abrirAsignacion(int idEvento) {
        if (!validacion.validarIdEvento(idEvento)) {
            return null;
        }
        return coordinador.consultarEvento(idEvento);
    }

    /**
     * Consulta el personal disponible para la especialidad seleccionada.
     * @param idEvento identificador del evento
     * @param especialidad especialidad seleccionada
     * @return lista de personal disponible
     */
    public List<DTOPersonal> consultarPersonalDisponible(int idEvento, String especialidad) {
        if (!validacion.validarIdEvento(idEvento) || especialidad == null || especialidad.isBlank()) {
            return List.of();
        }
        return coordinador.consultarPersonalDisponible(idEvento, especialidad);
    }

    /**
     * Comprueba la cobertura del personal seleccionado.
     * @param idEvento identificador del evento
     * @param personalSeleccionado personal seleccionado
     * @return true si se cubren todos los requerimientos
     */
    public boolean solicitarResumen(int idEvento, List<DTOPersonal> personalSeleccionado) {
        return coordinador.validarCobertura(idEvento, personalSeleccionado);
    }

    /**
     * Valida y guarda las asignaciones del personal seleccionado.
     * @param idEvento identificador del evento
     * @param personalSeleccionado personal seleccionado
     * @return lista de asignaciones registradas
     * @throws IllegalArgumentException si la selección es inválida
     */
    public List<DTOAsignacionPersonal> guardarAsignacion(int idEvento, List<DTOPersonal> personalSeleccionado) {
        if (!validacion.validarIdEvento(idEvento) || personalSeleccionado == null || personalSeleccionado.stream().anyMatch(p -> p == null)) {
            throw new IllegalArgumentException("Selección inválida.");
        }

        List<Integer> idsPersonal = personalSeleccionado.stream().map(DTOPersonal::getIdPersonal).toList();
        if (!validacion.validarSeleccionPersonal(idsPersonal)) {
            throw new IllegalArgumentException("Selección de personal inválida.");
        }

        List<DTOAsignacionPersonal> asignaciones = personalSeleccionado.stream().map(p -> new DTOAsignacionPersonal(0, idEvento, p.getIdPersonal(), p.getEspecialidad())).toList();
        return coordinador.guardarAsignacion(idEvento, asignaciones);
    }

    /**
     * Consulta las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return lista de especialidades requeridas
     */
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return coordinador.consultarEspecialidadesRequeridas(idEvento);
    }
}
