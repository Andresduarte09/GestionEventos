/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.EventoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOEvento;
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
}