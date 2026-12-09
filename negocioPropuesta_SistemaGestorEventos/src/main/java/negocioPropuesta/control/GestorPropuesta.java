package negocioPropuesta.control;

import dto.*;
import java.util.List;
import negocioEvento.interfaces.ISubsistemaEvento;
import interfaces.IConfigPropuestaBO;
import interfaces.IPropuestaBO;

/**
 * Clase encargada de coordinar las operaciones de configuración,
 * validación, almacenamiento y envío de propuestas a cotización.
 * @author Andre
 */
public class GestorPropuesta {
    private int idEventoActual;
    private final IConfigPropuestaBO configPropuestaBO;
    private final IPropuestaBO propuestaBO;
    private final ISubsistemaEvento subsistemaEvento;

    /**
     * Constructor del gestor de propuestas.
     * @param configPropuestaBO Objeto de negocio para consultar recursos.
     * @param propuestaBO Objeto de negocio para administrar propuestas.
     * @param subsistemaEvento Subsistema para consultar eventos y reservas.
     */
    public GestorPropuesta(IConfigPropuestaBO configPropuestaBO, IPropuestaBO propuestaBO, ISubsistemaEvento subsistemaEvento) {
        this.configPropuestaBO = configPropuestaBO;
        this.propuestaBO = propuestaBO;
        this.subsistemaEvento = subsistemaEvento;
    }

    /**
     * Obtiene el identificador del evento actual.
     * @return Identificador del evento actual.
     */
    public int getIdEventoActual() {
        return idEventoActual;
    }

    /**
     * Solicita los servicios disponibles y recupera su selección.
     * @return Lista de servicios con su estado de selección.
     */
    public List<DTOServicio> solicitarServicios() {
        List<DTOServicio> servicios = configPropuestaBO.consultarServicios();
        DTOInventario seleccion = capturarSeleccionActual();
        for (DTOServicio servicio : servicios) {
            servicio.setSeleccionado(seleccion.getServicios().stream().anyMatch(s -> s.getIdServicio() == servicio.getIdServicio()));
        }
        return servicios;
    }

    /**
     * Solicita los equipos disponibles y sus cantidades seleccionadas.
     * @return Lista de equipos internos y externos.
     */
    public List<DTOEquipo> solicitarEquipos() {
        DTOInventario seleccion = capturarSeleccionActual();
        List<DTOEquipo> equipos = configPropuestaBO.aplicarSeleccionEquipos(configPropuestaBO.consultarEquipos(), seleccion);
        for (DTOEquipo elegido : seleccion.getEquipos()) {
            if (equipos.stream().noneMatch(e -> e.getIdEquipo() == elegido.getIdEquipo())) {
                elegido.setDisponibilidad(0);
                equipos.add(elegido);
            }
        }
        return equipos;
    }

    /**
     * Solicita el personal disponible y sus cantidades seleccionadas.
     * @return Lista de personal operativo.
     */
    public List<DTOPersonal> solicitarPersonal() {
        List<DTOPersonal> personal = configPropuestaBO.consultarPersonal();
        DTOInventario seleccion = capturarSeleccionActual();
        for (DTOPersonal persona : personal) {
            for (DTOPersonal elegido : seleccion.getPersonal()) {
                if (persona.getIdEspecialidad() == elegido.getIdEspecialidad()) {
                    persona.setCantidad(elegido.getCantidad());
                }
            }
        }
        return personal;
    }

    /**
     * Verifica la disponibilidad de los recursos seleccionados.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos están disponibles.
     */
    public boolean verificarSeleccion(DTOInventario seleccion) {
        return configPropuestaBO.verificarDisponibilidad(seleccion);
    }

    /**
     * Establece el evento actual y obtiene su resumen de recursos.
     * @param idEvento Identificador del evento.
     * @return Inventario con los recursos seleccionados.
     */
    public DTOInventario obtenerResumen(int idEvento) {
        DTOInventario resumen = propuestaBO.consultarSeleccion(idEvento);
        idEventoActual = idEvento;
        return resumen;
    }

    /**
     * Actualiza el estado de selección de un servicio.
     * @param idServicio Identificador del servicio.
     * @param seleccionado Estado de selección.
     * @throws IllegalArgumentException Si el servicio no existe.
     */
    public void seleccionarServicios(int idServicio, boolean seleccionado) {
        for (DTOServicio servicio : configPropuestaBO.consultarServicios()) {
            if (servicio.getIdServicio() == idServicio) {
                servicio.setSeleccionado(seleccionado);
                DTOInventario cambios = new DTOInventario();
                cambios.getServicios().add(servicio);
                propuestaBO.actualizarSeleccion(idEventoActual, cambios);
                return;
            }
        }
        throw new IllegalArgumentException("Servicio inexistente.");
    }

