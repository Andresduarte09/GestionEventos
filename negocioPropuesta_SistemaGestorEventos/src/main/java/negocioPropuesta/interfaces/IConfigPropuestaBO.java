package negocioPropuesta.interfaces;

import dto.DTOEquipo;
import dto.DTOInventario;
import dto.DTOPersonal;
import dto.DTOServicio;
import java.util.List;

/**
 * Interfaz que define las operaciones para consultar y validar
 * los recursos disponibles para una propuesta.
 * 
 * @author Andre
 */
public interface IConfigPropuestaBO {

    /**
     * Consulta los servicios disponibles.
     *
     * @return Lista de servicios disponibles.
     */
    List<DTOServicio> consultarServicios();

    /**
     * Consulta los equipos internos y externos disponibles.
     *
     * @return Lista de equipos disponibles.
     */
    List<DTOEquipo> consultarEquipos();

    /**
     * Consulta el personal operativo disponible.
     *
     * @return Lista de personal disponible.
     */
    List<DTOPersonal> consultarPersonal();

    /**
     * Verifica la disponibilidad de los recursos seleccionados.
     *
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos están disponibles, false en caso contrario.
     */
    boolean verificarDisponibilidad(DTOInventario seleccion);

    /**
     * Consulta los inventarios disponibles.
     *
     * @return Lista de inventarios.
     */
    List<DTOInventario> consultarInventarios();

    /**
     * Consulta los equipos del proveedor externo.
     *
     * @return Lista de equipos externos.
     */
    List<DTOEquipo> consultarEquiposExternos();

    /**
     * Busca equipos externos por su nombre.
     *
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos que coinciden con la búsqueda.
     */
    List<DTOEquipo> buscarEquiposExternos(String texto);
}