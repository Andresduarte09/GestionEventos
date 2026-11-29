package negocioPropuesta.fachada;

import negocioPropuesta.control.GestorPropuesta;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;
import dto.*;

/**
 * Fachada del subsistema de propuestas. Implementa {@link ISubsistemaPropuesta}
 * delegando la lógica en {@link GestorPropuesta}.
 *
 * @author Andre
 */
public class FachadaPropuesta implements ISubsistemaPropuesta {

    /** Gestor que coordina la lógica de las propuestas. */
    private final GestorPropuesta gestor;

    /**
     * Crea la fachada con el gestor indicado.
     *
     * @param gestor gestor de propuestas al que se delega la lógica.
     */
    public FachadaPropuesta(GestorPropuesta gestor) {
        this.gestor = gestor;
    }

    /**
     * Marca o desmarca un servicio como seleccionado.
     *
     * @param idServicio identificador del servicio.
     * @param seleccionado es true para seleccionarlo y falso para quitarlo.
     */
    @Override
    public void seleccionarServicios(int idServicio, boolean seleccionado) {

        for (DTOServicio servicio : gestor.solicitarServicios()) {

            if (servicio.getIdServicio() == idServicio) {
                servicio.setSeleccionado(seleccionado);
                return;
            }
        }
    }

    /**
     * Selecciona la cantidad indicada de un equipo.
     *
     * @param idEquipo identificador del equipo.
     * @param cantidad cantidad a seleccionar.
     * @return true si se pudo seleccionar y false si la cantidad es inválida,
     *         excede la disponibilidad o el equipo no existe.
     */
    @Override
    public boolean seleccionarEquipos(int idEquipo, int cantidad) {

        if (cantidad < 0) {
            return false;
        }

        for (DTOEquipo equipo : gestor.solicitarEquipos()) {

            if (equipo.getIdEquipo() == idEquipo) {

                if (cantidad > equipo.getDisponibilidad()) {
                    return false;
                }

                equipo.setCantidadSeleccionada(cantidad);

                return true;
            }
        }

        return false;
    }

    /**
     * Selecciona la cantidad indicada de personal de una especialidad.
     *
     * @param idPersonal identificador de la especialidad del personal.
     * @param cantidad cantidad a seleccionar.
     * @return true si se pudo seleccionar o false si la cantidad es inválida
     *         o la especialidad no existe.
     */
    @Override
    public boolean seleccionarPersonal(int idPersonal, int cantidad) {

        if (cantidad < 0) {
            return false;
        }

        for (DTOPersonal personal : gestor.solicitarPersonal()) {

            if (personal.getIdEspecialidad() == idPersonal) {
                personal.setCantidad(cantidad);
                return true;
            }
        }

        return false;
    }

    /**
     * Verifica que haya al menos un servicio seleccionado.
     *
     * @return true si hay algún servicio seleccionado.
     */
    @Override
    public boolean verificarSeleccionServicios() {

        for (DTOServicio servicio : gestor.solicitarServicios()) {

            if (servicio.isSeleccionado()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Verifica que haya al menos un equipo seleccionado.
     *
     * @return true si hay algún equipo con cantidad seleccionada mayor a cero.
     */
    @Override
    public boolean verificarSeleccionEquipo() {

        for (DTOEquipo equipo : gestor.solicitarEquipos()) {

            if (equipo.getCantidadSeleccionada() > 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * Verifica que haya al menos un elemento de personal seleccionado.
     *
     * @return true si hay personal con cantidad mayor a cero.
     */
    @Override
    public boolean verificarSeleccionPersonal() {

        for (DTOPersonal personal : gestor.solicitarPersonal()) {

            if (personal.getCantidad() > 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * Valida que la cantidad solicitada de un equipo sea positiva y no exceda su disponibilidad.
     *
     * @param idEquipo identificador del equipo.
     * @param cantidad cantidad solicitada.
     * @return true si la cantidad es válida.
     */
    @Override
    public boolean validarCantidadEquipo(int idEquipo, int cantidad) {

        if (cantidad <= 0) {
            return false;
        }

        for (DTOEquipo equipo : gestor.solicitarEquipos()) {

            if (equipo.getIdEquipo() == idEquipo) {
                return cantidad <= equipo.getDisponibilidad();
            }
        }

        return false;
    }

    /**
     * Valida los horarios y la disponibilidad del local, y guarda la propuesta para cotización.
     *
     * @param horarioMontaje hora de montaje en formato HH:mm.
     * @param horarioDesmontaje hora de desmontaje en formato HH:mm.
     * @param comentarios comentarios adicionales de la propuesta.
     * @return la propuesta guardada.
     */
    @Override
    public DTOPropuesta enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios) {

        gestor.validarHorario(horarioMontaje, horarioDesmontaje);

        if (!gestor.verificarDisponibilidadLocal(gestor.getIdEventoActual())) {
            throw new IllegalStateException("El local no está disponible.");
        }

        return gestor.guardarPropuestaActual(null, horarioMontaje, horarioDesmontaje, comentarios);
    }

    /**
     * Consulta una propuesta por su identificador.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return la propuesta, o nulo si no existe.
     */
    @Override
    public DTOPropuesta consultarPropuesta(int idPropuesta) {
        return gestor.consultarPropuesta(idPropuesta);
    }

    /**
     * Consulta los recursos incluidos en una propuesta.
     *
     * @param idPropuesta identificador de la propuesta.
     * @return inventario de la propuesta, o nulo si la propuesta no existe.
     */
    @Override
    public DTOInventario consultarRecursosPropuesta(int idPropuesta) {
        return gestor.consultarRecursosPropuesta(idPropuesta);
    }
}
