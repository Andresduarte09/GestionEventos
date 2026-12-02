/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.BO;

import adapters.ReservaAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOReserva;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Reserva;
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
        List<DTOReserva> resultado = new ArrayList<>();

        for (DTOReserva dto : almacen.getReservas()) {
            Reserva reserva = ReservaAdapter.toDomain(dto);

            if (reserva.fecha() != null && reserva.fecha().equals(fecha)) {
                resultado.add(ReservaAdapter.toDTO(reserva));
            }
        }

        return resultado;
    }

    @Override
    public void guardar(DTOReserva dto) {
        if (dto == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }

        Reserva reservaNueva = ReservaAdapter.toDomain(dto);

        for (int i = 0; i < almacen.getReservas().size(); i++) {
            Reserva existente = ReservaAdapter.toDomain(
                    almacen.getReservas().get(i)
            );

            if (existente.idEvento() == reservaNueva.idEvento()) {
                Reserva actualizada = new Reserva(
                        existente.id(),
                        reservaNueva.idEvento(),
                        reservaNueva.fecha(),
                        reservaNueva.horaInicio(),
                        reservaNueva.horaFin(),
                        reservaNueva.estado(),
                        reservaNueva.idLocalEvento()
                );

                almacen.getReservas().set(
                        i,
                        ReservaAdapter.toDTO(actualizada)
                );
                return;
            }
        }

        int nuevoId = almacen.getReservas().stream()
                .mapToInt(DTOReserva::getIdReserva)
                .max()
                .orElse(0) + 1;

        Reserva reservaGuardada = new Reserva(
                nuevoId,
                reservaNueva.idEvento(),
                reservaNueva.fecha(),
                reservaNueva.horaInicio(),
                reservaNueva.horaFin(),
                "Reservado",
                reservaNueva.idLocalEvento()
        );

        almacen.getReservas().add(
                ReservaAdapter.toDTO(reservaGuardada)
        );
    }
}