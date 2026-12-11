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
}