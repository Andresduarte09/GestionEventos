/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.LocalEventoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOLocalEvento;
import dto.DTOReserva;
import java.util.ArrayList;
import java.util.List;
import modelo.LocalEvento;
import interfaces.ILocalEventoBO;

/**
 *
 * @author Ale
 */
public class LocalEventoBO implements ILocalEventoBO {

    //Estados que se hacen que local se considere como activo
    private static final String ESTADO_TENTATIVA = "Tentativa";
    private static final String ESTADO_CONFIRMADA = "Confirmada";

    private final AlmacenDatos almacen;

    public LocalEventoBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    public LocalEventoBO() {
        this(AlmacenDatos.getInstance());
    }

    @Override
    public DTOLocalEvento guardar(DTOLocalEvento dto) {
        LocalEvento local = LocalEventoAdapter.toDomain(dto);
        DTOLocalEvento dtoGuardado = LocalEventoAdapter.toDTO(local);
        almacen.getLocalesEvento().add(dtoGuardado);
        return dtoGuardado;
    }

    @Override
    public DTOLocalEvento consultar(int idLocalEvento) {
        for (DTOLocalEvento dto : almacen.getLocalesEvento()) {
            LocalEvento local = LocalEventoAdapter.toDomain(dto);

            if (local.id() == idLocalEvento) {
                return LocalEventoAdapter.toDTO(local);
            }
        }
        return null;
    }

    @Override
    public List<DTOLocalEvento> obtenerLocalFiltrado(
            String tipoLocal,
            int asistentes) {

        List<DTOLocalEvento> filtrados = new ArrayList<>();

        for (DTOLocalEvento dto : almacen.getLocalesEvento()) {
            LocalEvento local = LocalEventoAdapter.toDomain(dto);

            boolean coincideTipo = tipoLocal == null
                    || (local.tipo() != null
                    && local.tipo().equalsIgnoreCase(tipoLocal));

            if (coincideTipo && local.capacidad() >= asistentes) {
                filtrados.add(LocalEventoAdapter.toDTO(local));
            }
        }
        return filtrados;
    }

    @Override
    public List<DTOLocalEvento> obtenerLocales(String nombre, String tipoLocal, int capacidad) {
        List<DTOLocalEvento> filtrados = new ArrayList<>();

        for (DTOLocalEvento dto : almacen.getLocalesEvento()) {
            boolean coincideNombre = nombre == null || nombre.isBlank()
                    || (dto.getNombreLocal() != null
                    && dto.getNombreLocal().toLowerCase().contains(nombre.trim().toLowerCase()));

            boolean coincideTipo = tipoLocal == null || tipoLocal.isBlank()
                    || (dto.getTipoLocal() != null
                    && dto.getTipoLocal().equalsIgnoreCase(tipoLocal.trim()));

            boolean coincideCapacidad = capacidad <= 0 || dto.getCapacidad() >= capacidad;

            if (coincideNombre && coincideTipo && coincideCapacidad) {
                filtrados.add(dto);
            }
        }
        return filtrados;
    }

    @Override
    public DTOLocalEvento actualizarLocal(DTOLocalEvento datos) {
        List<DTOLocalEvento> locales = almacen.getLocalesEvento();

        for (int i = 0; i < locales.size(); i++) {
            if (locales.get(i).getIdLocalEvento() == datos.getIdLocalEvento()) {
                LocalEvento local = LocalEventoAdapter.toDomain(datos);
                DTOLocalEvento dtoActualizado = LocalEventoAdapter.toDTO(local);
                locales.set(i, dtoActualizado);
                return dtoActualizado;
            }
        }
        throw new IllegalArgumentException("No existe un local con el id " + datos.getIdLocalEvento());
    }

    @Override
    public boolean existeLocal(String nombre, String tipoLocal) {
        if (nombre == null || tipoLocal == null) {
            return false;
        }

        String nombreLimpio = nombre.trim();
        String tipoLimpio = tipoLocal.trim();

        for (DTOLocalEvento dto : almacen.getLocalesEvento()) {
            boolean mismoNombre = dto.getNombreLocal() != null
                    && dto.getNombreLocal().trim().equalsIgnoreCase(nombreLimpio);
            boolean mismoTipo = dto.getTipoLocal() != null
                    && dto.getTipoLocal().trim().equalsIgnoreCase(tipoLimpio);

            if (mismoNombre && mismoTipo) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean eliminarLocal(int idLocalEvento) {
        boolean eliminado = almacen.getLocalesEvento()
                .removeIf(dto -> dto.getIdLocalEvento() == idLocalEvento);

        if (!eliminado) {
            throw new IllegalArgumentException("No existe un local con el id " + idLocalEvento);
        }
        return true;
    }

    @Override
    public boolean tieneReservasActivas(int idLocalEvento) {
        for (DTOReserva reserva : almacen.getReservas()) {
            boolean activa = ESTADO_TENTATIVA.equalsIgnoreCase(reserva.getEstado())
                    || ESTADO_CONFIRMADA.equalsIgnoreCase(reserva.getEstado());

            if (reserva.getIdLocalEvento() == idLocalEvento && activa) {
                return true;
            }
        }
        return false;
    }
}
