package interfaces;

import dto.*;
import java.util.List;

/**
 * Interfaz que define las operaciones para consultar y validar
 * los recursos disponibles para una propuesta.
 * @author Andre
 */
public interface IConfigPropuestaBO {
    /**
     * Consulta los servicios disponibles.
     * @return Lista de servicios disponibles.
     */
    List<DTOServicio> consultarServicios();

    /**
     * Consulta los equipos internos y externos disponibles.
     * @return Lista de equipos disponibles.
     */
    List<DTOEquipo> consultarEquipos();

    /**
     * Consulta el personal operativo disponible.
     * @return Lista de personal disponible.
     */
    List<DTOPersonal> consultarPersonal();

    /**
     * Verifica la disponibilidad de los recursos seleccionados.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos están disponibles,
     * false en caso contrario.
     */
    boolean verificarDisponibilidad(DTOInventario seleccion);

    /**
     * Consulta los inventarios disponibles.
     * @return Lista de inventarios.
     */
    List<DTOInventario> consultarInventarios();

    /**
     * Consulta los equipos del proveedor externo.
     * @return Lista de equipos externos.
     */
    List<DTOEquipo> consultarEquiposExternos();

    /**
     * Busca equipos externos por su nombre.
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos que coinciden con la búsqueda.
     */
    List<DTOEquipo> buscarEquiposExternos(String texto);

    /**
     * Normaliza los cambios utilizando los datos del catálogo
     * y conserva los recursos que no fueron modificados.
     * @param cambios Inventario con los cambios solicitados.
     * @param anterior Inventario con la selección anterior.
     * @return Inventario con los cambios normalizados.
     */
    DTOInventario normalizarCambios(DTOInventario cambios, DTOInventario anterior);

    /**
     * Aplica las cantidades seleccionadas a los equipos consultados.
     * @param equipos Lista de equipos consultados.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return Lista de equipos con sus cantidades seleccionadas.
     */
    List<DTOEquipo> aplicarSeleccionEquipos(List<DTOEquipo> equipos, DTOInventario seleccion);

    /**
     * Valida los horarios de montaje y desmontaje considerando
     * las horas requeridas por el personal y los cambios de día.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param eventoActual Evento con su fecha y horarios.
     * @param seleccion Inventario con los recursos seleccionados.
     * @throws IllegalArgumentException Si los horarios son incorrectos.
     * @throws IllegalStateException Si no se encuentran los horarios del evento.
     */
    void validarHorario(String horarioMontaje, String horarioDesmontaje, DTOEvento eventoActual, DTOInventario seleccion);
}