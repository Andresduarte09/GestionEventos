/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.BO;

import com.mycompany.persistencia.AlmacenDatos;
import dto.*;
import dto.DTODecisionCliente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import negocioOrden.interfaces.IDecisionClienteBO;

public class DecisionClienteBO implements IDecisionClienteBO {

    private final AlmacenDatos almacen;

    public DecisionClienteBO(AlmacenDatos almacen) {
        if (almacen == null) {
            throw new IllegalArgumentException("AlmacenDatos no puede ser nulo.");
        }
        this.almacen = almacen;
    }

    @Override
    public DTOCotizacion consultarCotizacion(int idCotizacion) {
        return almacen.getCotizaciones().stream().filter(c -> c.getID() == idCotizacion).findFirst().orElse(null);
    }

    @Override
    public DTOEvento consultarEvento(int idEvento) {
        return almacen.getEventos().stream().filter(e -> e.getIdEvento() == idEvento).findFirst().orElse(null);
    }

    @Override
    public DTODecisionCliente consultarDecisionVersion(int idVersion) {
        return almacen.getDecisionesCliente().stream().filter(d -> d.getIdVersion() == idVersion)
                .max(java.util.Comparator.comparingInt(DTODecisionCliente::getIdDecision)).orElse(null);
    }

    @Override
    public DTODecisionCliente guardar(DTODecisionCliente decision) {
        int id = almacen.getDecisionesCliente().stream().mapToInt(DTODecisionCliente::getIdDecision).max().orElse(0) + 1;
        decision.setIdDecision(id);
        almacen.registrarDecisionCliente(decision);
        return decision;
    }

    @Override
    public List<DTODecisionCliente> consultarDecisiones() {
        if (almacen.getDecisionesCliente() == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(almacen.getDecisionesCliente());
    }

}
