/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioOrden.gestor;

import com.mycompany.persistencia.AlmacenDatos;
import dto.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import negocioOrden.BO.DecisionClienteBO;
import negocioOrden.BO.OrdenServicioBO;
import negocioOrden.interfaces.IOrdenServicioBO;
import negocioOrden.interfaces.IDecisionClienteBO;
import negocioCotizacion.interfaces.ISubsistemaCotizacion;

public class GestorOrden {
    private final IOrdenServicioBO ordenServicioBO;
    private final IDecisionClienteBO decisionClienteBO;
    private final ISubsistemaCotizacion subsistemaCotizacion;
    private int idEventoContexto;
    private int idCotizacionContexto;
    private int idVersionContexto;

    public GestorOrden(ISubsistemaCotizacion subsistemaCotizacion) {
        this.subsistemaCotizacion = java.util.Objects.requireNonNull(subsistemaCotizacion);
        ordenServicioBO = new OrdenServicioBO(AlmacenDatos.getInstance());
        decisionClienteBO = new DecisionClienteBO(AlmacenDatos.getInstance());
    }

    public void establecerContextoOrden(int idEvento, int idCotizacion, int idVersion) {
        idVersionContexto = idVersion;
        idEventoContexto = idEvento;
        idCotizacionContexto = idCotizacion;
    }

    private DTOVersionCotizacion consultarVersion(int idCotizacion) {
        DTOVersionCotizacion version = subsistemaCotizacion.consultarUltimaVersion(idCotizacion);
        if (version == null) {
            throw new IllegalStateException("La cotización no tiene una versión registrada.");
        }
        return version;
    }

    // La decisión debe corresponder a la versión que se mostró al asesor.
    private void validarContextoVersion(DTOVersionCotizacion version) {
        if (idVersionContexto <= 0 || version.getID() != idVersionContexto) {
            throw new IllegalStateException("La versión seleccionada ya no coincide con la cotización actual.");
        }
    }

    // Recupera el desglose completo de la versión mediante el subsistema de cotización.
    private List<DTOConceptoCotizacion> consultarConceptos(int idVersion) {
        List<DTOConceptoCotizacion> conceptos = new ArrayList<>();
        for (DTODetalleCotizacion detalle : subsistemaCotizacion.consultarDetallesVersion(idVersion)) {
            conceptos.addAll(detalle.getConceptos());
        }
        if (conceptos.isEmpty()) {
            throw new IllegalStateException("La versión no contiene desglose económico.");
        }
        return conceptos;
    }

    // Comprueba que los detalles de la versión pertenezcan al evento seleccionado.
    private void validarEvento(int idEvento, int idVersion) {
        List<DTODetalleCotizacion> detalles = subsistemaCotizacion.consultarDetallesVersion(idVersion);
        if (idEvento <= 0 || decisionClienteBO.consultarEvento(idEvento) == null || detalles.isEmpty()
                || detalles.stream().anyMatch(d -> d.getIdEvento() != idEvento)) {
            throw new IllegalStateException("El evento no corresponde a la versión de cotización.");
        }
    }

    // El número permite distinguir conceptos con el mismo nombre en la selección.
    private String etiqueta(DTOConceptoCotizacion concepto, int indice) {
        return (indice + 1) + ". " + concepto.getNombre() + " (" + concepto.getCantidad() + " "
                + concepto.getUnidadMedida() + ")";
    }

    public List<String> obtenerServiciosCotizados() {
        validarContextoVersion(consultarVersion(idCotizacionContexto));
        return obtenerRecursosCotizados(idCotizacionContexto);
    }

    public List<String> obtenerRecursosCotizados(int idCotizacion) {
        List<DTOConceptoCotizacion> conceptos = consultarConceptos(consultarVersion(idCotizacion).getID());
        List<String> etiquetas = new ArrayList<>();
        for (int i = 0; i < conceptos.size(); i++) {
            etiquetas.add(etiqueta(conceptos.get(i), i));
        }
        return etiquetas;
    }

    private List<DTOConceptoCotizacion> seleccionarConceptos(List<DTOConceptoCotizacion> conceptos, List<String> seleccion) {
        if (seleccion == null || seleccion.isEmpty()) {
            throw new IllegalArgumentException("Selecciona los conceptos autorizados.");
        }
        List<DTOConceptoCotizacion> aceptados = new ArrayList<>();
        for (int i = 0; i < conceptos.size(); i++) {
            if (seleccion.contains(etiqueta(conceptos.get(i), i))) {
                aceptados.add(conceptos.get(i));
            }
        }
        if (aceptados.size() != seleccion.size()) {
            throw new IllegalArgumentException("La selección contiene conceptos inválidos o repetidos.");
        }
        return aceptados;
    }

    private boolean esEquipoAudio(DTOConceptoCotizacion concepto) {
        String nombre = concepto.getNombre().toLowerCase(java.util.Locale.ROOT);
        return ("Equipo".equals(concepto.getTipo()) || "Recurso solicitado".equals(concepto.getTipo()))
                && (nombre.contains("bocina") || nombre.contains("micrófono")
                || nombre.contains("microfono") || nombre.contains("mezcladora") || nombre.contains("consola"));
    }

