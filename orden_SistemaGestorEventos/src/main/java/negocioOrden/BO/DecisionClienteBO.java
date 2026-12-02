/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.BO;

import adapters.CotizacionAdapter;
import adapters.DecisionClienteAdapter;
import adapters.EventoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOCotizacion;
import dto.DTODecisionCliente;
import dto.DTOEvento;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modelo.Cotizacion;
import modelo.DecisionCliente;
import modelo.Evento;
import negocioOrden.interfaces.IDecisionClienteBO;

/**
 * 
 * @author Armen
 */
public class DecisionClienteBO implements IDecisionClienteBO {

    private final AlmacenDatos almacen;

    public DecisionClienteBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    @Override
    public DTOCotizacion consultarCotizacion(int idCotizacion) {
        for (DTOCotizacion dto : almacen.getCotizaciones()) {
            Cotizacion cotizacion = CotizacionAdapter.toDomain(dto);

            if (cotizacion.id() == idCotizacion) {
                return CotizacionAdapter.toDTO(cotizacion);
            }
        }

        return null;
    }

    @Override
    public DTOEvento consultarEvento(int idEvento) {
        for (DTOEvento dto : almacen.getEventos()) {
            Evento evento = EventoAdapter.toDomain(dto);

            if (evento.id() == idEvento) {
                return EventoAdapter.toDTO(evento);
            }
        }

        return null;
    }

    @Override
    public DTODecisionCliente consultarDecisionVersion(int idVersion) {
        DTODecisionCliente dto = almacen.getDecisionesCliente().stream()
                .filter(d -> DecisionClienteAdapter.toDomain(d).idVersion()
                        == idVersion)
                .max(Comparator.comparingInt(DTODecisionCliente::getIdDecision))
                .orElse(null);

        return DecisionClienteAdapter.toDTO(
                DecisionClienteAdapter.toDomain(dto)
        );
    }

    @Override
    public DTODecisionCliente guardar(DTODecisionCliente dto) {
        if (dto == null) {
            throw new IllegalArgumentException("La decisión no puede ser nula.");
        }

        DecisionCliente decision = DecisionClienteAdapter.toDomain(dto);

        int id = almacen.getDecisionesCliente().stream()
                .mapToInt(DTODecisionCliente::getIdDecision)
                .max()
                .orElse(0) + 1;

        DecisionCliente decisionConId = new DecisionCliente(
                id,
                decision.idCotizacion(),
                decision.idVersion(),
                decision.fecha(),
                decision.tipo(),
                decision.observaciones(),
                decision.conceptosAutorizados()
        );

        DTODecisionCliente dtoGuardado =
                DecisionClienteAdapter.toDTO(decisionConId);

        almacen.registrarDecisionCliente(dtoGuardado);
        return dtoGuardado;
    }

    @Override
    public List<DTODecisionCliente> consultarDecisiones() {
        List<DTODecisionCliente> resultado = new ArrayList<>();

        for (DTODecisionCliente dto : almacen.getDecisionesCliente()) {
            DecisionCliente decision =
                    DecisionClienteAdapter.toDomain(dto);
            resultado.add(DecisionClienteAdapter.toDTO(decision));
        }

        return resultado;
    }
}