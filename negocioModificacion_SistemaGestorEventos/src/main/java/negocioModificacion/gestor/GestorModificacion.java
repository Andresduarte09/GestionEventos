/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioModificacion.gestor;

import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOInventario;
import dto.DTOPropuesta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import negocioEvento.interfaces.ISubsistemaEvento;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;

/**
 * 
 * @author Andres
 */
public class GestorModificacion {

    /*
     * Ajusta este valor si el estado exacto que utiliza AlmacenDatos
     * para indicar que la orden fue generada es distinto.
     */
    private static final String ESTADO_EVENTO_CONFIRMADO = "Orden generada";

    /*
     * La fecha del evento debe ser posterior a hoy + 7 días.
     * Por lo tanto, un evento que ocurre exactamente dentro de 7 días
     * no se considera modificable.
     */
    private static final int DIAS_MINIMOS_ANTICIPACION = 7;

    private final ISubsistemaEvento subsistemaEvento;
    private final ISubsistemaPropuesta subsistemaPropuesta;

    public GestorModificacion(
            ISubsistemaEvento subsistemaEvento,
            ISubsistemaPropuesta subsistemaPropuesta) {

        this.subsistemaEvento = Objects.requireNonNull(subsistemaEvento);
        this.subsistemaPropuesta = Objects.requireNonNull(subsistemaPropuesta);
    }

    /**
     * Obtiene todos los eventos desde el subsistema de eventos
     * y conserva únicamente los que tienen estado confirmado.
     */
    public List<DTOEvento> recuperarEventosConfirmados() {
        List<DTOEvento> todos =
                subsistemaEvento.consultarTodosLosEventos();

        List<DTOEvento> confirmados = new ArrayList<>();

        if (todos == null) {
            return confirmados;
        }

        for (DTOEvento evento : todos) {
            if (evento != null && esEventoConfirmado(evento)) {
                confirmados.add(evento);
            }
        }

        return confirmados;
    }

