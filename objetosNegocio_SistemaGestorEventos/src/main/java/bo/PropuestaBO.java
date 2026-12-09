/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.EventoAdapter;
import adapters.InventarioAdapter;
import adapters.PropuestaAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import interfaces.IPropuestaBO;
import dto.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import modelo.Evento;
import modelo.Inventario;
import modelo.Propuesta;

/**
 * Clase encargada de administrar las propuestas y conservar
 * las selecciones de recursos correspondientes a cada evento.
 * @author Andre
 */
public class PropuestaBO implements IPropuestaBO {
    private static PropuestaBO instancia;
    private final AlmacenDatos almacen;
    private final Map<Integer, DTOInventario> seleccionesPorEvento = new HashMap<>();
    private final List<DTOPropuesta> propuestas;

    /**
     * Constructor privado de PropuestaBO.
     * @param almacen Almacén de datos del sistema.
     */
    private PropuestaBO(AlmacenDatos almacen) {
        this.almacen = almacen;
        this.propuestas = new ArrayList<>();
    }

    /**
     * Obtiene la instancia única de PropuestaBO.
     * @return Instancia de PropuestaBO.
     */
    public static synchronized PropuestaBO getInstance() {
        return getInstance(AlmacenDatos.getInstance());
    }

    /**
     * Obtiene la instancia única de PropuestaBO con el almacén indicado.
     * @param almacen Almacén de datos del sistema.
     * @return Instancia de PropuestaBO.
     */
    public static synchronized PropuestaBO getInstance(AlmacenDatos almacen) {
        if (instancia == null) {
            instancia = new PropuestaBO(almacen);
        }
        return instancia;
    }

    /**
     * Construye una propuesta con los recursos del evento actual.
     * La propuesta es temporal y se prepara para su posterior almacenamiento.
     * @param idEvento Identificador del evento.
     * @param folio Folio de la propuesta.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return Propuesta construida.
     * @throws IllegalStateException Si no se ha establecido un evento.
     */
    @Override
    public DTOPropuesta crearPropuesta(int idEvento, String folio, String horarioMontaje, String horarioDesmontaje, String comentarios, DTOInventario seleccion) {
        if (idEvento <= 0) {
            throw new IllegalStateException("No se ha establecido un evento.");
        }
        DTOPropuesta propuesta = new DTOPropuesta();
        propuesta.setIdEvento(idEvento);
        propuesta.setFolio(folio);
        propuesta.setHorarioMontaje(horarioMontaje);
        propuesta.setHorarioDesmontaje(horarioDesmontaje);
        propuesta.setComentarios(comentarios == null ? "" : comentarios.trim());
        propuesta.setInventario(seleccion);
        return propuesta;
    }

    /**
     * Guarda una propuesta nueva o actualiza la propuesta existente del evento,
     * conservando su identificador y folio para mantener el historial de cotizaciones.
     * @param propuesta Propuesta que se desea guardar.
     * @return Copia de la propuesta guardada o null si no se recibió una propuesta.
     * @throws IllegalArgumentException Si el evento no existe o la propuesta no tiene inventario.
     */
    @Override
    public synchronized DTOPropuesta guardar(DTOPropuesta propuesta) {
        if (propuesta == null) {
            return null;
        }
        Propuesta propuestaDominio = PropuestaAdapter.toDomain(propuesta);
        if (!existeEvento(propuestaDominio.idEvento())) {
            throw new IllegalArgumentException("El evento no existe.");
        }
        if (propuestaDominio.inventario() == null) {
            throw new IllegalArgumentException("La propuesta no tiene inventario.");
        }
        // Conservar el identificador y folio existentes.
        if (propuesta.getIdPropuesta() <= 0) {
            for (DTOPropuesta anterior : propuestas) {
                if (anterior.getIdEvento() == propuesta.getIdEvento()) {
                    propuesta.setIdPropuesta(anterior.getIdPropuesta());
                    propuesta.setFolio(anterior.getFolio());
                    break;
                }
            }
        }
        if (propuesta.getIdPropuesta() <= 0) {
            int id = 1;
            for (DTOPropuesta p : propuestas) {
                if (p.getIdPropuesta() >= id) {
                    id = p.getIdPropuesta() + 1;
                }
            }
            propuesta.setIdPropuesta(id);
        }
        if (propuesta.getFolio() == null || propuesta.getFolio().isBlank()) {
            propuesta.setFolio("Propuesta-" + propuesta.getIdPropuesta());
        }
        propuestas.removeIf(p -> p.getIdPropuesta() == propuesta.getIdPropuesta());
        propuestas.add(copiarPropuesta(propuesta));
        return copiarPropuesta(propuesta);
    }

    /**
     * Consulta una propuesta mediante su identificador.
     * @param idPropuesta Identificador de la propuesta.
     * @return Copia de la propuesta encontrada o null si no existe.
     */
    @Override
    public synchronized DTOPropuesta consultar(int idPropuesta) {
        for (DTOPropuesta propuestaDTO : propuestas) {
            Propuesta propuestaDominio = PropuestaAdapter.toDomain(propuestaDTO);
            if (propuestaDominio.id() == idPropuesta) {
                return copiarPropuesta(propuestaDTO);
            }
        }
        return null;
    }

