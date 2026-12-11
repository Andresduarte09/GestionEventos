/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.DetalleSolicitudAdapter;
import adapters.EventoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTODetalleSolicitud;
import dto.DTOEjecucionEvento;
import adapters.EjecucionEventoAdapter;
import java.time.LocalDateTime;
import modelo.EjecucionEvento;
import dto.DTOEvento;
import modelo.DetalleSolicitud;
import modelo.Evento;
import interfaces.IEventoBO;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Ale
 */
public class EventoBO implements IEventoBO {

    private final AlmacenDatos almacen;

    public EventoBO() {
        this(AlmacenDatos.getInstance());
    }

    public EventoBO(AlmacenDatos almacen) {
        this.almacen = (almacen);
    }

    @Override
    public DTOEvento guardar(DTOEvento eventoDTO) {
        Evento evento = EventoAdapter.toDomain(eventoDTO);

        int nuevoId = almacen.getEventos().stream()
                .mapToInt(DTOEvento::getIdEvento)
                .max()
                .orElse(0) + 1;

        Evento eventoConId = new Evento(
                nuevoId,
                evento.idCliente(),
                evento.tipo(),
                evento.fecha(),
                evento.ubicacion(),
                evento.fechaRegistro(),
                evento.numeroAsistentes(),
                evento.necesidadesIniciales(),
                evento.horaInicio(),
                evento.horaFin(),
                evento.observaciones(),
                evento.estadoAtencion(),
                evento.idLocalEvento(),
                evento.detalles()
        );
        DTOEvento dtoGuardado = EventoAdapter.toDTO(eventoConId);
        almacen.registrarEvento(dtoGuardado);
        return dtoGuardado;
    }

    @Override
    public DTOEvento consultar(int idEvento) {
        for (DTOEvento dto : almacen.getEventos()) {
            Evento evento = EventoAdapter.toDomain(dto);

            if (evento.id() == idEvento) {
                return EventoAdapter.toDTO(evento);
            }
        }

        return null;
    }

    @Override
    public void actualizar(DTOEvento eventoDTO) {
        Evento evento = EventoAdapter.toDomain(eventoDTO);
        DTOEvento dtoActualizado = EventoAdapter.toDTO(evento);

        for (int i = 0; i < almacen.getEventos().size(); i++) {
            if (almacen.getEventos().get(i).getIdEvento() == evento.id()) {
                almacen.getEventos().set(i, dtoActualizado);
                return;
            }
        }
    }
    
    @Override
    public List<DTOEvento> consultarTodos() {
        List<DTOEvento> resultado = new ArrayList<>();

        for (DTOEvento dto : almacen.getEventos()) {
            if (dto != null) {
                resultado.add(
                        EventoAdapter.toDTO(
                                EventoAdapter.toDomain(dto)
                        )
                );
            }
        }
        return resultado;
    }

    @Override
    public DTOEvento confirmarDatos(DTOEvento datosEvento) {
        if (datosEvento == null) {
            throw new IllegalArgumentException(
                    "Los datos del evento no pueden ser nulos."
            );
        }
        synchronized (almacen) {
            Evento evento = EventoAdapter.toDomain(datosEvento);

            int indice = -1;
            for (int i = 0; i < almacen.getEventos().size(); i++) {
                if (almacen.getEventos().get(i).getIdEvento() == evento.id()) {
                    indice = i;
                    break;
                }
            }

            if (indice < 0) {
                throw new IllegalStateException(
                        "No existe el evento con ID " + evento.id() + "."
                );
            }

            List<DTODetalleSolicitud> restantes = new ArrayList<>();
            for (DTODetalleSolicitud detalle : almacen.getDetallesSolicitud()) {
                if (detalle.getIdEvento() != evento.id()) {
                    restantes.add(detalle);
                }
            }

            int siguienteId = restantes.stream()
                    .mapToInt(DTODetalleSolicitud::getIdDetalleSolicitud)
                    .max()
                    .orElse(0) + 1;

            List<DTODetalleSolicitud> nuevos = new ArrayList<>();
            for (DetalleSolicitud detalle : evento.detalles()) {
                DetalleSolicitud detalleConId = new DetalleSolicitud(
                        siguienteId++,
                        evento.id(),
                        detalle.idRecurso(),
                        detalle.categoria(),
                        detalle.descripcion(),
                        detalle.preferencias(),
                        detalle.cantidad(),
                        detalle.observaciones()
                );
                nuevos.add(DetalleSolicitudAdapter.toDTO(detalleConId));
            }

            DTOEvento actualizado = EventoAdapter.toDTO(evento);
            actualizado.setDetallesSolicitud(new ArrayList<>(nuevos));

            almacen.getDetallesSolicitud().clear();
            almacen.getDetallesSolicitud().addAll(restantes);
            almacen.getDetallesSolicitud().addAll(nuevos);
            almacen.getEventos().set(indice, actualizado);

            return EventoAdapter.toDTO(EventoAdapter.toDomain(actualizado));
        }
    }


