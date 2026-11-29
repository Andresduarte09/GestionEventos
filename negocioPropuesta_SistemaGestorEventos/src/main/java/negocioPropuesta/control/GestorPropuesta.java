package negocioPropuesta.control;

import com.mycompany.persistencia.AlmacenDatos;
import subsistemaInfraestructura.interfaces.ISubsistemaInfraestructura;
import dto.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import negocioPropuesta.interfaces.IConfigPropuestaBO;
import negocioPropuesta.interfaces.IPropuestaBO;

/**
 * Controlador del subsistema de propuestas. Coordina la selección de recursos,
 * la validación de horarios y de disponibilidad del local, y la creación
 * y guardado de propuestas.
 *
 * @author Andre
 */
public class GestorPropuesta {

    /** Selección de recursos actual. */
    private DTOInventario seleccionActual;

    /** Identificador del evento con el que se está trabajando. */
    private int idEventoActual;

    /** Lógica de negocio para la configuración de la propuesta. */
    private final IConfigPropuestaBO configPropuestaBO;

    /** Lógica de negocio para la gestión de propuestas. */
    private final IPropuestaBO propuestaBO;

    /** Almacén de datos con la información propia del sistema. */
    private final AlmacenDatos almacen;

    /** Subsistema de infraestructura que provee equipos externos. */
    private final ISubsistemaInfraestructura proveedorExterno;

