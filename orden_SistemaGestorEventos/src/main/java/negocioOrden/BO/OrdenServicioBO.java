/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.BO;

import adapters.OrdenServicioAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOOrdenServicio;
import java.util.ArrayList;
import java.util.List;
import modelo.OrdenServicio;
import negocioOrden.interfaces.IOrdenServicioBO;

/**
 * 
 * @author Andres
 */
public class OrdenServicioBO implements IOrdenServicioBO {

    private final AlmacenDatos almacen;

    public OrdenServicioBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    @Override
    public DTOOrdenServicio guardar(DTOOrdenServicio dto) {
        synchronized (almacen) {
            OrdenServicio nueva = OrdenServicioAdapter.toDomain(dto);

            boolean yaExiste = almacen.getOrdenes().stream()
                    .map(OrdenServicioAdapter::toDomain)
                    .anyMatch(o -> o.idCotizacion() == nueva.idCotizacion());

            if (yaExiste) {
                throw new IllegalStateException(
                        "Ya existe una orden para esta cotización."
                );
            }

            int nuevoId = almacen.getOrdenes().stream()
                    .mapToInt(DTOOrdenServicio::getIdOrden)
                    .max()
                    .orElse(0) + 1;

            OrdenServicio ordenConId = new OrdenServicio(
                    nuevoId,
                    nueva.idEvento(),
                    nueva.idCotizacion(),
                    nueva.idVersion(),
                    nueva.fechaGeneracion(),
                    nueva.fechaEvento(),
                    nueva.horaInicioEvento(),
                    nueva.horaFinEvento(),
                    nueva.horarioMontaje(),
                    nueva.horarioDesmontaje(),
                    nueva.comentariosPropuesta(),
                    nueva.ubicacionEvento(),
                    nueva.idLocalEvento(),
                    nueva.numeroAsistentes(),
                    nueva.subtotal(),
                    nueva.porcentajeDescuento(),
                    nueva.importeDescuento(),
                    nueva.importeIVA(),
                    nueva.total(),
                    nueva.serviciosAutorizados(),
                    nueva.conceptosAutorizados()
            );

            DTOOrdenServicio dtoGuardado =
                    OrdenServicioAdapter.toDTO(ordenConId);

            almacen.registrarOrden(dtoGuardado);
            return dtoGuardado;
        }
    }

    @Override
    public DTOOrdenServicio consultarOrdenPorId(int idOrden) {
        for (DTOOrdenServicio dto : almacen.getOrdenes()) {
            OrdenServicio orden = OrdenServicioAdapter.toDomain(dto);

            if (orden.id() == idOrden) {
                return OrdenServicioAdapter.toDTO(orden);
            }
        }

        return null;
    }

    @Override
    public List<DTOOrdenServicio> consultarTodasOrdenes() {
        List<DTOOrdenServicio> resultado = new ArrayList<>();

        for (DTOOrdenServicio dto : almacen.getOrdenes()) {
            resultado.add(
                    OrdenServicioAdapter.toDTO(
                            OrdenServicioAdapter.toDomain(dto)
                    )
            );
        }   
        return resultado;
    }
}