    /**
     * Consulta la selección de recursos correspondiente a un evento.
     * @param idEvento Identificador del evento.
     * @return Copia de la selección o un inventario vacío si no existen recursos seleccionados.
     * @throws IllegalArgumentException Si el evento no existe.
     */
    @Override
    public synchronized DTOInventario consultarSeleccion(int idEvento) {
        if (!existeEvento(idEvento)) {
            throw new IllegalArgumentException("El evento no existe.");
        }
        DTOInventario seleccion = seleccionesPorEvento.get(idEvento);
        return seleccion == null ? new DTOInventario() : copiarInventario(seleccion);
    }

    /**
     * Actualiza la selección de recursos de un evento, conservando
     * los recursos que no fueron modificados.
     * @param idEvento Identificador del evento.
     * @param cambios Inventario con los cambios solicitados.
     * @throws IllegalArgumentException Si el evento no existe o los cambios son nulos.
     */
    @Override
    public synchronized void actualizarSeleccion(int idEvento, DTOInventario cambios) {
        if (!existeEvento(idEvento) || cambios == null) {
            throw new IllegalArgumentException("Evento o selección inválidos.");
        }
        DTOInventario seleccion = consultarSeleccion(idEvento);
        Inventario cambiosDominio = InventarioAdapter.toDomain(cambios);
        DTOInventario copia = InventarioAdapter.toDTO(cambiosDominio);
        for (DTOServicio cambio : copia.getServicios()) {
            seleccion.getServicios().removeIf(s -> s.getIdServicio() == cambio.getIdServicio());
            if (cambio.isSeleccionado()) {
                seleccion.getServicios().add(cambio);
            }
        }
        for (DTOEquipo cambio : copia.getEquipos()) {
            seleccion.getEquipos().removeIf(e -> e.getIdEquipo() == cambio.getIdEquipo());
            if (cambio.getCantidadSeleccionada() > 0) {
                seleccion.getEquipos().add(cambio);
            }
        }
        for (DTOPersonal cambio : copia.getPersonal()) {
            seleccion.getPersonal().removeIf(p -> p.getIdEspecialidad() == cambio.getIdEspecialidad());
            if (cambio.getCantidad() > 0) {
                seleccion.getPersonal().add(cambio);
            }
        }
        seleccionesPorEvento.put(idEvento, seleccion);
    }

    /**
     * Verifica la existencia de un evento en el almacén.
     * @param idEvento Identificador del evento.
     * @return true si el evento existe, false en caso contrario.
     */
    private boolean existeEvento(int idEvento) {
        for (DTOEvento eventoDTO : almacen.getEventos()) {
            Evento evento = EventoAdapter.toDomain(eventoDTO);
            if (evento.id() == idEvento) {
                return true;
            }
        }
        return false;
    }

    /**
     * Genera una copia independiente de una propuesta.
     * @param origen Propuesta original.
     * @return Copia de la propuesta.
     */
    private DTOPropuesta copiarPropuesta(DTOPropuesta origen) {
        DTOPropuesta copia = new DTOPropuesta();
        copia.setIdPropuesta(origen.getIdPropuesta());
        copia.setIdEvento(origen.getIdEvento());
        copia.setFolio(origen.getFolio());
        copia.setHorarioMontaje(origen.getHorarioMontaje());
        copia.setHorarioDesmontaje(origen.getHorarioDesmontaje());
        copia.setComentarios(origen.getComentarios());
        copia.setEstadoFolio(origen.getEstadoFolio());
        copia.setInventario(copiarInventario(origen.getInventario()));
        return copia;
    }

    /**
     * Genera una copia independiente de los recursos de un inventario.
     * @param origen Inventario original.
     * @return Copia del inventario o null si el inventario original es nulo.
     */
    private DTOInventario copiarInventario(DTOInventario origen) {
        if (origen == null) {
            return null;
        }
        DTOInventario copia = new DTOInventario();
        copia.setDisponibilidad(origen.getDisponibilidad());
        if (origen.getServicios() != null) {
            for (DTOServicio servicio : origen.getServicios()) {
                DTOServicio nuevo = new DTOServicio(servicio.getIdServicio(), servicio.getNombre(), servicio.getDescripcion(), servicio.isSeleccionado(), servicio.getObservaciones());
                nuevo.setPrecioReferencia(servicio.getPrecioReferencia());
                copia.getServicios().add(nuevo);
            }
        }
        if (origen.getEquipos() != null) {
            for (DTOEquipo equipo : origen.getEquipos()) {
                DTOEquipo nuevo = new DTOEquipo(equipo.getIdEquipo(), equipo.getNombre(), equipo.getDisponibilidad(), equipo.getCantidadSeleccionada());
                nuevo.setPrecioReferencia(equipo.getPrecioReferencia());
                copia.getEquipos().add(nuevo);
            }
        }
        if (origen.getPersonal() != null) {
            for (DTOPersonal personal : origen.getPersonal()) {
                DTOPersonal nuevo = new DTOPersonal(personal.getIdEspecialidad(), personal.getEspecialidad(), personal.getCantidad(), personal.getHorasMontaje(), personal.getHorasOperacion(), personal.getHorasDesmontaje());
                nuevo.setPrecioReferencia(personal.getPrecioReferencia());
                copia.getPersonal().add(nuevo);
            }
        }
        return copia;
    }
}