    /**
     * Parte de los eventos confirmados y aplica el filtro de elegibilidad.
     * No modifica ni elimina eventos de la lista original.
     */
    public List<DTOEvento> recuperarEventosModificables() {
        List<DTOEvento> confirmados = recuperarEventosConfirmados();
        List<DTOEvento> modificables = new ArrayList<>();

        for (DTOEvento evento : confirmados) {
            if (esEventoModificable(evento)) {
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
        if (idEvento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del evento no es válido."
            );
        }

        DTOEvento evento =
                subsistemaEvento.consultarInformacionEvento(idEvento);

        if (evento == null) {
            throw new IllegalStateException(
                    "No existe el evento seleccionado."
            );
        }

        if (!esEventoConfirmado(evento)) {
            throw new IllegalStateException(
                    "El evento no tiene estado de orden generada."
            );
        }

        if (!esEventoModificable(evento)) {
            throw new IllegalStateException(
                    "El evento ocurre dentro de los próximos "
                    + DIAS_MINIMOS_ANTICIPACION
                    + " días y no se puede modificar."
            );
        }

        return evento;
    }

    /**
     * Recupera los recursos solicitados del evento.
     * Son DTODetalleSolicitud, no DTOInventario.
     */
    public List<DTODetalleSolicitud> recuperarRecursosSolicitados(
            int idEvento) {

        validarIdEvento(idEvento);

        DTOEvento evento =
                subsistemaEvento.consultarInformacionEvento(idEvento);

        if (evento == null) {
            throw new IllegalStateException(
                    "No existe el evento para consultar sus recursos."
            );
        }

        if (!esEventoConfirmado(evento)) {
            throw new IllegalStateException(
                    "Solo se consultan recursos de eventos confirmados."
            );
        }

        List<DTODetalleSolicitud> recursos =
                subsistemaEvento.consultarRecursosEvento(idEvento);

        return recursos == null
                ? new ArrayList<>()
                : new ArrayList<>(recursos);
    }

    /**
     * Recupera el inventario de propuesta del evento.
     * Esta operación también establece en el subsistema de propuestas
     * el contexto del evento mediante obtenerResumen(idEvento).
     */
    public DTOInventario recuperarInventarioPropuesta(int idEvento) {
        validarIdEvento(idEvento);

        DTOEvento evento =
                subsistemaEvento.consultarInformacionEvento(idEvento);

        if (evento == null || !esEventoConfirmado(evento)) {
            throw new IllegalStateException(
                    "No existe un evento confirmado con ese identificador."
            );
        }

        return subsistemaPropuesta.obtenerResumen(idEvento);
    }

    /**
     * Valida primero los datos recibidos y luego coordina las actualizaciones.
     *
     * Si inventarioPropuesta es null, no modifica el inventario de propuesta.
     */
    public boolean aplicarCambiosConfirmados(
            DTOEvento datosEvento,
            List<DTODetalleSolicitud> recursosEvento,
            DTOInventario inventarioPropuesta) {

        if (datosEvento == null) {
            throw new IllegalArgumentException(
                    "Los datos del evento son obligatorios."
            );
        }

        validarIdEvento(datosEvento.getIdEvento());

        DTOEvento eventoActual =
                subsistemaEvento.consultarInformacionEvento(
                        datosEvento.getIdEvento()
                );

        if (eventoActual == null) {
            throw new IllegalStateException(
                    "El evento que intentas modificar ya no existe."
            );
        }

        /*
         * La elegibilidad se valida con la fecha actualmente almacenada,
         * no con una fecha nueva que venga en el formulario.
         */
        validarElegibilidadActual(eventoActual);

        if (!validarDatosEditados(datosEvento)) {
            throw new IllegalArgumentException(
                    "Los datos editados del evento son inválidos."
            );
        }

        List<DTODetalleSolicitud> recursosValidados =
                validarYPrepararRecursos(
                        datosEvento.getIdEvento(),
                        recursosEvento
                );

        /*
         * El subsistema de propuestas conserva su contexto interno.
         * Se establece el evento antes de enviar el inventario actualizado.
         */
        if (inventarioPropuesta != null) {
            DTOInventario inventarioActual =
                    subsistemaPropuesta.obtenerResumen(
                            datosEvento.getIdEvento()
                    );

            if (inventarioActual == null) {
                throw new IllegalStateException(
                        "No se encontró el inventario de la propuesta."
                );
            }
        }

        /*
         * La aplicación no tiene una transacción común entre subsistemas.
         * Se ejecutan las operaciones validadas y se propagan errores
         * para que la presentación informe el fallo.
         */
        DTOEvento actualizado =
                subsistemaEvento.actualizarEvento(datosEvento);

        if (actualizado == null) {
            return false;
        }

        subsistemaEvento.reemplazarRecursosEvento(
                datosEvento.getIdEvento(),
                recursosValidados
        );

        if (inventarioPropuesta != null) {
            DTOPropuesta propuestaActualizada =
                    subsistemaPropuesta.actualizarPropuesta(
                            inventarioPropuesta
                    );

            if (propuestaActualizada == null) {
                return false;
            }
        }

        return true;
    }

    private boolean esEventoConfirmado(DTOEvento evento) {
        return evento != null
                && ESTADO_EVENTO_CONFIRMADO.equalsIgnoreCase(
                        textoNormalizado(evento.getEstadoAtencion())
                );
    }

    private boolean esEventoModificable(DTOEvento evento) {
        return evento != null
                && esEventoConfirmado(evento)
                && validarFechaParaElegibilidad(evento.getFechaEvento());
    }

    private void validarElegibilidadActual(DTOEvento eventoActual) {
        if (!esEventoConfirmado(eventoActual)) {
            throw new IllegalStateException(
                    "El evento ya no está confirmado."
            );
        }

        if (!validarFechaParaElegibilidad(eventoActual.getFechaEvento())) {
            throw new IllegalStateException(
                    "El evento ya está dentro del plazo de "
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
                && datosEvento.getNumAsistentes() > 0;
    }

    private boolean validarFechaParaElegibilidad(LocalDate fechaEvento) {
        if (fechaEvento == null) {
            return false;
        }

        LocalDate limite =
                LocalDate.now().plusDays(DIAS_MINIMOS_ANTICIPACION);

        return fechaEvento.isAfter(limite);
    }

    private List<DTODetalleSolicitud> validarYPrepararRecursos(
            int idEvento,
            List<DTODetalleSolicitud> recursos) {

        if (recursos == null) {
            throw new IllegalArgumentException(
                    "La lista de recursos del evento es obligatoria."
            );
        }

        List<DTODetalleSolicitud> preparados = new ArrayList<>();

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

            /*
             * Cantidad cero significa retirar el recurso; no se vuelve
             * a guardar como un detalle de solicitud.
             */
            if (recurso.getCantidadEstimada() == 0) {
                continue;
            }

            DTODetalleSolicitud copia = copiarDetalle(recurso);
            copia.setIdEvento(idEvento);
            preparados.add(copia);
        }

        return preparados;
    }

    private DTODetalleSolicitud copiarDetalle(
            DTODetalleSolicitud origen) {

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

    private void validarIdEvento(int idEvento) {
        if (idEvento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del evento no es válido."
            );
        }
    }

    private String textoNormalizado(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
