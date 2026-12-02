package negocioPropuesta.control;

import negocioEvento.interfaces.IEventoBO;
import negocioEvento.interfaces.IReservaBO;
import negocioPropuesta.interfaces.IConfigPropuestaBO;
import negocioPropuesta.interfaces.IPropuestaBO;
import dto.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * Clase encargada de coordinar las operaciones de configuración,
 * validación, almacenamiento y envío de propuestas a cotización.
 *
 * @author Andre
 */
public class GestorPropuesta {

    private DTOInventario seleccionActual;
    private int idEventoActual;
    private final IConfigPropuestaBO configPropuestaBO;
    private final IPropuestaBO propuestaBO;
    private final IEventoBO eventoBO;
    private final IReservaBO reservaBO;

    /**
     * Constructor del gestor de propuestas.
     *
     * @param configPropuestaBO Objeto de negocio para consultar y validar recursos.
     * @param propuestaBO Objeto de negocio para administrar propuestas.
     * @param eventoBO Objeto de negocio para consultar eventos.
     * @param reservaBO Objeto de negocio para consultar reservas.
     */
    public GestorPropuesta(IConfigPropuestaBO configPropuestaBO, IPropuestaBO propuestaBO, IEventoBO eventoBO, IReservaBO reservaBO) {
        this.configPropuestaBO = configPropuestaBO;
        this.propuestaBO = propuestaBO;
        this.eventoBO = eventoBO;
        this.reservaBO = reservaBO;
    }

    /**
     * Obtiene el identificador del evento actual.
     *
     * @return Identificador del evento actual.
     */
    public int getIdEventoActual() {
        return idEventoActual;
    }

    /**
     * Solicita los servicios disponibles y recupera su estado de selección.
     *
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
     * Solicita los equipos internos y externos con sus cantidades seleccionadas.
     *
     * @return Lista de equipos correspondientes al catálogo y la selección actual.
     */
    public List<DTOEquipo> solicitarEquipos() {
        List<DTOEquipo> equipos = aplicarSeleccionEquipos(configPropuestaBO.consultarEquipos());

        for (DTOEquipo elegido : capturarSeleccionActual().getEquipos()) {
            if (equipos.stream().noneMatch(e -> e.getIdEquipo() == elegido.getIdEquipo())) {
                elegido.setDisponibilidad(0);
                equipos.add(elegido);
            }
        }
        return equipos;
    }

    /**
     * Solicita el personal disponible y recupera las cantidades seleccionadas.
     *
     * @return Lista de personal con sus cantidades seleccionadas.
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
     * Verifica la disponibilidad de los recursos de una selección.
     *
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos están disponibles, false en caso contrario.
     */
    public boolean verificarSeleccion(DTOInventario seleccion) {
        return configPropuestaBO.verificarDisponibilidad(seleccion);
    }

    /**
     * Establece el evento actual y obtiene el resumen de sus recursos.
     *
     * @param idEvento Identificador del evento.
     * @return Inventario con los recursos seleccionados.
     */
    public DTOInventario obtenerResumen(int idEvento) {
        DTOInventario resumen = propuestaBO.consultarSeleccion(idEvento);
        idEventoActual = idEvento;
        seleccionActual = resumen;
        return propuestaBO.consultarSeleccion(idEvento);
    }

    /**
     * Actualiza el estado de selección de un servicio.
     *
     * @param idServicio Identificador del servicio.
     * @param seleccionado Estado de selección del servicio.
     * @throws IllegalArgumentException Si el servicio no existe.
     */
    public void seleccionarServicios(int idServicio, boolean seleccionado) {
        for (DTOServicio servicio : configPropuestaBO.consultarServicios()) {
            if (servicio.getIdServicio() == idServicio) {
                servicio.setSeleccionado(seleccionado);
                DTOInventario cambios = new DTOInventario();
                cambios.getServicios().add(servicio);
                aplicarCambios(cambios);
                return;
            }
        }
        throw new IllegalArgumentException("Servicio inexistente.");
    }

    /**
     * Actualiza la cantidad seleccionada de un equipo.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad que se desea seleccionar.
     * @return true si se actualizó la selección, false en caso contrario.
     */
    public boolean seleccionarEquipos(int idEquipo, int cantidad) {
        if (cantidad < 0) {
            return false;
        }

        // Permitir retirar equipos que ya no aparecen en el catálogo.
        if (cantidad == 0) {
            for (DTOEquipo equipo : capturarSeleccionActual().getEquipos()) {
                if (equipo.getIdEquipo() == idEquipo) {
                    equipo.setCantidadSeleccionada(0);
                    DTOInventario cambios = new DTOInventario();
                    cambios.getEquipos().add(equipo);
                    aplicarCambios(cambios);
                    return true;
                }
            }
        }

        for (DTOEquipo equipo : configPropuestaBO.consultarEquipos()) {
            if (equipo.getIdEquipo() == idEquipo && cantidad <= equipo.getDisponibilidad()) {
                equipo.setCantidadSeleccionada(cantidad);
                DTOInventario cambios = new DTOInventario();
                cambios.getEquipos().add(equipo);
                aplicarCambios(cambios);
                return true;
            }
        }
        return false;
    }