    /**
     * Crea el gestor con sus dependencias.
     *
     * @param configPropuestaBO lógica de negocio para la configuración de la propuesta.
     * @param propuestaBO lógica de negocio para la gestión de propuestas.
     * @param almacen almacén de datos del sistema.
     * @param proveedorExterno subsistema que provee equipos externos.
     */
    public GestorPropuesta(IConfigPropuestaBO configPropuestaBO, IPropuestaBO propuestaBO, AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {
        this.almacen = almacen;
        this.proveedorExterno = proveedorExterno;
        this.configPropuestaBO = configPropuestaBO;
        this.propuestaBO = propuestaBO;
    }

    /**
     * Obtiene el identificador del evento actual.
     *
     * @return identificador del evento actual.
     */
    public int getIdEventoActual() {
        return idEventoActual;
    }

    /**
     * Solicita los servicios disponibles.
     *
     * @return lista de servicios.
     */
    public List<DTOServicio> solicitarServicios() {
        return configPropuestaBO.consultarServicios();
    }

    /**
     * Solicita los equipos disponibles (propios y externos).
     *
     * @return lista de equipos.
     */
    public List<DTOEquipo> solicitarEquipos() {
        return configPropuestaBO.consultarEquipos();
    }

    /**
     * Solicita el personal disponible.
     *
     * @return lista de personal.
     */
    public List<DTOPersonal> solicitarPersonal() {
        return configPropuestaBO.consultarPersonal();
    }

    /**
     * Verifica que los recursos de una selección estén disponibles.
     *
     * @param seleccion inventario con los recursos seleccionados.
     * @return true si la selección está disponible.
     */
    public boolean verificarSeleccion(DTOInventario seleccion) {
        return configPropuestaBO.verificarDisponibilidad(seleccion);
    }

    /**
     * Obtiene el resumen de la selección de un evento y lo establece como evento actual.
     *
     * @param idEvento identificador del evento; debe ser positivo.
     * @return inventario con los recursos seleccionados.
     * @throws IllegalArgumentException si el identificador no es positivo.
     */
    public DTOInventario obtenerResumen(int idEvento) {

        if (idEvento <= 0) {
            throw new IllegalArgumentException("El identificador del evento debe ser positivo.");
        }

        seleccionActual = propuestaBO.consultarSeleccion(idEvento);
        idEventoActual = idEvento;

        return seleccionActual;
    }

    /**
     * Crea y guarda la propuesta con la selección actual.
     *
     * @param folio folio de la propuesta; si es nulo o vacío se genera uno.
     * @param horarioMontaje hora de montaje en formato HH:mm.
     * @param horarioDesmontaje hora de desmontaje en formato HH:mm.
     * @param comentarios comentarios adicionales.
     * @return la propuesta guardada.
     */
    public DTOPropuesta guardarPropuestaActual(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios) {

        DTOPropuesta propuesta = crearPropuesta(folio, horarioMontaje, horarioDesmontaje, comentarios);

        return propuestaBO.guardar(propuesta);
    }

    /**
     * Actualiza la selección de recursos y devuelve la propuesta resultante.
     *
     * @param cambios inventario con los cambios a aplicar.
     * @return la propuesta creada con la selección actualizada.
     * @throws IllegalArgumentException si los recursos seleccionados no están disponibles.
     */
    public DTOPropuesta actualizarPropuesta(DTOInventario cambios) {

        if (!verificarSeleccion(cambios)) {
            throw new IllegalArgumentException("Los recursos seleccionados no están disponibles.");
        }

        propuestaBO.actualizarSeleccion(cambios);

        seleccionActual = cambios;

        return crearPropuesta(null, null, null, "");
    }

    /**
     * Consulta los servicios disponibles.
     *
     * @return lista de servicios.
     */
    public List<DTOServicio> consultarServiciosDisponibles() {
        return solicitarServicios();
    }

    /**
     * Obtiene los equipos disponibles.
     *
     * @return lista de equipos.
     */
    public List<DTOEquipo> obtenerEquiposDisponibles() {
        return solicitarEquipos();
    }

    /**
     * Obtiene el personal disponible.
     *
     * @return lista de personal.
     */
    public List<DTOPersonal> obtenerPersonalDisponible() {
        return solicitarPersonal();
    }

    /**
     * Captura los recursos que están seleccionados actualmente: servicios marcados
     * y equipos y personal con cantidad mayor a cero.
     *
     * @return inventario con la selección actual.
     */
    public DTOInventario capturarSeleccionActual() {

        DTOInventario seleccion = new DTOInventario();

        for (DTOServicio servicio : solicitarServicios()) {

            if (servicio.isSeleccionado()) {
                seleccion.getServicios().add(servicio);
            }
        }

        for (DTOEquipo equipo : solicitarEquipos()) {

            if (equipo.getCantidadSeleccionada() > 0) {
                seleccion.getEquipos().add(equipo);
            }
        }

        for (DTOPersonal personal : solicitarPersonal()) {

            if (personal.getCantidad() > 0) {
                seleccion.getPersonal().add(personal);
            }
        }

        return seleccion;
    }

    /**
     * Consulta una propuesta por su identificador.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return la propuesta, o nulo si no existe.
     */
    public DTOPropuesta consultarPropuesta(int idPropuesta) {
        return propuestaBO.consultar(idPropuesta);
    }

    /**
     * Consulta los recursos incluidos en una propuesta.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return inventario de la propuesta, o nulo si la propuesta no existe.
     */
    public DTOInventario consultarRecursosPropuesta(int idPropuesta) {

        DTOPropuesta propuesta = propuestaBO.consultar(idPropuesta);

        if (propuesta == null) {
            return null;
        }

        return propuesta.getInventario();
    }

    /**
     * Consulta los equipos del inventario propio.
     *
     * @return lista de equipos propios.
     */
    public List<DTOEquipo> consultarEquiposPropios() {
        return new ArrayList<>(almacen.getEquipos());
    }

    /**
     * Consulta los equipos del proveedor externo.
     *
     * @return lista de equipos externos.
     */
    public List<DTOEquipo> consultarEquiposExternos() {
        return new ArrayList<>(proveedorExterno.consultarEquipos());
    }

    /**
     * Obtiene el resumen de la selección de un evento.
     *
     * @param idEvento identificador del evento.
     * @return inventario con los recursos seleccionados.
     * @see #obtenerResumen(int)
     */
    public DTOInventario obtenerResumenSeleccion(int idEvento) {
        return obtenerResumen(idEvento);
    }

    /**
     * Consulta los inventarios disponibles en el almacén de datos.
     *
     * @return lista de inventarios.
     */
    public List<DTOInventario> consultarInventariosDisponibles() {
        return new ArrayList<>(almacen.getInventario());
    }

    /**
     * Busca equipos externos cuyo nombre contenga el texto indicado, sin distinguir mayúsculas.
     *
     * @param texto texto a buscar si es nulo o vacío devuelve todos los equipos con nombre.
     * @return lista de equipos externos que coinciden.
     */
    public List<DTOEquipo> buscarEquiposExternos(String texto) {

        List<DTOEquipo> resultado = new ArrayList<>();

        String filtro = texto == null ? "" : texto.trim().toLowerCase();

        for (DTOEquipo equipo : consultarEquiposExternos()) {

            if (equipo.getNombre() != null && equipo.getNombre().toLowerCase().contains(filtro)) {
                resultado.add(equipo);
            }
        }

        return resultado;
    }

    /**
     * Crea una propuesta con la selección actual para el evento actual.
     *
     * @param folio folio de la propuesta.
     * @param horarioMontaje hora de montaje.
     * @param horarioDesmontaje hora de desmontaje.
     * @param comentarios comentarios adicionales; si es nulo se usa una cadena vacía.
     * @return la propuesta creada (aún sin guardar).
     * @throws IllegalStateException si no hay evento establecido o los recursos no están disponibles.
     */
    public DTOPropuesta crearPropuesta(String folio, String horarioMontaje, String horarioDesmontaje, String comentarios) {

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
     * Verifica que el local del evento esté disponible en la fecha del evento.
     * Descarta el local si tiene una reserva el mismo día o si otro evento
     * (que no esté cancelado ni rechazado) lo ocupa en esa fecha.
     *
     * @param idEventoActual identificador del evento a verificar.
     * @return true si el local está disponible y false si no lo está
     *         o si el evento no tiene local o fecha definidos.
     */
    public boolean verificarDisponibilidadLocal(int idEventoActual) {

        DTOEvento actual = null;

        for (DTOEvento evento : almacen.getEventos()) {

            if (evento.getIdEvento() == idEventoActual) {
                actual = evento;
                break;
            }
        }

        if (actual == null || actual.getIdLocalEvento() <= 0 || actual.getFechaEvento() == null) {
            return false;
        }

        // Verificar las reservas existentes.
        for (DTOReserva reserva : almacen.getReservas()) {

            boolean mismoLocal = reserva.getIdLocalEvento() == actual.getIdLocalEvento();
            boolean mismaFecha = Objects.equals(reserva.getFecha(), actual.getFechaEvento());

            if (mismoLocal && mismaFecha) {
                return false;
            }
        }

        // Verificar otros eventos.
        for (DTOEvento evento : almacen.getEventos()) {

            if (evento.getIdEvento() != idEventoActual) {

                boolean mismaFecha = Objects.equals(actual.getFechaEvento(), evento.getFechaEvento());
                boolean mismoLocal = actual.getIdLocalEvento() == evento.getIdLocalEvento();
                boolean cancelado = "Cancelado".equalsIgnoreCase(evento.getEstadoAtencion());
                boolean rechazado = "Rechazada".equalsIgnoreCase(evento.getEstadoAtencion());

                if (mismaFecha && mismoLocal && !cancelado && !rechazado) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Valida los horarios de montaje y desmontaje contra el horario del evento actual
     * y las horas requeridas por el personal seleccionado. El montaje debe comenzar
     * a más tardar a la hora de inicio del evento menos las horas de montaje, y el
     * desmontaje debe terminar al menos a la hora de fin del evento más las horas
     * de desmontaje.
     *
     * @param horarioMontaje hora de montaje en formato HH:mm.
     * @param horarioDesmontaje hora de desmontaje en formato HH:mm.
     * @throws IllegalArgumentException si falta algún horario, el formato es inválido
     *         o los horarios no cumplen las horas requeridas.
     * @throws IllegalStateException si no se encuentran los horarios del evento.
     */
    public void validarHorario(String horarioMontaje, String horarioDesmontaje) {

        // Validar campos vacíos.
        if (horarioMontaje == null || horarioMontaje.isBlank()
                || horarioDesmontaje == null || horarioDesmontaje.isBlank()) {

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

        // Buscar el evento actual.
        DTOEvento eventoActual = null;

        for (DTOEvento evento : almacen.getEventos()) {

            if (evento.getIdEvento() == idEventoActual) {
                eventoActual = evento;
                break;
            }
        }

        if (eventoActual == null
                || eventoActual.getFechaEvento() == null
                || eventoActual.getHoraInicio() == null
                || eventoActual.getHoraFin() == null) {

            throw new IllegalStateException("No se encontraron los horarios del evento.");
        }

        int maxHorasMontaje = 0;
        int maxHorasDesmontaje = 0;

        // Obtener las horas máximas del personal seleccionado.
        for (DTOPersonal personal : capturarSeleccionActual().getPersonal()) {

            if (personal.getCantidad() > 0) {
                maxHorasMontaje = Math.max(maxHorasMontaje, personal.getHorasMontaje());
                maxHorasDesmontaje = Math.max(maxHorasDesmontaje, personal.getHorasDesmontaje());
            }
        }

        // Establecer fecha y hora del evento.
        LocalDateTime inicioEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraInicio());
        LocalDateTime finEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraFin());

        // Si el evento termina después de medianoche.
        if (finEvento.isBefore(inicioEvento)) {
            finEvento = finEvento.plusDays(1);
        }

        // Establecer fecha y hora del montaje y del desmontaje.
        LocalDateTime fechaMontaje = LocalDateTime.of(inicioEvento.toLocalDate(), montaje);
        LocalDateTime fechaDesmontaje = LocalDateTime.of(finEvento.toLocalDate(), desmontaje);

        // Calcular los horarios límite.
        LocalDateTime horaMaximaMontaje = inicioEvento.minusHours(maxHorasMontaje);
        LocalDateTime horaMinimaDesmontaje = finEvento.plusHours(maxHorasDesmontaje);

        // Considerar el día siguiente si el desmontaje requiere terminar después de medianoche.
        if (horaMinimaDesmontaje.toLocalDate().isAfter(finEvento.toLocalDate())
                && fechaDesmontaje.isBefore(finEvento)) {

            fechaDesmontaje = fechaDesmontaje.plusDays(1);
        }

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm (dd/MM/yyyy)");

        // Validar montaje.
        if (fechaMontaje.isAfter(horaMaximaMontaje)) {

            throw new IllegalArgumentException(
                    "El montaje debe comenzar como máximo a las " + horaMaximaMontaje.format(formato)
                    + ".\nHoras requeridas: " + maxHorasMontaje);
        }

        // Validar desmontaje.
        if (fechaDesmontaje.isBefore(horaMinimaDesmontaje)) {

            throw new IllegalArgumentException(
                    "El desmontaje debe finalizar como mínimo a las " + horaMinimaDesmontaje.format(formato)
                    + ".\nHoras requeridas: " + maxHorasDesmontaje);
        }
    }
}