    /**
     * Actualiza la cantidad seleccionada de un equipo.
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si se actualizó la selección.
     */
    public boolean seleccionarEquipos(int idEquipo, int cantidad) {
        if (cantidad < 0) {
            return false;
        }
        // Permite retirar equipos que ya no aparecen en el catálogo.
        if (cantidad == 0) {
            for (DTOEquipo equipo : capturarSeleccionActual().getEquipos()) {
                if (equipo.getIdEquipo() == idEquipo) {
                    equipo.setCantidadSeleccionada(0);
                    DTOInventario cambios = new DTOInventario();
                    cambios.getEquipos().add(equipo);
                    propuestaBO.actualizarSeleccion(idEventoActual, cambios);
                    return true;
                }
            }
        }
        for (DTOEquipo equipo : configPropuestaBO.consultarEquipos()) {
            if (equipo.getIdEquipo() == idEquipo && cantidad <= equipo.getDisponibilidad()) {
                equipo.setCantidadSeleccionada(cantidad);
                DTOInventario cambios = new DTOInventario();
                cambios.getEquipos().add(equipo);
                propuestaBO.actualizarSeleccion(idEventoActual, cambios);
                return true;
            }
        }
        return false;
    }

    /**
     * Actualiza la cantidad seleccionada de una especialidad.
     * @param idPersonal Identificador de la especialidad.
     * @param cantidad Cantidad de personal solicitada.
     * @return true si se actualizó la selección.
     */
    public boolean seleccionarPersonal(int idPersonal, int cantidad) {
        if (cantidad < 0) {
            return false;
        }
        for (DTOPersonal personal : configPropuestaBO.consultarPersonal()) {
            if (personal.getIdEspecialidad() == idPersonal) {
                personal.setCantidad(cantidad);
                DTOInventario cambios = new DTOInventario();
                cambios.getPersonal().add(personal);
                propuestaBO.actualizarSeleccion(idEventoActual, cambios);
                return true;
            }
        }
        return false;
    }

    /**
     * Verifica si existen servicios seleccionados.
     * @return true si existen servicios seleccionados.
     */
    public boolean verificarSeleccionServicios() {
        return !capturarSeleccionActual().getServicios().isEmpty();
    }

    /**
     * Verifica si existen equipos seleccionados.
     * @return true si existen equipos seleccionados.
     */
    public boolean verificarSeleccionEquipo() {
        return !capturarSeleccionActual().getEquipos().isEmpty();
    }

    /**
     * Verifica si existe personal seleccionado.
     * @return true si existe personal seleccionado.
     */
    public boolean verificarSeleccionPersonal() {
        return !capturarSeleccionActual().getPersonal().isEmpty();
    }

    /**
     * Valida que la cantidad solicitada de un equipo sea positiva
     * y no supere su disponibilidad.
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si la cantidad es válida.
     */
    public boolean validarCantidadEquipo(int idEquipo, int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        for (DTOEquipo equipo : solicitarEquipos()) {
            if (equipo.getIdEquipo() == idEquipo) {
                return cantidad <= equipo.getDisponibilidad();
            }
        }
        return false;
    }