    /**
     * Actualiza la cantidad seleccionada de una especialidad de personal.
     *
     * @param idPersonal Identificador de la especialidad.
     * @param cantidad Cantidad de personal solicitada.
     * @return true si se actualizó la selección, false en caso contrario.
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
                aplicarCambios(cambios);
                return true;
            }
        }
        return false;
    }

    /**
     * Verifica si existen servicios seleccionados.
     *
     * @return true si existen servicios seleccionados, false en caso contrario.
     */
    public boolean verificarSeleccionServicios() {
        return !capturarSeleccionActual().getServicios().isEmpty();
    }

    /**
     * Verifica si existen equipos seleccionados.
     *
     * @return true si existen equipos seleccionados, false en caso contrario.
     */
    public boolean verificarSeleccionEquipo() {
        return !capturarSeleccionActual().getEquipos().isEmpty();
    }

    /**
     * Verifica si existe personal seleccionado.
     *
     * @return true si existe personal seleccionado, false en caso contrario.
     */
    public boolean verificarSeleccionPersonal() {
        return !capturarSeleccionActual().getPersonal().isEmpty();
    }

    /**
     * Valida que la cantidad solicitada de un equipo sea positiva
     * y no supere su disponibilidad.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si la cantidad es válida, false en caso contrario.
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
    *
    * @param horarioMontaje Horario de inicio del montaje.
    * @param horarioDesmontaje Horario de finalización del desmontaje.
    * @param comentarios Comentarios adicionales de la propuesta.
    * @return DTOCotizacion pendiente de cálculo con el identificador de la propuesta.
    */
   public DTOCotizacion enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios) {
       DTOInventario seleccion = capturarSeleccionActual();

       if (seleccion.getServicios().isEmpty()) {
           throw new IllegalStateException("Selecciona al menos un servicio para cotizar");
       }
       
       if (seleccion.getEquipos().isEmpty()){
           throw new IllegalStateException("Selecciona al menos un equipo para cotizar");
       }
       
       if (seleccion.getPersonal().isEmpty()){
           throw new IllegalStateException("Selecciona al menos un personal para cotizar");
       }

       validarHorario(horarioMontaje, horarioDesmontaje);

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
     * Actualiza los recursos seleccionados utilizando los datos del catálogo
     * y conservando los recursos que no fueron modificados.
     *
     * @param cambios Inventario con los cambios solicitados.
     * @return Propuesta temporal con los recursos actualizados.
     * @throws IllegalArgumentException Si los recursos solicitados no están disponibles.
     * @throws IllegalStateException Si no existe un evento actual o la selección completa deja de ser válida.
     */
    public DTOPropuesta actualizarPropuesta(DTOInventario cambios) {
        if (!verificarSeleccion(cambios)) {
            throw new IllegalArgumentException("Los recursos seleccionados no están disponibles.");
        }

        DTOInventario normalizados = new DTOInventario();

        if (cambios.getServicios() != null) {
            for (DTOServicio servicio : configPropuestaBO.consultarServicios()) {
                for (DTOServicio cambio : cambios.getServicios()) {
                    if (servicio.getIdServicio() == cambio.getIdServicio()) {
                        servicio.setSeleccionado(cambio.isSeleccionado());
                        normalizados.getServicios().add(servicio);
                    }
                }
            }
        }

        if (cambios.getEquipos() != null && !cambios.getEquipos().isEmpty()) {
            for (DTOEquipo equipo : configPropuestaBO.consultarEquipos()) {
                for (DTOEquipo cambio : cambios.getEquipos()) {
                    if (equipo.getIdEquipo() == cambio.getIdEquipo()) {
                        equipo.setCantidadSeleccionada(cambio.getCantidadSeleccionada());
                        normalizados.getEquipos().add(equipo);
                    }
                }
            }
        }

        if (cambios.getPersonal() != null) {
            for (DTOPersonal personal : configPropuestaBO.consultarPersonal()) {
                for (DTOPersonal cambio : cambios.getPersonal()) {
                    if (personal.getIdEspecialidad() == cambio.getIdEspecialidad()) {
                        personal.setCantidad(cambio.getCantidad());
                        normalizados.getPersonal().add(personal);
                    }
                }
            }
        }

        // Conservar los recursos que no fueron modificados.
        DTOInventario anterior = capturarSeleccionActual();

        for (DTOServicio servicio : anterior.getServicios()) {
            if (normalizados.getServicios().stream().noneMatch(s -> s.getIdServicio() == servicio.getIdServicio())) {
                normalizados.getServicios().add(servicio);
            }
        }

        for (DTOEquipo equipo : anterior.getEquipos()) {
            if (normalizados.getEquipos().stream().noneMatch(e -> e.getIdEquipo() == equipo.getIdEquipo())) {
                normalizados.getEquipos().add(equipo);
            }
        }

        for (DTOPersonal personal : anterior.getPersonal()) {
            if (normalizados.getPersonal().stream().noneMatch(p -> p.getIdEspecialidad() == personal.getIdEspecialidad())) {
                normalizados.getPersonal().add(personal);
            }
        }

        if (!verificarSeleccion(normalizados)) {
            throw new IllegalArgumentException("Los recursos seleccionados no están disponibles.");
        }

        aplicarCambios(normalizados);

        return crearPropuesta(null, null, null, "");
    }

    /**
     * Consulta una propuesta mediante su identificador.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Propuesta encontrada o null si no existe.
     */
    public DTOPropuesta consultarPropuesta(int idPropuesta) {
        return propuestaBO.consultar(idPropuesta);
    }

    /**
     * Consulta los recursos asociados a una propuesta guardada.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Inventario de la propuesta o null si no existe.
     */
    public DTOInventario consultarRecursosPropuesta(int idPropuesta) {
        DTOPropuesta propuesta = propuestaBO.consultar(idPropuesta);

        if (propuesta == null) {
            return null;
        }
        return propuesta.getInventario();
    }

    /**
     * Crea la propuesta actual y delega su almacenamiento al objeto de negocio.
     *
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales de la propuesta.
     * @return propuesta creada
     */
    private DTOPropuesta guardarPropuestaActual(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios) {
        return crearPropuesta(folio, horarioMontaje, horarioDesmontaje, comentarios);
    }

    /**
     * Construye una propuesta con los recursos seleccionados del evento actual.
     *
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales de la propuesta.
     * @return Propuesta construida.
     * @throws IllegalStateException Si no existe un evento actual o los recursos no están disponibles.
     */
    private DTOPropuesta crearPropuesta(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios) {
        if (idEventoActual <= 0) {
            throw new IllegalStateException("No se ha establecido un evento.");
        }

        seleccionActual = capturarSeleccionActual();

        if (!verificarSeleccion(seleccionActual)) {
            throw new IllegalStateException("Los recursos seleccionados no están disponibles.");
        }

        DTOPropuesta propuesta = new DTOPropuesta();

        propuesta.setIdEvento(idEventoActual);
        propuesta.setFolio(folio);
        propuesta.setHorarioMontaje(horarioMontaje);
        propuesta.setHorarioDesmontaje(horarioDesmontaje);
        propuesta.setComentarios(comentarios == null ? "" : comentarios.trim());
        propuesta.setInventario(seleccionActual);

        return propuesta;
    }

    /**
     * Recupera los recursos seleccionados para el evento actual.
     *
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
    *
    * @param idEventoActual Identificador del evento actual.
    * @return true si el local está disponible, false en caso contrario.
    */
   private boolean verificarDisponibilidadLocal(int idEventoActual) {
       DTOEvento actual = eventoBO.consultar(idEventoActual);

       if (actual == null || actual.getIdLocalEvento() <= 0 || actual.getFechaEvento() == null) {
           return false;
       }

       for (DTOReserva reserva : reservaBO.consultar(actual.getFechaEvento())) {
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
     * Valida los horarios de montaje y desmontaje considerando las horas
     * requeridas por el personal y los desmontajes posteriores a medianoche.
     *
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @throws IllegalArgumentException Si los horarios no son válidos o no cumplen las horas requeridas.
     * @throws IllegalStateException Si no se encuentran los horarios del evento.
     */
    private void validarHorario(String horarioMontaje, String horarioDesmontaje) {
        if (horarioMontaje == null || horarioMontaje.isBlank() || horarioDesmontaje == null || horarioDesmontaje.isBlank()) {
            throw new IllegalArgumentException("Debes ingresar ambos horarios.");
        }

        LocalTime montaje;
        LocalTime desmontaje;

        try {
            montaje = LocalTime.parse(horarioMontaje.trim());
            desmontaje = LocalTime.parse(horarioDesmontaje.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Los horarios deben tener formato HH:mm.");
        }

        DTOEvento eventoActual = eventoBO.consultar(idEventoActual);

        if (eventoActual == null || eventoActual.getFechaEvento() == null || eventoActual.getHoraInicio() == null || eventoActual.getHoraFin() == null) {
            throw new IllegalStateException("No se encontraron los horarios del evento.");
        }

        int maxHorasMontaje = 0;
        int maxHorasDesmontaje = 0;

        for (DTOPersonal personal : capturarSeleccionActual().getPersonal()) {
            if (personal.getCantidad() > 0) {
                maxHorasMontaje = Math.max(maxHorasMontaje, personal.getHorasMontaje());
                maxHorasDesmontaje = Math.max(maxHorasDesmontaje, personal.getHorasDesmontaje());
            }
        }

        LocalDateTime inicioEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraInicio());
        LocalDateTime finEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraFin());

        // Considerar eventos que terminan al día siguiente.
        if (finEvento.isBefore(inicioEvento)) {
            finEvento = finEvento.plusDays(1);
        }

        LocalDateTime fechaMontaje = LocalDateTime.of(inicioEvento.toLocalDate(), montaje);
        LocalDateTime fechaDesmontaje = LocalDateTime.of(finEvento.toLocalDate(), desmontaje);

        LocalDateTime horaMaximaMontaje = inicioEvento.minusHours(maxHorasMontaje);
        LocalDateTime horaMinimaDesmontaje = finEvento.plusHours(maxHorasDesmontaje);
        
        // Considerar montajes realizados el día anterior.
        if (horaMaximaMontaje.toLocalDate().isBefore(inicioEvento.toLocalDate())
                && fechaMontaje.isAfter(inicioEvento)) {
            fechaMontaje = fechaMontaje.minusDays(1);
        }

        // Considerar desmontajes posteriores a medianoche.
        if (horaMinimaDesmontaje.toLocalDate().isAfter(finEvento.toLocalDate()) && fechaDesmontaje.isBefore(finEvento)) {
            fechaDesmontaje = fechaDesmontaje.plusDays(1);
        }

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm (dd/MM/yyyy)");

        if (fechaMontaje.isAfter(horaMaximaMontaje)) {
            throw new IllegalArgumentException("El montaje debe comenzar como máximo a las " + horaMaximaMontaje.format(formato) + ".\nHoras requeridas: " + maxHorasMontaje);
        }

        if (fechaDesmontaje.isBefore(horaMinimaDesmontaje)) {
            throw new IllegalArgumentException("El desmontaje debe finalizar como mínimo a las " + horaMinimaDesmontaje.format(formato) + ".\nHoras requeridas: " + maxHorasDesmontaje);
        }
    }

    /**
     * Consulta los inventarios disponibles y recupera las selecciones
     * correspondientes al evento actual.
     *
     * @return Lista de inventarios con los recursos seleccionados.
     */
    public List<DTOInventario> consultarInventariosDisponibles() {
        List<DTOInventario> inventarios = configPropuestaBO.consultarInventarios();
        DTOInventario seleccion = capturarSeleccionActual();

        for (DTOInventario inventario : inventarios) {
            aplicarSeleccionEquipos(inventario.getEquipos());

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
     * Consulta los equipos del proveedor externo y recupera
     * sus cantidades seleccionadas.
     *
     * @return Lista de equipos externos.
     */
    public List<DTOEquipo> consultarEquiposExternos() {
        return aplicarSeleccionEquipos(configPropuestaBO.consultarEquiposExternos());
    }

    /**
     * Busca equipos del proveedor externo y recupera sus cantidades seleccionadas.
     *
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos encontrados.
     */
    public List<DTOEquipo> buscarEquiposExternos(String texto) {
        return aplicarSeleccionEquipos(configPropuestaBO.buscarEquiposExternos(texto));
    }

    /**
     * Aplica las cantidades seleccionadas a los equipos consultados.
     *
     * @param equipos Lista de equipos consultados.
     * @return Lista de equipos con sus cantidades seleccionadas.
     */
    private List<DTOEquipo> aplicarSeleccionEquipos(List<DTOEquipo> equipos) {
        DTOInventario seleccion = capturarSeleccionActual();

        for (DTOEquipo equipo : equipos) {
            for (DTOEquipo elegido : seleccion.getEquipos()) {
                if (equipo.getIdEquipo() == elegido.getIdEquipo()) {
                    equipo.setCantidadSeleccionada(elegido.getCantidadSeleccionada());
                }
            }
        }
        return equipos;
    }

    /**
     * Delega la actualización de los recursos al objeto de negocio
     * y recupera la selección actualizada.
     *
     * @param cambios Inventario con los cambios solicitados.
     */
    private void aplicarCambios(DTOInventario cambios) {
        propuestaBO.actualizarSeleccion(idEventoActual, cambios);
        seleccionActual = capturarSeleccionActual();
    }
}