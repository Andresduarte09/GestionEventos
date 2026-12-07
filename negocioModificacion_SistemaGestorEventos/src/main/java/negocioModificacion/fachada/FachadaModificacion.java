/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioModificacion.fachada;

import dto.DTODetalleSolicitud;
import dto.DTOEvento;
import dto.DTOInventario;
import java.util.List;
import java.util.Objects;
import negocioEvento.interfaces.ISubsistemaEvento;
import negocioModificacion.gestor.GestorModificacion;
import negocioModificacion.interfaces.ISubsistemaModificacion;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;

/**
 * 
 * @author Andres
 */
public class FachadaModificacion implements ISubsistemaModificacion {

    private final GestorModificacion gestor;

    public FachadaModificacion(
            ISubsistemaEvento subsistemaEvento,
            ISubsistemaPropuesta subsistemaPropuesta) {

        this.gestor = new GestorModificacion(
                Objects.requireNonNull(subsistemaEvento, "El subsistema de eventos es obligatorio."),
                Objects.requireNonNull(subsistemaPropuesta, "El subsistema de propuestas es obligatorio.")
        );
    }

    @Override
    public List<DTOEvento> obtenerEventosConfirmados() {
        return gestor.recuperarEventosConfirmados();
    }

    @Override
    public List<DTOEvento> obtenerEventosModificables() {
        return gestor.recuperarEventosModificables();
    }

    @Override
    public DTOEvento consultarEventoSeleccionado(int idEvento) {
        return gestor.cargarEventoSeleccionado(idEvento);
    }

    @Override
    public List<DTODetalleSolicitud> consultarRecursosEvento(int idEvento) {
        return gestor.recuperarRecursosSolicitados(idEvento);
    }

    @Override
    public DTOInventario consultarInventarioPropuesta(int idEvento) {
        return gestor.recuperarInventarioPropuesta(idEvento);
    }

    @Override
    public boolean confirmar(
            DTOEvento datosEvento,
            List<DTODetalleSolicitud> recursosEvento,
            DTOInventario inventarioPropuesta) {

        return gestor.aplicarCambiosConfirmados(
                datosEvento,
                recursosEvento,
                inventarioPropuesta
        );
    }
}
