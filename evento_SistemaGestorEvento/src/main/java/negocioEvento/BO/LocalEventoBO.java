/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.BO;

import adapters.LocalEventoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOLocalEvento;
import java.util.ArrayList;
import java.util.List;
import modelo.LocalEvento;
import negocioEvento.interfaces.ILocalEventoBO;

/**
 * 
 * @author Ale
 */
public class LocalEventoBO implements ILocalEventoBO {

    private final AlmacenDatos almacen;

    public LocalEventoBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    public LocalEventoBO(){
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
}