    /**
     * Registra los datos reales de ejecución y cierra el evento asociado.
     * La operación valida la existencia de la orden, su relación con el
     * evento y que el evento todavía no tenga un cierre registrado.
     *
     * @param datos DTO con la información real capturada en la pantalla.
     * @return DTO de ejecución con su identificador y fecha de registro.
     * @throws IllegalArgumentException si los datos son incompletos o inválidos.
     * @throws IllegalStateException si el evento u orden no existen, no
     * corresponden entre sí o el evento ya fue cerrado.
     * @author lui
     */
    @Override
    public DTOEjecucionEvento registrarEjecucionCierre(DTOEjecucionEvento datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos de ejecución son obligatorios.");
        }
        if (datos.getIdEvento() <= 0 || datos.getIdOrden() <= 0
                || datos.getFechaReal() == null
                || datos.getHoraInicioReal() == null
                || datos.getHoraTerminoReal() == null) {
            throw new IllegalArgumentException("Completa el evento, la orden, la fecha y los horarios reales.");
        }
        if (!datos.getHoraTerminoReal().isAfter(datos.getHoraInicioReal())) {
            throw new IllegalArgumentException("La hora de término debe ser posterior a la hora de inicio.");
        }

        synchronized (almacen) {
            DTOEvento evento = almacen.getEventos().stream()
                    .filter(e -> e.getIdEvento() == datos.getIdEvento())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No existe el evento seleccionado."));

            boolean ordenValida = almacen.getOrdenes().stream()
                    .anyMatch(o -> o.getIdOrden() == datos.getIdOrden()
                            && o.getIdEvento() == datos.getIdEvento());

            if (!ordenValida) {
                throw new IllegalStateException("La orden no existe o no pertenece al evento seleccionado.");
            }

            if ("Cerrado".equalsIgnoreCase(evento.getEstadoAtencion())
                    || almacen.getEjecucionesEvento().stream()
                    .anyMatch(e -> e.getIdEvento() == datos.getIdEvento())) {
                throw new IllegalStateException("El evento ya tiene una ejecución registrada o está cerrado.");
            }

            int nuevoId = almacen.getEjecucionesEvento().stream()
                    .mapToInt(DTOEjecucionEvento::getIdEjecucion)
                    .max()
                    .orElse(0) + 1;

            datos.setIdEjecucion(nuevoId);
            datos.setFechaRegistro(LocalDateTime.now());

            EjecucionEvento dominio = EjecucionEventoAdapter.toDomain(datos);
            DTOEjecucionEvento registro = EjecucionEventoAdapter.toDTO(dominio);

            // El registro y el cambio de estado se realizan dentro del mismo bloqueo.
            almacen.registrarEjecucionEvento(registro);
            evento.setEstadoAtencion("Cerrado");

            return EjecucionEventoAdapter.toDTO(
                    EjecucionEventoAdapter.toDomain(registro)
            );
        }
    }

    /**
     * Recupera la ejecución registrada para un evento específico.
     *
     * @param idEvento identificador del evento consultado.
     * @return DTO de ejecución o {@code null} cuando todavía no existe.
     * @author lui
     */
    @Override
    public DTOEjecucionEvento consultarEjecucionPorEvento(int idEvento) {
        return almacen.getEjecucionesEvento().stream()
                .filter(e -> e.getIdEvento() == idEvento)
                .findFirst()
                .map(EjecucionEventoAdapter::toDomain)
                .map(EjecucionEventoAdapter::toDTO)
                .orElse(null);
    }
}
