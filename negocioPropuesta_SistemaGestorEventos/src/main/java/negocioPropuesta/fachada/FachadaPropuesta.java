package negocioPropuesta.fachada;

import negocioEvento.BO.EventoBO;
import negocioEvento.BO.ReservaBO;
import negocioPropuesta.BO.ConfigPropuestaBO;
import negocioPropuesta.BO.PropuestaBO;
import negocioPropuesta.control.GestorPropuesta;
import negocioEvento.interfaces.IEventoBO;
import negocioEvento.interfaces.IReservaBO;
import negocioPropuesta.interfaces.IConfigPropuestaBO;
import negocioPropuesta.interfaces.IPropuestaBO;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;
import dto.*;
import java.util.List;

/**
 * Fachada encargada de proporcionar acceso a las operaciones del
 * subsistema de propuestas, delegando su ejecución al gestor.
 *
 * @author Andre
 */
public class FachadaPropuesta implements ISubsistemaPropuesta {

    private final GestorPropuesta gestor;

    /**
     * Constructor de la fachada con las dependencias del subsistema.
     */
    public FachadaPropuesta() {
        IConfigPropuestaBO configPropuestaBO = ConfigPropuestaBO.getInstance();
        IPropuestaBO propuestaBO = PropuestaBO.getInstance();
        IEventoBO eventoBO = new EventoBO();
        IReservaBO reservaBO = new ReservaBO();

        this.gestor = new GestorPropuesta(configPropuestaBO, propuestaBO, eventoBO, reservaBO);
    }

    /**
     * Constructor de la fachada de propuestas.
     *
     * @param gestor Gestor encargado de coordinar las operaciones del subsistema.
     */
    public FachadaPropuesta(GestorPropuesta gestor) {
        this.gestor = gestor;
    }

    /**
     * Obtiene el resumen de los recursos seleccionados para un evento.
     *
     * @param idEvento Identificador del evento.
     * @return Inventario con los recursos seleccionados.
     */
    @Override
    public DTOInventario obtenerResumen(int idEvento) {
        return gestor.obtenerResumen(idEvento);
    }

    /**
     * Solicita los servicios disponibles.
     *
     * @return Lista de servicios disponibles.
     */
    @Override
    public List<DTOServicio> solicitarServicios() {
        return gestor.solicitarServicios();
    }

    /**
     * Solicita los equipos internos y externos disponibles.
     *
     * @return Lista de equipos disponibles.
     */
    @Override
    public List<DTOEquipo> solicitarEquipos() {
        return gestor.solicitarEquipos();
    }

    /**
     * Solicita el personal operativo disponible.
     *
     * @return Lista de personal disponible.
     */
    @Override
    public List<DTOPersonal> solicitarPersonal() {
        return gestor.solicitarPersonal();
    }

    /**
     * Actualiza el estado de selección de un servicio.
     *
     * @param idServicio Identificador del servicio.
     * @param seleccionado Estado de selección del servicio.
     */
    @Override
    public void seleccionarServicios(int idServicio, boolean seleccionado) {
        gestor.seleccionarServicios(idServicio, seleccionado);
    }

    /**
     * Actualiza la cantidad seleccionada de un equipo.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si se actualizó la selección, false en caso contrario.
     */
    @Override
    public boolean seleccionarEquipos(int idEquipo, int cantidad) {
        return gestor.seleccionarEquipos(idEquipo, cantidad);
    }

    /**
     * Actualiza la cantidad seleccionada de personal.
     *
     * @param idPersonal Identificador de la especialidad.
     * @param cantidad Cantidad de personal solicitada.
     * @return true si se actualizó la selección, false en caso contrario.
     */
    @Override
    public boolean seleccionarPersonal(int idPersonal, int cantidad) {
        return gestor.seleccionarPersonal(idPersonal, cantidad);
    }

    /**
     * Verifica si existen servicios seleccionados.
     *
     * @return true si existen servicios seleccionados, false en caso contrario.
     */
    @Override
    public boolean verificarSeleccionServicios() {
        return gestor.verificarSeleccionServicios();
    }

    /**
     * Verifica si existen equipos seleccionados.
     *
     * @return true si existen equipos seleccionados, false en caso contrario.
     */
    @Override
    public boolean verificarSeleccionEquipo() {
        return gestor.verificarSeleccionEquipo();
    }

    /**
     * Verifica si existe personal seleccionado.
     *
     * @return true si existe personal seleccionado, false en caso contrario.
     */
    @Override
    public boolean verificarSeleccionPersonal() {
        return gestor.verificarSeleccionPersonal();
    }

    /**
     * Valida la cantidad solicitada de un equipo.
     *
     * @param idEquipo Identificador del equipo.
     * @param cantidad Cantidad solicitada.
     * @return true si la cantidad es válida y está disponible.
     */
    @Override
    public boolean validarCantidadEquipo(int idEquipo, int cantidad) {
        return gestor.validarCantidadEquipo(idEquipo, cantidad);
    }

    /**
    * Envía la propuesta para su posterior cotización.
    *
    * @param horarioMontaje Horario de inicio del montaje.
    * @param horarioDesmontaje Horario de finalización del desmontaje.
    * @param comentarios Comentarios adicionales.
    * @return Cotización pendiente de cálculo.
    */
    @Override
    public DTOCotizacion enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios) {
        return gestor.enviarPropuestaHaciaCotizacion(horarioMontaje, horarioDesmontaje, comentarios);
    }

    /**
     * Actualiza los recursos seleccionados de la propuesta actual.
     *
     * @param cambios Inventario con los cambios solicitados.
     * @return Propuesta temporal actualizada.
     */
    @Override
    public DTOPropuesta actualizarPropuesta(DTOInventario cambios) {
        return gestor.actualizarPropuesta(cambios);
    }

    /**
     * Consulta una propuesta mediante su identificador.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Propuesta encontrada o null si no existe.
     */
    @Override
    public DTOPropuesta consultarPropuesta(int idPropuesta) {
        return gestor.consultarPropuesta(idPropuesta);
    }

    /**
     * Consulta los recursos asociados a una propuesta.
     *
     * @param idPropuesta Identificador de la propuesta.
     * @return Inventario de la propuesta o null si no existe.
     */
    @Override
    public DTOInventario consultarRecursosPropuesta(int idPropuesta) {
        return gestor.consultarRecursosPropuesta(idPropuesta);
    }

    /**
     * Consulta los inventarios disponibles.
     *
     * @return Lista de inventarios disponibles.
     */
    @Override
    public List<DTOInventario> consultarInventariosDisponibles() {
        return gestor.consultarInventariosDisponibles();
    }

    /**
     * Consulta los equipos del proveedor externo.
     *
     * @return Lista de equipos externos.
     */
    @Override
    public List<DTOEquipo> consultarEquiposExternos() {
        return gestor.consultarEquiposExternos();
    }

    /**
     * Busca equipos del proveedor externo mediante su nombre.
     *
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos encontrados.
     */
    @Override
    public List<DTOEquipo> buscarEquiposExternos(String texto) {
        return gestor.buscarEquiposExternos(texto);
    }
}