    // Comprueba las dependencias entre los equipos y el personal de audio.
    private void validarAceptacionParcial(List<DTOConceptoCotizacion> todos, List<DTOConceptoCotizacion> aceptados) {
        boolean audio = aceptados.stream().anyMatch(this::esEquipoAudio);
        boolean tecnico = aceptados.stream().anyMatch(c -> "Personal".equals(c.getTipo())
                && c.getNombre().toLowerCase(java.util.Locale.ROOT).contains("audio"));
        if (audio && !tecnico) {
            throw new IllegalArgumentException("Los equipos de audio requieren personal técnico de audio.");
        }
        boolean paqueteAudio = aceptados.stream().anyMatch(c -> "Audio".equalsIgnoreCase(c.getNombre()) && c.getImporte() == 0);
        if (paqueteAudio && todos.stream().filter(this::esEquipoAudio).anyMatch(c -> !aceptados.contains(c))) {
            throw new IllegalArgumentException("El servicio Audio requiere sus equipos cotizados.");
        }
        if (paqueteAudio && !tecnico) {
            throw new IllegalArgumentException("El servicio Audio requiere personal técnico.");
        }
    }

    public boolean registrarDecisionCotizacion(String decision, List<String> serviciosSeleccionados) {
        DTOCotizacion cotizacion = decisionClienteBO.consultarCotizacion(idCotizacionContexto);
        DTOVersionCotizacion version = consultarVersion(idCotizacionContexto);
        validarContextoVersion(version);
        validarEvento(idEventoContexto, version.getID());
        if (cotizacion == null || !"Pendiente".equalsIgnoreCase(cotizacion.getEstadoGeneral())
                || !"Pendiente".equalsIgnoreCase(version.getEstado())
                || decisionClienteBO.consultarDecisionVersion(version.getID()) != null) {
            throw new IllegalStateException("La versión no está pendiente de decisión.");
        }
        List<DTOConceptoCotizacion> conceptos = consultarConceptos(version.getID());
        List<DTOConceptoCotizacion> aceptados = List.of();
        String estado;
        switch (decision == null ? "" : decision) {
            case "Aceptación total" -> { estado = "Aceptada"; aceptados = conceptos; }
            case "Aceptación parcial" -> {
                estado = "Aceptada parcialmente";
                aceptados = seleccionarConceptos(conceptos, serviciosSeleccionados);
                validarAceptacionParcial(conceptos, aceptados);
            }
            case "Solicitud de modificación", "Solicitud de modificacion" -> estado = "Solicitud de modificación";
            case "Negación total" -> estado = "Rechazada";
            default -> throw new IllegalArgumentException("Decisión inválida.");
        }
        // Guarda los conceptos autorizados antes de actualizar el estado de la cotización.
        DTODecisionCliente registro = new DTODecisionCliente(0, idCotizacionContexto, LocalDate.now(), decision, "");
        registro.setIdVersion(version.getID());
        registro.setConceptosAutorizados(aceptados);
        decisionClienteBO.guardar(registro);
        cotizacion.setEstadoGeneral(estado);
        version.setEstado(estado);
        if ("Rechazada".equals(estado)) {
            decisionClienteBO.consultarEvento(idEventoContexto).setEstadoAtencion("Cancelado");
        }
        return true;
    }

    public DTOOrdenServicio generarOrdenServicio(int idEvento, int idCotizacion, List<String> serviciosAceptados) {
        DTOVersionCotizacion version = consultarVersion(idCotizacion);
        validarContextoVersion(version);
        validarEvento(idEvento, version.getID());
        DTODecisionCliente decision = decisionClienteBO.consultarDecisionVersion(version.getID());
        if (decision == null || decision.getIdCotizacion() != idCotizacion
                || !("Aceptación total".equals(decision.getTipoDecision()) || "Aceptación parcial".equals(decision.getTipoDecision()))
                || decision.getConceptosAutorizados().isEmpty()
                || !("Aceptada".equals(version.getEstado()) || "Aceptada parcialmente".equals(version.getEstado()))) {
            throw new IllegalStateException("No existe una autorización válida para la versión.");
        }
        // La orden se genera con los conceptos de la decisión registrada, no con una nueva selección.
        List<DTOConceptoCotizacion> conceptos = decision.getConceptosAutorizados();
        List<DTOServicio> servicios = new ArrayList<>();
        for (DTOConceptoCotizacion concepto : conceptos) {
            servicios.add(new DTOServicio(0, concepto.getNombre(), concepto.getCantidad() + " " + concepto.getUnidadMedida(), true, ""));
        }
        DTOOrdenServicio orden = new DTOOrdenServicio(0, idEvento, idCotizacion, LocalDate.now(), servicios);
        orden.setIdVersion(version.getID());
        orden.setConceptosAutorizados(conceptos);
        if ("Aceptación total".equals(decision.getTipoDecision())) {
            orden.setImportes(version.getSubtotal(), version.getDescuento(), version.getImporteDescuento(),
                    version.getImporteIVA(), version.getTotal());
        } else {
            // En una aceptación parcial se aplica el descuento sobre los conceptos autorizados.
            double subtotal = conceptos.stream().mapToDouble(DTOConceptoCotizacion::getImporte).sum();
            double descuento = subtotal * version.getDescuento() / 100;
            double iva = (subtotal - descuento) * 0.16;
            orden.setImportes((float) subtotal, version.getDescuento(), (float) descuento, (float) iva,
                    (float) (subtotal - descuento + iva));
        }
        DTODetalleCotizacion detalle = subsistemaCotizacion.consultarDetallesVersion(version.getID()).get(0);
        orden.setCondiciones(detalle);
        return ordenServicioBO.guardar(orden);
    }

    public DTOOrdenServicio consultarOrdenPorId(int idOrden) {
        return ordenServicioBO.consultarOrdenPorId(idOrden);
    }

    public List<DTOOrdenServicio> consultarTodasOrdenes() {
        return ordenServicioBO.consultarTodasOrdenes();
    }
}
