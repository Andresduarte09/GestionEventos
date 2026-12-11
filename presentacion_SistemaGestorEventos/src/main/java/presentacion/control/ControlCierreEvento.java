package presentacion.control;

import dto.DTOEjecucionEvento;
import dto.DTOEvento;
import dto.DTOOrdenServicio;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import negocioCotizacion.fachada.FachadaCotizacion;
import negocioCotizacion.interfaces.ISubsistemaCotizacion;
import negocioEvento.fachada.FachadaEvento;
import negocioEvento.interfaces.ISubsistemaEvento;
import negocioOrden.fachada.FachadaOrden;
import negocioOrden.interfaces.ISubsistemaOrden;
import negocioPropuesta.fachada.FachadaPropuesta;
import presentacion.vistas.JFrameBienvenida;
import presentacion.vistas.JFrameRegistrarCierre;
import presentacion.vistas.JFrameSeleccionCierre;

/**
 * Coordina el flujo de selección, registro de ejecución y cierre de evento.
 *
 * @author lui
 */
public class ControlCierreEvento {

    private final JFrameBienvenida bienvenida;
    private final ISubsistemaEvento subsistemaEvento;
    private final ISubsistemaOrden subsistemaOrden;

    /**
     * Construye el controlador del flujo CU-06 y sus fachadas de negocio.
     *
     * @param bienvenida ventana inicial a la que se regresa al cancelar o cerrar.
     */
    public ControlCierreEvento(JFrameBienvenida bienvenida) {
        this.bienvenida = bienvenida;
        this.subsistemaEvento = new FachadaEvento();
        ISubsistemaCotizacion subsistemaCotizacion =
                new FachadaCotizacion(new FachadaPropuesta());
        this.subsistemaOrden = new FachadaOrden(subsistemaCotizacion);
    }

    /**
     * Abre la ventana de selección y oculta temporalmente la pantalla inicial.
     */
    public void abrirSeleccion() {
        JFrameSeleccionCierre ventana = new JFrameSeleccionCierre(this);
        bienvenida.setVisible(false);
        ventana.setLocationRelativeTo(bienvenida);
        ventana.setVisible(true);
        cargarTabla(ventana, "");
    }

    /**
     * Obtiene eventos que cuentan con una orden y todavía no están cerrados.
     *
     * @param criterio texto o identificador usado para filtrar la búsqueda.
     * @return eventos disponibles para registrar su ejecución.
     */
    public List<DTOEvento> consultarEventosDisponibles(String criterio) {
        List<DTOEvento> resultado = new ArrayList<>();
        List<DTOOrdenServicio> ordenes = subsistemaOrden.consultarTodasOrdenes();
        String filtro = criterio == null ? "" : criterio.trim().toLowerCase(Locale.ROOT);

        for (DTOEvento evento : subsistemaEvento.consultarTodosLosEventos()) {
            boolean tieneOrden = ordenes.stream()
                    .anyMatch(orden -> orden.getIdEvento() == evento.getIdEvento());
            boolean noCerrado = !"Cerrado".equalsIgnoreCase(evento.getEstadoAtencion());
            String textoEvento = (evento.getTipoEvento() + " "
                    + evento.getUbicacion() + " "
                    + evento.getIdEvento()).toLowerCase(Locale.ROOT);

            if (tieneOrden && noCerrado
                    && (filtro.isEmpty() || textoEvento.contains(filtro))) {
                resultado.add(evento);
            }
        }
        return resultado;
    }

