/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioModificacion.gestor;

import bo.ConfigPropuestaBO;
import bo.EventoBO;
import bo.PropuestaBO;
import bo.RecursoBO;
import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOInventario;
import dto.DTORecurso;
import interfaces.IConfigPropuestaBO;
import interfaces.IEventoBO;
import interfaces.IPropuestaBO;
import interfaces.IRecursoBO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import negocioEvento.interfaces.ISubsistemaEvento;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;

/**
 * 
 * @author Andres
 */
public class GestorModificacion {
    private final ISubsistemaEvento subsistemaEvento;
    private final ISubsistemaPropuesta subsistemaPropuesta;
    private final IEventoBO eventoBO;
    private final IRecursoBO recursoBO;

    public GestorModificacion(ISubsistemaEvento subsistemaEvento, ISubsistemaPropuesta subsistemaPropuesta) {
        this(subsistemaEvento, subsistemaPropuesta, new EventoBO(), new RecursoBO(), PropuestaBO.getInstance(), ConfigPropuestaBO.getInstance());
    }

    public GestorModificacion(ISubsistemaEvento subsistemaEvento, ISubsistemaPropuesta subsistemaPropuesta, IEventoBO eventoBO, IRecursoBO recursoBO, IPropuestaBO propuestaBO, IConfigPropuestaBO configPropuestaBO) {
        this.subsistemaEvento = subsistemaEvento;
        this.subsistemaPropuesta = subsistemaPropuesta;
        this.eventoBO = eventoBO;
        this.recursoBO = recursoBO;
    }

    /**
     * Obtiene todos los eventos desde el subsistema de eventos
     * y conserva únicamente los que tienen estado confirmado.
     */
    public List<DTOEvento> recuperarEventosConfirmados() {
        List<DTOEvento> todos = subsistemaEvento.consultarTodosLosEventos();
        List<DTOEvento> confirmados = new ArrayList<>();

        if (todos == null) {
            return confirmados;
        }

        for (DTOEvento evento : todos) {
            if (esEventoConfirmado(evento)) {
                confirmados.add(evento);
            }
        }

        return confirmados;
    }

    private boolean esEventoConfirmado(DTOEvento evento) {
        return evento != null
                && ESTADO_CONFIRMADO.equalsIgnoreCase(
                        evento.getEstadoAtencion() == null
                                ? ""
                                : evento.getEstadoAtencion().trim()
                );
    }

    /**
     * Parte de los eventos confirmados y aplica el filtro de elegibilidad.
     * No modifica ni elimina eventos de la lista original.
     */
    public List<DTOEvento> recuperarEventosModificables() {
        List<DTOEvento> confirmados = recuperarEventosConfirmados();
        List<DTOEvento> modificables = new ArrayList<>();

        for (DTOEvento evento : confirmados) {
            if (validarFechaParaElegibilidad(evento.getFechaEvento())) {
                modificables.add(evento);
            }
        }

        return modificables;
    }

    /**
     * Recupera el evento y verifica que esté confirmado y dentro del plazo
     * permitido para editarse.
     */
    public DTOEvento cargarEventoSeleccionado(int idEvento) {
        DTOEvento evento = subsistemaEvento.consultarInformacionEvento(idEvento);
        validarElegibilidadActual(evento);
        return evento;
    }

    /**
     * Recupera los recursos solicitados del evento.
     * Son DTODetalleSolicitud, no DTOInventario.
     */
    public List<DTODetalleSolicitud> recuperarRecursosSolicitados(int idEvento) {
        List<DTODetalleSolicitud> recursos = subsistemaEvento.consultarRecursosEvento(idEvento);
        return recursos == null ? new ArrayList<>() : new ArrayList<>(recursos);
    }

    /**
     * Recupera el inventario de propuesta del evento.
     * Esta operación también establece en el subsistema de propuestas
     * el contexto del evento mediante obtenerResumen(idEvento).
     */
    public DTOInventario recuperarInventarioPropuesta(int idEvento) {
        return subsistemaPropuesta.obtenerResumen(idEvento);
    }

    /**
     * Valida los datos recibidos y confirma los cambios en un solo paso
     * mediante los objetos de negocio.
     *
     * Si inventarioPropuesta es null, no modifica el inventario de propuesta.
     */
    public boolean aplicarCambiosConfirmados(DTOEvento datosEvento, List<DTODetalleSolicitud> recursosEvento, DTOInventario inventarioPropuesta) {
        if (datosEvento == null || datosEvento.getIdEvento() <= 0) {
            throw new IllegalArgumentException(
                    "Los datos editados del evento son inválidos."
            );
        }
        DTOEvento eventoActual = subsistemaEvento.consultarInformacionEvento(datosEvento.getIdEvento());
        validarElegibilidadActual(eventoActual);
        if (!validarDatosEditados(datosEvento)) {
            throw new IllegalArgumentException("Los datos editados del evento son inválidos.");
        }
        if (!validarFechaParaElegibilidad(datosEvento.getFechaEvento())) {
            throw new IllegalArgumentException(
                "La fecha del evento debe ser posterior a los próximos siete días."
            );
        }
        List<DTODetalleSolicitud> recursosValidados = validarYPrepararRecursos(datosEvento.getIdEvento(), recursosEvento);

        DTOEvento datosConfirmar = copiarEvento(datosEvento);
        datosConfirmar.setDetallesSolicitud(recursosValidados);

        DTOEvento confirmado = eventoBO.confirmarDatos(datosConfirmar);

        if (confirmado == null) {
            return false;
        }


        return true;
    }
    private static final int DIAS_MINIMOS_ANTICIPACION = 7;
    private static final String ESTADO_CONFIRMADO = "Orden generada";
    private void validarElegibilidadActual(DTOEvento eventoActual) {
        if (!esEventoConfirmado(eventoActual)) {
            throw new IllegalStateException(
                    "El evento no tiene una orden generada y no se puede modificar."
            );
        }

        if (!validarFechaParaElegibilidad(eventoActual.getFechaEvento())) {
            throw new IllegalStateException(
                    "El evento está dentro del plazo de "
                    + DIAS_MINIMOS_ANTICIPACION
                    + " días y no se puede modificar."
            );
        }
    }

