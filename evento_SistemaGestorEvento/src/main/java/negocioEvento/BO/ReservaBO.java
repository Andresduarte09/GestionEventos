/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.BO;

import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOReserva;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import negocioEvento.interfaces.IReservaBO;


/**
 *
 * @author Andres
 */
public class ReservaBO implements IReservaBO {
    
    private final AlmacenDatos almacen;

    public ReservaBO() {
        this(AlmacenDatos.getInstance());
    }

    public ReservaBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    @Override
    public List<DTOReserva> consultar(LocalDate fecha) {
        List<DTOReserva> reservasEncontradas = new ArrayList<>();
        for (DTOReserva r : almacen.getReservas()) {
            if (r.getFecha() != null && r.getFecha().equals(fecha)) {
                reservasEncontradas.add(r);
            }
        }
        return reservasEncontradas;
    }

    @Override
    public void guardar(DTOReserva reserva) {
        //esta parte actualiza una reserva del evento
        //si ya estaba reservado
        for (DTOReserva existente : almacen.getReservas()) {
            if (existente.getIdEvento() == reserva.getIdEvento()) {
                existente.setFecha(reserva.getFecha());
                existente.setHoraInicio(reserva.getHoraInicio());
                existente.setHoraFin(reserva.getHoraFin());
                existente.setIdLocalEvento(reserva.getIdLocalEvento());
                existente.setEstado(reserva.getEstado());
                return;
            }
        }

        int nuevoId = almacen.getReservas().stream().mapToInt(DTOReserva::getIdReserva).max().orElse(0) + 1;

        reserva.setIdReserva(nuevoId);
        reserva.setEstado("Reservado");
        almacen.getReservas().add(reserva);
    }
}