    /**
     * Actualiza la tabla de selección con los eventos que cumplen los criterios.
     *
     * @param ventana ventana de selección que presenta los resultados.
     * @param criterio texto de búsqueda capturado por el usuario.
     */
    public void cargarTabla(JFrameSeleccionCierre ventana, String criterio) {
        try {
            ventana.mostrarEventos(consultarEventosDisponibles(criterio));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(ventana,
                    "No se pudieron consultar los eventos: " + ex.getMessage(),
                    "Error de consulta", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Abre el formulario de ejecución para el evento seleccionado.
     *
     * @param ventanaSeleccion ventana desde la que se eligió el evento.
     * @param idEvento identificador del evento seleccionado.
     */
    public void abrirFormulario(JFrameSeleccionCierre ventanaSeleccion, int idEvento) {
        DTOEvento evento = subsistemaEvento.consultarInformacionEvento(idEvento);
        DTOOrdenServicio orden = subsistemaOrden.consultarTodasOrdenes().stream()
                .filter(o -> o.getIdEvento() == idEvento)
                .findFirst()
                .orElse(null);

        if (evento == null || orden == null) {
            JOptionPane.showMessageDialog(ventanaSeleccion,
                    "No se encontró el evento o su orden de servicio.",
                    "Selección inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFrameRegistrarCierre formulario =
                new JFrameRegistrarCierre(this, evento, orden);
        formulario.setLocationRelativeTo(ventanaSeleccion);
        formulario.setVisible(true);
        ventanaSeleccion.dispose();
    }

    /**
     * Valida y envía los datos reales al subsistema de eventos para registrar el cierre.
     *
     * @param evento evento que se está cerrando.
     * @param orden orden relacionada con el evento.
     * @param fecha fecha real del evento en formato dd/MM/yyyy.
     * @param horaInicio hora real de inicio en formato HH:mm.
     * @param horaTermino hora real de término en formato HH:mm.
     * @param actividades actividades realizadas.
     * @param incidencias incidencias ocurridas.
     * @param serviciosFaltantes servicios no proporcionados.
     * @param observaciones observaciones generales.
     * @return {@code true} cuando el registro y el cierre concluyen correctamente.
     */
    public boolean registrarCierre(DTOEvento evento, DTOOrdenServicio orden,
            String fecha, String horaInicio, String horaTermino,
            String actividades, String incidencias, String serviciosFaltantes,
            String observaciones) {

        try {
            if (evento == null || orden == null) {
                throw new IllegalArgumentException("No se encontró el evento o su orden.");
            }

            DTOEjecucionEvento ejecucion = new DTOEjecucionEvento();
            ejecucion.setIdEvento(evento.getIdEvento());
            ejecucion.setIdOrden(orden.getIdOrden());
            ejecucion.setFechaReal(LocalDate.parse(fecha.trim(),
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")));
            ejecucion.setHoraInicioReal(LocalTime.parse(horaInicio.trim()));
            ejecucion.setHoraTerminoReal(LocalTime.parse(horaTermino.trim()));
            ejecucion.setActividadesRealizadas(texto(actividades));
            ejecucion.setIncidencias(texto(incidencias));
            ejecucion.setServiciosFaltantes(texto(serviciosFaltantes));
            ejecucion.setObservacionesGenerales(texto(observaciones));

            subsistemaEvento.registrarEjecucionCierre(ejecucion);
            return true;

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(null,
                    "Revisa la fecha (dd/MM/aaaa) y las horas (HH:mm).",
                    "Formato incorrecto", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(null,
                    ex.getMessage(), "No se pudo cerrar el evento",
                    JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    /**
     * Normaliza los campos de texto para evitar almacenar valores nulos.
     *
     * @param valor contenido capturado en el formulario.
     * @return texto sin espacios externos o cadena vacía.
     */
    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /**
     * Cierra la ventana actual del flujo y vuelve a mostrar la pantalla inicial.
     *
     * @param ventanaActual ventana que se debe cerrar.
     */
    public void volverABienvenida(java.awt.Window ventanaActual) {
        ventanaActual.dispose();
        bienvenida.setVisible(true);
    }

    /**
     * Muestra la confirmación final y regresa a la pantalla inicial.
     *
     * @param ventanaActual formulario que terminó el registro.
     */
    public void finalizarCierre(java.awt.Window ventanaActual) {
        JOptionPane.showMessageDialog(ventanaActual,
                "La ejecución se registró correctamente y el evento quedó Cerrado.",
                "Cierre registrado", JOptionPane.INFORMATION_MESSAGE);
        volverABienvenida(ventanaActual);
    }
}
