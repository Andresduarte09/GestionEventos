/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.gestor;

import interfaces.IReservaBO;
import interfaces.IRecursoBO;
import interfaces.ILocalEventoBO;
import interfaces.ILevantamientoBO;
import interfaces.IDetalleSolicitudBO;
import bo.ReservaBO;
import bo.RecursoBO;
import bo.LocalEventoBO;
import bo.LevantamientoBO;
import bo.DetalleSolicitudBO;
import interfaces.IEventoBO;
import bo.EventoBO;
import interfaces.IClienteBO;
import bo.ClienteBO;
import dto.DTOCliente;
import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOEjecucionEvento;
import dto.DTOLevantamiento;
import dto.DTOLocalEvento;
import dto.DTORecurso;
import dto.DTOReserva;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author Andres
 */
public class GestorEventos {
    private IEventoBO iEventoBO;
    private IClienteBO iClienteBO;
    private IRecursoBO iRecursoBO;
    private ILocalEventoBO iLocalEventoBO;
    private ILevantamientoBO iLevantamientoBO;
    private IDetalleSolicitudBO iDetalleSolicitudBO;
    private IReservaBO iReservaBO;
    private static final int DURACION_EVENTO_HORAS = 5;
    private Map<Integer, Integer> seleccionRecursos = new LinkedHashMap<>();

    public GestorEventos() {
        this.iEventoBO = new EventoBO();
        this.iClienteBO = new ClienteBO();
        this.iRecursoBO = new RecursoBO();
        this.iLocalEventoBO = new LocalEventoBO();
        this.iLevantamientoBO = new LevantamientoBO();
        this.iDetalleSolicitudBO = new DetalleSolicitudBO();
        this.iReservaBO = new ReservaBO();
    }

    public DTOCliente obtenerCliente(String telefono) {
        return iClienteBO.consultarPorTelefono(telefono);
    }

    public DTOCliente crearCliente(DTOCliente datos) {
        return iClienteBO.guardar(datos);
    }

    public DTOEvento crearEvento(DTOEvento datos) {

        if (validarDatosEvento(datos)) {

            if (datos.getHoraFin() == null
                    && datos.getHoraInicio() != null) {

                datos.setHoraFin(
                        datos.getHoraInicio()
                                .plusHours(DURACION_EVENTO_HORAS));
            }

            return iEventoBO.guardar(datos);
        }

        return null;
    }

    public boolean validarDatosEvento(DTOEvento datos) {

        return datos != null && datos.getNumAsistentes() > 0;
    }

    public DTOEvento consultarEvento(int idEvento) {
        return iEventoBO.consultar(idEvento);
    }
    
    public DTOEvento actualizarEvento(DTOEvento evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento no puede ser nulo.");
        }

        if (evento.getIdEvento() <= 0) {
            throw new IllegalArgumentException("El evento no tiene un ID válido.");
        }

        DTOEvento existente = iEventoBO.consultar(evento.getIdEvento());

        if (existente == null) {
            throw new IllegalStateException(
                "No existe el evento con ID " + evento.getIdEvento()
            );
        }
        
