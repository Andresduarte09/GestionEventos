/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.BO;

/**
 *
 * @author Andres
 */

import com.mycompany.persistencia.AlmacenDatos;
import dto.*;
import java.util.ArrayList;
import java.util.List;
import negocioOrden.interfaces.IOrdenServicioBO;

public class OrdenServicioBO implements IOrdenServicioBO {
    private final AlmacenDatos almacen;

    public OrdenServicioBO(AlmacenDatos almacen) {
        this.almacen = java.util.Objects.requireNonNull(almacen);
    }

    @Override
    public DTOOrdenServicio guardar(DTOOrdenServicio orden) {
        // La validación y el registro se realizan juntos para evitar órdenes duplicadas.
        synchronized (almacen) {
            if (almacen.getOrdenes().stream().anyMatch(o -> o.getIdCotizacion() == orden.getIdCotizacion())) {
                throw new IllegalStateException("Ya existe una orden para esta cotización.");
            }
            orden.setIdOrden(almacen.getOrdenes().stream().mapToInt(DTOOrdenServicio::getIdOrden).max().orElse(0) + 1);
            almacen.registrarOrden(orden);
            return orden;
        }
    }

    @Override
    public DTOOrdenServicio consultarOrdenPorId(int idOrden) {
        return almacen.getOrdenes().stream().filter(o -> o.getIdOrden() == idOrden).findFirst().orElse(null);
    }

    @Override
    public List<DTOOrdenServicio> consultarTodasOrdenes() {
        return new ArrayList<>(almacen.getOrdenes());
    }
}