    /**
     * Valida y guarda la propuesta para su posterior cotización.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales.
     * @return Cotización pendiente con el identificador de la propuesta.
     * @throws IllegalStateException Si la selección o el local no son válidos.
     * @throws IllegalArgumentException Si los horarios no son válidos.
     */
    public DTOCotizacion enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios) {
        DTOInventario seleccion = capturarSeleccionActual();
        if (seleccion.getServicios().isEmpty()) {
            throw new IllegalStateException("Selecciona al menos un servicio para cotizar.");
        }
        if (seleccion.getEquipos().isEmpty()) {
            throw new IllegalStateException("Selecciona al menos un equipo para cotizar.");
        }
        if (seleccion.getPersonal().isEmpty()) {
            throw new IllegalStateException("Selecciona al menos un personal para cotizar.");
        }
        DTOEvento evento = subsistemaEvento.consultarInformacionEvento(idEventoActual);
        configPropuestaBO.validarHorario(horarioMontaje, horarioDesmontaje, evento, seleccion);
        if (!verificarDisponibilidadLocal(idEventoActual)) {
            throw new IllegalStateException("El local no está disponible.");
        }
        DTOPropuesta propuesta = guardarPropuestaActual(null, horarioMontaje, horarioDesmontaje, comentarios);
        propuesta = propuestaBO.guardar(propuesta);
        if (propuesta == null || propuesta.getIdPropuesta() <= 0) {
            throw new IllegalStateException("No se pudo guardar la propuesta.");
        }
        DTOCotizacion cotizacion = new DTOCotizacion();
        cotizacion.setIdPropuesta(propuesta.getIdPropuesta());
        return cotizacion;
    }

    /**
     * Actualiza los recursos de la propuesta utilizando los datos
     * del catálogo y conservando los recursos que no fueron modificados.
     * @param cambios Inventario con los cambios solicitados.
     * @return Propuesta temporal actualizada.
     * @throws IllegalArgumentException Si los recursos no están disponibles.
     * @throws IllegalStateException Si no existe un evento actual.
     */
    public DTOPropuesta actualizarPropuesta(DTOInventario cambios) {
        if (!verificarSeleccion(cambios)) {
            throw new IllegalArgumentException("Los recursos seleccionados no están disponibles.");
        }
        DTOInventario anterior = capturarSeleccionActual();
        DTOInventario normalizados = configPropuestaBO.normalizarCambios(cambios, anterior);
        if (!verificarSeleccion(normalizados)) {
            throw new IllegalArgumentException("Los recursos seleccionados no están disponibles.");
        }
        propuestaBO.actualizarSeleccion(idEventoActual, normalizados);
        return guardarPropuestaActual(null, null, null, "");
    }

    /**
     * Consulta una propuesta mediante su identificador.
     * @param idPropuesta Identificador de la propuesta.
     * @return Propuesta encontrada o null si no existe.
     */
    public DTOPropuesta consultarPropuesta(int idPropuesta) {
        return propuestaBO.consultar(idPropuesta);
    }

    /**
     * Consulta los recursos asociados a una propuesta guardada.
     * @param idPropuesta Identificador de la propuesta.
     * @return Inventario de la propuesta o null si no existe.
     */
    public DTOInventario consultarRecursosPropuesta(int idPropuesta) {
        DTOPropuesta propuesta = propuestaBO.consultar(idPropuesta);
        return propuesta == null ? null : propuesta.getInventario();
    }

    /**
     * Prepara la propuesta actual para su posterior almacenamiento.
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales.
     * @return Propuesta preparada para guardar.
     * @throws IllegalStateException Si el evento o los recursos no son válidos.
     */
    public DTOPropuesta guardarPropuestaActual(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios) {
        DTOInventario seleccion = capturarSeleccionActual();
        if (!verificarSeleccion(seleccion)) {
            throw new IllegalStateException("Los recursos seleccionados no están disponibles.");
        }
        return propuestaBO.crearPropuesta(idEventoActual, folio, horarioMontaje, horarioDesmontaje, comentarios, seleccion);
    }

    /**
     * Recupera los recursos seleccionados para el evento actual.
     * @return Inventario con los recursos seleccionados.
     * @throws IllegalStateException Si no se ha establecido un evento.
     */
    private DTOInventario capturarSeleccionActual() {
        if (idEventoActual <= 0) {
            throw new IllegalStateException("No se ha establecido un evento.");
        }
        return propuestaBO.consultarSeleccion(idEventoActual);
    }

    /**
     * Verifica la disponibilidad del local en la fecha del evento.
     * @param idEventoActual Identificador del evento.
     * @return true si el local se encuentra disponible.
     */
    private boolean verificarDisponibilidadLocal(int idEventoActual) {
        DTOEvento actual = subsistemaEvento.consultarInformacionEvento(idEventoActual);
        if (actual == null || actual.getIdLocalEvento() <= 0 || actual.getFechaEvento() == null) {
            return false;
        }
        for (DTOReserva reserva : subsistemaEvento.consultarReservas(actual.getFechaEvento())) {
            if (reserva.getIdEvento() == actual.getIdEvento()) {
                continue;
            }
            if (reserva.getIdLocalEvento() == actual.getIdLocalEvento()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Consulta los inventarios y recupera las selecciones
     * correspondientes al evento actual.
     * @return Lista de inventarios con los recursos seleccionados.
     */
    public List<DTOInventario> consultarInventariosDisponibles() {
        List<DTOInventario> inventarios = configPropuestaBO.consultarInventarios();
        DTOInventario seleccion = capturarSeleccionActual();
        for (DTOInventario inventario : inventarios) {
            configPropuestaBO.aplicarSeleccionEquipos(inventario.getEquipos(), seleccion);
            for (DTOServicio servicio : inventario.getServicios()) {
                servicio.setSeleccionado(seleccion.getServicios().stream().anyMatch(s -> s.getIdServicio() == servicio.getIdServicio()));
            }
            for (DTOPersonal personal : inventario.getPersonal()) {
                for (DTOPersonal elegido : seleccion.getPersonal()) {
                    if (personal.getIdEspecialidad() == elegido.getIdEspecialidad()) {
                        personal.setCantidad(elegido.getCantidad());
                    }
                }
            }
        }
        return inventarios;
    }

    /**
     * Consulta los equipos externos y sus cantidades seleccionadas.
     * @return Lista de equipos externos.
     */
    public List<DTOEquipo> consultarEquiposExternos() {
        return configPropuestaBO.aplicarSeleccionEquipos(configPropuestaBO.consultarEquiposExternos(), capturarSeleccionActual());
    }

    /**
     * Busca equipos externos y recupera sus cantidades seleccionadas.
     * @param texto Nombre o texto de búsqueda.
     * @return Lista de equipos encontrados.
     */
    public List<DTOEquipo> buscarEquiposExternos(String texto) {
        return configPropuestaBO.aplicarSeleccionEquipos(configPropuestaBO.buscarEquiposExternos(texto), capturarSeleccionActual());
    }
}