    private boolean validarDatosEditados(DTOEvento datosEvento) {
        return datosEvento != null
                && datosEvento.getIdEvento() > 0
                && datosEvento.getTipoEvento() != null
                && !datosEvento.getTipoEvento().isBlank()
                && datosEvento.getUbicacion() != null
                && !datosEvento.getUbicacion().isBlank()
                && datosEvento.getFechaEvento() != null
                && datosEvento.getHoraInicio() != null
                && datosEvento.getHoraFin() != null
                && datosEvento.getNumAsistentes() > 0;
    }

    private boolean validarFechaParaElegibilidad(LocalDate fechaEvento) {
        return fechaEvento != null && fechaEvento.isAfter(LocalDate.now().plusDays(DIAS_MINIMOS_ANTICIPACION));
    }

    private List<DTODetalleSolicitud> validarYPrepararRecursos(int idEvento, List<DTODetalleSolicitud> recursos) {
        if (recursos == null) {
            throw new IllegalArgumentException(
                    "La lista de recursos no puede ser nula."
            );
        }

        List<DTODetalleSolicitud> preparados = new ArrayList<>();
        Set<Integer> idsRecursos = new HashSet<>();

        for (DTODetalleSolicitud recurso : recursos) {
            if (recurso == null) {
                throw new IllegalArgumentException(
                        "La lista contiene un recurso nulo."
                );
            }

            if (recurso.getIdRecurso() <= 0) {
                throw new IllegalArgumentException(
                        "Un recurso no tiene un identificador válido."
                );
            }

            if (recurso.getCantidadEstimada() < 0) {
                throw new IllegalArgumentException(
                        "La cantidad de un recurso no puede ser negativa."
                );
            }

            if (!idsRecursos.add(recurso.getIdRecurso())) {
                throw new IllegalArgumentException(
                        "La lista contiene un recurso duplicado."
                );
            }

            DTORecurso catalogo = recursoBO.consultarRecurso(recurso.getIdRecurso());

            if (catalogo == null) {
                throw new IllegalArgumentException(
                        "No existe el recurso con ID "
                        + recurso.getIdRecurso() + "."
                );
            }

            if (recurso.getCantidadEstimada() == 0) {
                continue;
            }

            DTODetalleSolicitud copia = copiarDetalle(recurso);
            copia.setIdEvento(idEvento);
            copia.setCategoriaSolicitada(catalogo.getTipoRecurso());
            copia.setDescripcionSolicitud(catalogo.getNombre());
            preparados.add(copia);
        }
        return preparados;
    }

    private DTOEvento copiarEvento(DTOEvento origen) {
        DTOEvento copia = new DTOEvento();
        copia.setIdEvento(origen.getIdEvento());
        copia.setIdCliente(origen.getIdCliente());
        copia.setTipoEvento(origen.getTipoEvento());
        copia.setFechaEvento(origen.getFechaEvento());
        copia.setUbicacion(origen.getUbicacion());
        copia.setFechaRegistro(origen.getFechaRegistro());
        copia.setNumAsistentes(origen.getNumAsistentes());
        copia.setNecesidadesIniciales(origen.getNecesidadesIniciales());
        copia.setHoraInicio(origen.getHoraInicio());
        copia.setHoraFin(origen.getHoraFin());
        copia.setObservaciones(origen.getObservaciones());
        copia.setEstadoAtencion(origen.getEstadoAtencion());
        copia.setIdLocalEvento(origen.getIdLocalEvento());
        return copia;
    }

    private DTODetalleSolicitud copiarDetalle(DTODetalleSolicitud origen) {
        DTODetalleSolicitud copia = new DTODetalleSolicitud();
        copia.setIdDetalleSolicitud(origen.getIdDetalleSolicitud());
        copia.setIdRecurso(origen.getIdRecurso());
        copia.setIdEvento(origen.getIdEvento());
        copia.setCategoriaSolicitada(origen.getCategoriaSolicitada());
        copia.setDescripcionSolicitud(origen.getDescripcionSolicitud());
        copia.setPreferencias(origen.getPreferencias());
        copia.setCantidadEstimada(origen.getCantidadEstimada());
        copia.setObservaciones(origen.getObservaciones());
        return copia;
    }
}