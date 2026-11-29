/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.fachada;

import dto.DTOOrdenServicio;
import negocioCotizacion.interfaces.ISubsistemaCotizacion;
import java.util.List;
import negocioOrden.gestor.GestorOrden;
import negocioOrden.interfaces.ISubsistemaOrden;

public class FachadaOrden implements ISubsistemaOrden {

    private final GestorOrden gestorOrden;

    public FachadaOrden(ISubsistemaCotizacion subsistemaCotizacion) {
        this.gestorOrden = new GestorOrden(subsistemaCotizacion);
    }

    @Override
    public void establecerContextoOrden(int idEvento, int idCotizacion, int idVersion) {
        gestorOrden.establecerContextoOrden(idEvento, idCotizacion, idVersion);
    }

    @Override
    public List<String> obtenerServiciosCotizados() {
        return gestorOrden.obtenerServiciosCotizados();
    }

    @Override
    public List<String> obtenerRecursosCotizados(int idCotizacion) {
        return gestorOrden.obtenerRecursosCotizados(idCotizacion);
    }

    @Override
    public boolean registrarDecisionCotizacion(String tipoDecision, List<String> elementosSeleccionados) {
        return gestorOrden.registrarDecisionCotizacion(tipoDecision, elementosSeleccionados);
    }
    
    @Override
    public DTOOrdenServicio generarOrdenServicio(int idEvento, int idCotizacion, List<String> serviciosAceptados) {

        return gestorOrden.generarOrdenServicio(
                idEvento,
                idCotizacion,
                serviciosAceptados
        );
    }
    


    @Override
    public DTOOrdenServicio consultarOrdenPorId(int idOrden) {
        return gestorOrden.consultarOrdenPorId(idOrden);
    }

    @Override
    public List<DTOOrdenServicio> consultarTodasOrdenes() {
        return gestorOrden.consultarTodasOrdenes();
    }
}