        if (evento.getHoraFin() == null && evento.getHoraInicio() != null) {
            evento.setHoraFin(evento.getHoraInicio().plusHours(DURACION_EVENTO_HORAS));
        }
        iEventoBO.actualizar(evento);
        return iEventoBO.consultar(evento.getIdEvento());
    }
    
    public DTORecurso obtenerRecurso(int idRecurso) {
        return iRecursoBO.consultarRecurso(idRecurso);
    }

    public List<DTORecurso> obtenerCatalogoRecursos() {
        return iRecursoBO.obtenerTodosLosRecursos();
    }

    public DTODetalleSolicitud crearRecurso(
            DTODetalleSolicitud datos) {

        if (datos == null) {
            return null;
        }

        DTORecurso recursoValidado = iRecursoBO.consultarRecurso(datos.getIdRecurso());

        if (recursoValidado != null) {

            datos.setCategoriaSolicitada(recursoValidado.getTipoRecurso());

            datos.setDescripcionSolicitud(recursoValidado.getNombre());

            creaDetalleSolicitud(datos);

            return datos;
        }

        return null;
    }

    public void actualizarRecursos(
            String categoria, Map<Integer, Integer> cantidades) {

        seleccionRecursos.entrySet().removeIf(entry -> {

            DTORecurso r = iRecursoBO.consultarRecurso(entry.getKey());

            return r != null && r.getTipoRecurso().equalsIgnoreCase(categoria);
        });

        seleccionRecursos.putAll(cantidades);
    }

    public Map<Integer, Integer> obtenerRecursosSeleccionados() {
        return seleccionRecursos;
    }

    public void guardarRecursos(int idEvento) {
        iDetalleSolicitudBO.eliminarPorEvento(idEvento);
        for (Map.Entry<Integer, Integer> entry : seleccionRecursos.entrySet()) {

            DTODetalleSolicitud detalle = new DTODetalleSolicitud();

            detalle.setIdEvento(idEvento);
            detalle.setIdRecurso(entry.getKey());
            detalle.setCantidadEstimada(entry.getValue());

            crearRecurso(detalle);
        }

        seleccionRecursos.clear();
    }
    
    public void limpiarRecursosSeleccionados() {
        seleccionRecursos.clear();
    }
    public List<DTOReserva> consultarReservas(LocalDate fecha) {
        return iReservaBO.consultar(fecha);
    }
    private void creaDetalleSolicitud(
            DTODetalleSolicitud datos) {

        iDetalleSolicitudBO.crearDetalleSolicitud(datos);
    }

    public DTOLevantamiento registrarLevantamiento(DTOLevantamiento datos) {

        return iLevantamientoBO.guardar(datos);
    }

    public DTOLocalEvento consultarLocal(int idLocalEvento) {
        return iLocalEventoBO.consultar(idLocalEvento);
    }

    public boolean validarDatosLocal(DTOLocalEvento datos) {
        return datos != null && datos.getCapacidad() > 0;
    }

    public List<DTOLocalEvento> obtenerLocalesDisponibles(DTOEvento evento, String tipoLocal) {

        if (evento == null || tipoLocal == null || evento.getHoraInicio() == null || evento.getHoraFin() == null) {
            return new ArrayList<>();
        }

        List<DTOLocalEvento> localesCandidatos = iLocalEventoBO.obtenerLocalFiltrado(tipoLocal, evento.getNumAsistentes());

        List<DTOReserva> reservasDelDia = iReservaBO.consultar(evento.getFechaEvento());

        return crearListaLocalEventos(localesCandidatos, reservasDelDia, evento);
    }

    private List<DTOLocalEvento> crearListaLocalEventos(List<DTOLocalEvento> localesCandidatos, List<DTOReserva> reservas, DTOEvento evento) {
        List<DTOLocalEvento> disponibles = new ArrayList<>();
        for (DTOLocalEvento local : localesCandidatos) {
            boolean ocupado = false;
            for (DTOReserva reserva : reservas) {
                if (reserva.getIdLocalEvento()
                        != local.getIdLocalEvento()) {
                    continue;
                }

                if (reserva.getIdEvento() == evento.getIdEvento()) {
                    continue;
                }

                if (reserva.getFecha() == null
                        || !reserva.getFecha().equals(evento.getFechaEvento())) {
                    continue;
                }

                boolean chocan =
                        evento.getHoraInicio().isBefore(reserva.getHoraFin())
                        && evento.getHoraFin().isAfter(reserva.getHoraInicio());

                if (chocan) {
                    ocupado = true;
                    break;
                }
            }
            if (!ocupado) {
                disponibles.add(local);
            }
        }
        return disponibles;
    }

    /**
     * Guarda el local seleccionado en el evento.
     */
    public DTOEvento seleccionarLocal(int idEvento, int idLocalEvento) {
        DTOEvento evento = iEventoBO.consultar(idEvento);

        if (evento == null) {
            throw new IllegalArgumentException("El evento no existe.");
        }

        if (evento.getFechaEvento() == null || evento.getHoraInicio() == null || evento.getHoraFin() == null) {
                throw new IllegalStateException("El evento necesita fecha y horarios válidos."
            );
        }

        List<DTOLocalEvento> disponibles = obtenerLocalesDisponibles(evento,evento.getUbicacion());

        boolean disponible = disponibles.stream()
                .anyMatch(local ->
                        local.getIdLocalEvento() == idLocalEvento);

        if (!disponible) {
            throw new IllegalStateException("El local seleccionado no está disponible.");
        }

        DTOReserva reserva = new DTOReserva();
        reserva.setIdEvento(evento.getIdEvento());
        reserva.setIdLocalEvento(idLocalEvento);
        reserva.setFecha(evento.getFechaEvento());
        reserva.setHoraInicio(evento.getHoraInicio());
        reserva.setHoraFin(evento.getHoraFin());
        reserva.setEstado("Reservado");
        iReservaBO.guardar(reserva);

        evento.setIdLocalEvento(idLocalEvento);
        iEventoBO.actualizar(evento);
        return evento;
    }
    public DTOCliente consultarClientePorId(int idCliente) {
        if (idCliente <= 0) {
            return null;
        }
        return iClienteBO.consultarPorId(idCliente);
    }
    
    public List<DTOEvento> consultarTodosLosEventos() {
        return iEventoBO.consultarTodos();
    }

    public List<DTODetalleSolicitud> consultarRecursosEvento(int idEvento) {
        if (idEvento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del evento no es válido."
            );
        }

        if (iEventoBO.consultar(idEvento) == null) {
            throw new IllegalStateException(
                    "No existe el evento con ID " + idEvento + "."
            );
        }

        return iDetalleSolicitudBO.consultarPorEvento(idEvento);
    }

    /**
     * Reemplaza los recursos solicitados para un evento.
     *
     * Valida toda la lista antes de borrar los detalles actuales.
     * Una cantidad de cero retira ese recurso.
     */
    public void reemplazarRecursosEvento(
            int idEvento,
            List<DTODetalleSolicitud> recursos) {

        if (idEvento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del evento no es válido."
            );
        }

        if (iEventoBO.consultar(idEvento) == null) {
            throw new IllegalStateException(
                    "No existe el evento con ID " + idEvento + "."
            );
        }

        if (recursos == null) {
            throw new IllegalArgumentException(
                    "La lista de recursos no puede ser nula."
            );
        }

        /*
         * Validar antes de eliminar los datos existentes. Se evita borrar
         * el contenido actual si la nueva selección contiene un recurso inválido.
         */
        Set<Integer> idsRecursos = new HashSet<>();

        for (DTODetalleSolicitud detalle : recursos) {
            if (detalle == null) {
                throw new IllegalArgumentException(
                        "La lista contiene un recurso nulo."
                );
            }

            if (detalle.getIdRecurso() <= 0) {
                throw new IllegalArgumentException(
                        "Un recurso no tiene un identificador válido."
                );
            }

            if (detalle.getCantidadEstimada() < 0) {
                throw new IllegalArgumentException(
                        "La cantidad de un recurso no puede ser negativa."
                );
            }

            if (!idsRecursos.add(detalle.getIdRecurso())) {
                throw new IllegalArgumentException(
                        "La lista contiene un recurso duplicado."
                );
            }

            if (iRecursoBO.consultarRecurso(detalle.getIdRecurso()) == null) {
                throw new IllegalArgumentException(
                        "No existe el recurso con ID "
                        + detalle.getIdRecurso() + "."
                );
            }
        }

        /*
         * Las validaciones terminaron; ahora se reemplazan los detalles.
         * Se reutilizan las operaciones que ya tiene el subsistema.
         */
        iDetalleSolicitudBO.eliminarPorEvento(idEvento);

        for (DTODetalleSolicitud detalle : recursos) {
            if (detalle.getCantidadEstimada() == 0) {
                continue;
            }

            DTODetalleSolicitud nuevo = new DTODetalleSolicitud();
            nuevo.setIdEvento(idEvento);
            nuevo.setIdRecurso(detalle.getIdRecurso());
            nuevo.setCantidadEstimada(detalle.getCantidadEstimada());
            nuevo.setPreferencias(detalle.getPreferencias());
            nuevo.setObservaciones(detalle.getObservaciones());

            /*
             * crearRecurso valida el ID contra el catálogo, completa categoría
             * y descripción, y finalmente persiste el detalle.
             */
            DTODetalleSolicitud guardado = crearRecurso(nuevo);

            if (guardado == null) {
                throw new IllegalStateException(
                        "No se pudo guardar el recurso con ID "
                        + detalle.getIdRecurso() + "."
                );
            }
        }
    }


    /**
     * Delega en la capa de negocio el registro de ejecución y cierre.
     *
     * @param ejecucion datos reales del evento.
     * @return ejecución registrada.
     * @author lui
     */
    public DTOEjecucionEvento registrarEjecucionCierre(DTOEjecucionEvento ejecucion) {
        return iEventoBO.registrarEjecucionCierre(ejecucion);
    }

    /**
     * Consulta los datos de ejecución registrados para un evento.
     *
     * @param idEvento identificador del evento.
     * @return ejecución encontrada o {@code null}.
     * @author lui
     */
    public DTOEjecucionEvento consultarEjecucionPorEvento(int idEvento) {
        return iEventoBO.consultarEjecucionPorEvento(idEvento);
    }
}
