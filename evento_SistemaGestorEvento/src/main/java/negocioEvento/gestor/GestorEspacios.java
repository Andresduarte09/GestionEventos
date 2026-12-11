package negocioEvento.gestor;

import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOLocalEvento;
import dto.DTOReserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GestorEspacios {
    private final AlmacenDatos almacen = AlmacenDatos.getInstance();

    public List<DTOLocalEvento> consultar(LocalDate fecha, LocalTime inicio,
            LocalTime fin, int asistentes, String tipo) {
        if (fecha == null || inicio == null || fin == null || inicio.equals(fin) || asistentes <= 0) {
            throw new IllegalArgumentException("Revisa la fecha, horario y capacidad.");
        }
        if (fecha.atTime(inicio).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El horario de inicio no puede estar en el pasado.");
        }
        if (tipo == null || !List.of("Salón", "Jardín", "Auditorio").contains(tipo)) {
            throw new IllegalArgumentException("Selecciona un tipo de espacio valido.");
        }
        synchronized (almacen) {
            List<DTOLocalEvento> disponibles = new ArrayList<>();
            for (DTOLocalEvento local : almacen.getLocalesEvento()) {
                if (local.getCapacidad() < asistentes || (!tipo.isBlank()
                        && !tipo.equalsIgnoreCase(local.getTipoLocal()))) continue;
                boolean ocupado = false;
                for (DTOReserva reserva : almacen.getReservas()) {
                    if (reserva.getIdLocalEvento() != 0 && reserva.getIdLocalEvento() != local.getIdLocalEvento()) continue;
                    if ("Cancelada".equalsIgnoreCase(reserva.getEstado())) continue;
                    if (reserva.getFecha() == null || reserva.getHoraInicio() == null || reserva.getHoraFin() == null) continue;
                    LocalDateTime a = fecha.atTime(inicio);
                    LocalDateTime b = terminar(fecha, inicio, fin);
                    LocalDateTime c = reserva.getFecha().atTime(reserva.getHoraInicio());
                    LocalDateTime d = terminar(reserva.getFecha(), reserva.getHoraInicio(), reserva.getHoraFin());
                    if (a.isBefore(d) && c.isBefore(b)) { ocupado = true; break; }
                }
                if (!ocupado) disponibles.add(local);
            }
            return disponibles;
        }
    }

    private LocalDateTime terminar(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        return (fin.isAfter(inicio) ? fecha : fecha.plusDays(1)).atTime(fin);
    }

    public void registrar(int idLocal, LocalDate fecha, LocalTime inicio, LocalTime fin, int asistentes, String tipo) {
        synchronized (almacen) {
            if (consultar(fecha, inicio, fin, asistentes, tipo).stream().noneMatch(l -> l.getIdLocalEvento() == idLocal)) {
                throw new IllegalStateException("El espacio ya no esta disponible.");
            }
            DTOReserva reserva = new DTOReserva();
            reserva.setIdReserva(almacen.getReservas().stream().mapToInt(DTOReserva::getIdReserva).max().orElse(0) + 1);
            reserva.setIdLocalEvento(idLocal);
            reserva.setFecha(fecha);
            reserva.setHoraInicio(inicio);
            reserva.setHoraFin(fin);
            reserva.setEstado("Reservado");
            almacen.getReservas().add(reserva);
        }
    }
}
