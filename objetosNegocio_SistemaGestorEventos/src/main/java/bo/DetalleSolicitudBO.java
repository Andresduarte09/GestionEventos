    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.DetalleSolicitudAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import java.util.ArrayList;
import modelo.DetalleSolicitud;
import interfaces.IDetalleSolicitudBO;
import java.util.List;

/**
 * 
 * @author Andres
 */
public class DetalleSolicitudBO implements IDetalleSolicitudBO {

    private final AlmacenDatos almacen;

    public DetalleSolicitudBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    public DetalleSolicitudBO(){
        this(AlmacenDatos.getInstance());
    }
    @Override
    public DTODetalleSolicitud crearDetalleSolicitud(DTODetalleSolicitud detalleDTO) {
        DetalleSolicitud detalle = DetalleSolicitudAdapter.toDomain(detalleDTO);
        int nuevoId = almacen.getDetallesSolicitud().stream()
                .mapToInt(DTODetalleSolicitud::getIdDetalleSolicitud)
                .max()
                .orElse(0) + 1;

        DetalleSolicitud detalleConId = new DetalleSolicitud(
                nuevoId,
                detalle.idEvento(),
                detalle.idRecurso(),
                detalle.categoria(),
                detalle.descripcion(),
                detalle.preferencias(),
                detalle.cantidad(),
                detalle.observaciones()
        );

        DTODetalleSolicitud dtoGuardado =
                DetalleSolicitudAdapter.toDTO(detalleConId);

        almacen.getDetallesSolicitud().add(dtoGuardado);

        for (DTOEvento evento : almacen.getEventos()) {
            if (evento.getIdEvento() == detalleConId.idEvento()) {
                if (evento.getDetallesSolicitud() == null) {
                    evento.setDetallesSolicitud(new ArrayList<>());
                }
                evento.getDetallesSolicitud().add(dtoGuardado);
                break;
            }
        }

        return dtoGuardado;
    }

    @Override
    public void eliminarPorEvento(int idEvento) {
        almacen.getDetallesSolicitud()
                .removeIf(detalle -> detalle.getIdEvento() == idEvento);

        for (DTOEvento evento : almacen.getEventos()) {
            if (evento.getIdEvento() == idEvento
                    && evento.getDetallesSolicitud() != null) {
                evento.getDetallesSolicitud().clear();
            }
        }
    }
    
    @Override
    public List<DTODetalleSolicitud> consultarPorEvento(int idEvento) {
        if (idEvento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del evento no es válido."
            );
        }
        List<DTODetalleSolicitud> resultado = new ArrayList<>();
        for (DTODetalleSolicitud dto : almacen.getDetallesSolicitud()) {
            if (dto != null && dto.getIdEvento() == idEvento) {
                resultado.add(
                        DetalleSolicitudAdapter.toDTO(
                                DetalleSolicitudAdapter.toDomain(dto)
                        )
                );
            }
        }
        return resultado;
    }
}