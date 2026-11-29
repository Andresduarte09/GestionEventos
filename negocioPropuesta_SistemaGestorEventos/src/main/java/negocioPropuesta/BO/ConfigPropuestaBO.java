/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioPropuesta.BO;

import com.mycompany.persistencia.AlmacenDatos;
import subsistemaInfraestructura.interfaces.ISubsistemaInfraestructura;
import negocioPropuesta.interfaces.IConfigPropuestaBO;
import dto.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de la lógica de negocio para la configuración de propuestas.
 * Combina el inventario propio del almacén de datos con el del proveedor externo.
 * Se implementa como Singleton.
 *
 * @author Andre
 */
public class ConfigPropuestaBO implements IConfigPropuestaBO {

    /** Única instancia de la clase. */
    private static ConfigPropuestaBO instancia;

    /** Almacén de datos con la información propia del sistema. */
    private final AlmacenDatos almacen;

    /** Subsistema de infraestructura que provee equipos externos. */
    private final ISubsistemaInfraestructura proveedorExterno;

    /**
     * @param almacen almacén de datos del sistema.
     * @param proveedorExterno subsistema que provee equipos externos.
     */
    private ConfigPropuestaBO(AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {
        this.almacen = almacen;
        this.proveedorExterno = proveedorExterno;
    }

    /**
     * Obtiene la instancia única de la clase, creándola si aún no existe.
     *
     * @param almacen almacén de datos del sistema.
     * @param proveedorExterno subsistema que provee equipos externos.
     * @return la instancia única de ConfigPropuestaBO singleton
     */
    public static synchronized ConfigPropuestaBO getInstance(AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {

        if (instancia == null) {
            instancia = new ConfigPropuestaBO(almacen, proveedorExterno);
        }

        return instancia;
    }

    /**
     * Guarda el detalle de una solicitud.
     *
     * @param detalle detalle de la solicitud a guardar.
     * @return el detalle guardado, o nulo si el detalle recibido es nulo.
     */
    @Override
    public DTODetalleSolicitud guardarDetalleSolicitud(DTODetalleSolicitud detalle) {

        if (detalle == null) {
            return null;
        }

        almacen.getDetallesSolicitud().add(detalle);

        return detalle;
    }

    /**
     * Consulta los detalles de solicitud asociados a un evento.
     *
     * @param idEvento identificador del evento.
     * @return lista de detalles del evento; vacía si el evento no existe o no tiene detalles.
     */
    @Override
    public List<DTODetalleSolicitud> consultarDetallesPorEvento(int idEvento) {

        for (DTOEvento evento : almacen.getEventos()) {

            if (evento.getIdEvento() == idEvento) {

                if (evento.getDetallesSolicitud() == null) {
                    return new ArrayList<>();
                }

                return new ArrayList<>(evento.getDetallesSolicitud());
            }
        }

        return new ArrayList<>();
    }

    /**
     * Consulta los servicios disponibles.
     *
     * @return lista de servicios.
     */
    @Override
    public List<DTOServicio> consultarServicios() {
        return new ArrayList<>(almacen.getServicios());
    }

    /**
     * Consulta los equipos disponibles, tanto propios como de proveedores externos.
     *
     * @return lista de equipos.
     * @throws IllegalStateException si un equipo externo comparte ID con uno propio.
     */
    @Override
    public List<DTOEquipo> consultarEquipos() {

        List<DTOEquipo> equipos = new ArrayList<>(almacen.getEquipos());

        for (DTOEquipo externo : proveedorExterno.consultarEquipos()) {

            if (equipos.stream().anyMatch(e -> e.getIdEquipo() == externo.getIdEquipo())) {

                throw new IllegalStateException(
                        "ID de equipo duplicado entre inventario propio y proveedor: " + externo.getIdEquipo());
            }

            equipos.add(externo);
        }

        return equipos;
    }

    /**
     * Consulta el personal disponible.
     *
     * @return lista de personal.
     */
    @Override
    public List<DTOPersonal> consultarPersonal() {
        return new ArrayList<>(almacen.getPersonal());
    }

    /**
     * Verifica que los equipos de una selección estén disponibles en la cantidad solicitada.
     *
     * @param seleccion inventario con los recursos seleccionados.
     * @return true si todos los equipos están disponibles y evidentemente false en caso contrario.
     */
    @Override
    public boolean verificarDisponibilidad(DTOInventario seleccion) {

        if (seleccion == null) {
            return false;
        }

        List<DTOEquipo> equipos = consultarEquipos();

        for (DTOEquipo solicitado : seleccion.getEquipos()) {

            boolean disponible = false;

            for (DTOEquipo equipo : equipos) {

                if (equipo.getIdEquipo() == solicitado.getIdEquipo()) {

                    disponible = solicitado.getCantidadSeleccionada() >= 0
                            && solicitado.getCantidadSeleccionada() <= equipo.getDisponibilidad();

                    break;
                }
            }

            if (!disponible) {
                return false;
            }
        }

        return true;
    }
}
