package presentacion.control;

import control.controlPresentacion;
import presentacion.vistasModificar.JFrameModificarEvento;
import presentacion.vistasModificar.JFrameEventosConfirmados;
import presentacion.vistas.*;
import dto.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import presentacion.validaciones.Validaciones;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Locale;
import javax.swing.JFrame;
import negocioEvento.fachada.FachadaEvento;
import negocioEvento.interfaces.ISubsistemaEvento;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;
import negocioCotizacion.fachada.FachadaCotizacion;
import negocioCotizacion.interfaces.ISubsistemaCotizacion;
import negocioModificacion.interfaces.ISubsistemaModificacion;
import negocioOrden.fachada.FachadaOrden;
import negocioOrden.interfaces.ISubsistemaOrden;
import negocioPropuesta.fachada.FachadaPropuesta;
import subsistemaInfraestructura.fachada.FachadaInfraestructura;
import negocioModificacion.fachada.FachadaModificacion;
import subsistemaInfraestructura.interfaces.ISubsistemaInfraestructura;
import subsistemaInfraestructura.dto.DTORespuestaCliente;
import vistas.JFrameAsignarPersonal;

/**
 * Control de navegación y comunicación entre las pantallas y los subsistemas.
 *
 * @author todoElTeam
 */
public class ControlPresentacion {

    private ISubsistemaEvento subsistemaEvento;
    private ISubsistemaPropuesta subsistemaPropuesta;
    private ISubsistemaCotizacion subsistemaCotizacion;
    private ISubsistemaOrden subsistemaOrden;

    //cu modificar eventos
    private ISubsistemaModificacion subsistemaModificacion;

    private JFrameRecursosEvento recursosFrmEvento;
    private JFrameConfigurarPropuesta configurarPropuesta;
    private JFrameResumenCotizacion resumenCotizacion;

    private DTOCotizacion cotizacion;
    private DTOPropuesta propuestaActual;
    private DTOVersionCotizacion versionCotizacion;
    private List<DTOServicio> serviciosAceptados = new ArrayList<>();
    private LocalTime horarioMontajePropuesta;
    private LocalTime horarioDesmontajePropuesta;
    private String comentariosPropuesta = "";
    private JFrameRegistrarDatosEvento registrarEvento;
    private JFrameAnalisisEvaluacion analisisEvaluacion;
    private DTOCliente cliente;
    private DTOEvento evento;
    private JFrameBienvenida bienvenidaCierre;

    public ControlPresentacion() {
        this.subsistemaEvento = new FachadaEvento();
        this.subsistemaPropuesta = new FachadaPropuesta();
        this.subsistemaCotizacion = new FachadaCotizacion(this.subsistemaPropuesta);
        this.subsistemaOrden = new FachadaOrden(this.subsistemaCotizacion);

        //subsistema para modificar
        this.subsistemaModificacion = new FachadaModificacion(this.subsistemaEvento, this.subsistemaPropuesta);
    }

    public DTOCliente getCliente() {
        return cliente;
    }

    public DTOEvento getEvento() {
        return evento;
    }

    //---------------- INICIO DE SESION Y REGISTRO DE CLIENTE - F1 ----------------
    public void iniciarSesion() {
        reiniciarContextoFlujo();
        JFrameInicioSesion inicioSesion = new JFrameInicioSesion(this);
        inicioSesion.setVisible(true);
    }

    /**
     * Limpia los datos del flujo anterior (cliente, evento, cotización y
     * propuesta).
     */
    private void reiniciarContextoFlujo() {
        cliente = null;
        evento = null;
        cotizacion = null;
        versionCotizacion = null;
        propuestaActual = null;
        serviciosAceptados.clear();
        horarioMontajePropuesta = null;
        horarioDesmontajePropuesta = null;
        comentariosPropuesta = "";
    }

    /**
     * Cierra las ventanas que pudieron quedar abiertas del flujo de registro y
     * libera las referencias para que el siguiente flujo empiece desde cero.
     */
    private void cerrarVentanasDelFlujo() {
        javax.swing.JFrame[] ventanas = {
            recursosFrmEvento, analisisEvaluacion, configurarPropuesta,
            resumenCotizacion, registrarEvento
        };
        for (javax.swing.JFrame ventana : ventanas) {
            if (ventana != null) {
                ventana.dispose();
            }
        }
        recursosFrmEvento = null;
        analisisEvaluacion = null;
        configurarPropuesta = null;
        resumenCotizacion = null;
        registrarEvento = null;
    }

    public boolean procesarTelefonoIngresado(String telefono) {
        if (!Validaciones.telefonoValido(telefono)) {
            JOptionPane.showMessageDialog(null, "Ingresa un teléfono válido de 10 dígitos numéricos.", "Teléfono inválido", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        DTOCliente existente = subsistemaEvento.ingresarTelefono(telefono);
        if (existente != null) {
            iniciarRegistrarEvento(existente);
        } else {
            DTOCliente nuevo = new DTOCliente();
            nuevo.setTelefono(telefono);
            mostrarFormularioCliente(nuevo);
        }
        return true;
    }

    private void mostrarFormularioCliente(DTOCliente cliente) {
        this.cliente = cliente;
        JFrameFormularioRegistro formulario = new JFrameFormularioRegistro(this);
        formulario.setVisible(true);
    }

    public boolean procesarRegistroCliente(String nombre, String correo, String telefono, String telefonoAlt) {
        StringBuilder errores = new StringBuilder();
        if (!Validaciones.textoValido(nombre)) {
            errores.append("El nombre no puede estar vacío.\n");
        }
        if (!Validaciones.telefonoValido(telefono)) {
            errores.append("El teléfono debe tener 10 dígitos numéricos.\n");
        }
        if (!Validaciones.correoValido(correo)) {
            errores.append("El correo electrónico no tiene un formato válido.\n");
        }
        if (telefonoAlt != null && !telefonoAlt.trim().isEmpty()) {
            if (!Validaciones.telefonoValido(telefonoAlt)) {
                errores.append("El teléfono alterno debe tener 10 dígitos numéricos.\n");
            }
        }
        if (errores.length() > 0) {
            JOptionPane.showMessageDialog(null, errores.toString(), "Datos invalidos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        this.cliente.setNombre(nombre);
        this.cliente.setCorreo(correo);
        this.cliente.setTelefono(telefono);
        this.cliente.setTelefonoAlt(telefonoAlt);
        this.cliente = subsistemaEvento.registrarCliente(this.cliente);
        iniciarRegistrarEvento(this.cliente);
        return true;
    }

    //---------------- REGISTRO DE EVENTOS ----------------
    public void iniciarRegistrarEvento(DTOCliente cliente) {
        this.cliente = cliente;
        if (registrarEvento == null || !registrarEvento.isDisplayable()) {
            registrarEvento = new JFrameRegistrarDatosEvento(this);
        }
        registrarEvento.cargarDatosEvento(this.evento);
        registrarEvento.setVisible(true);
    }

    private void registrarDatosEvento(DTOEvento evento) {
        this.evento = evento;
        iniciarRecursosEvento();
    }

    public boolean procesarDatosEvento(String tipoEvento, String ubicacion, LocalDate fecha, LocalTime hora, String asistentesTexto) {
        StringBuilder errores = new StringBuilder();
        String error = Validaciones.validarDatosEvento(tipoEvento, ubicacion, fecha, hora, asistentesTexto);
        if (error != null) {
            JOptionPane.showMessageDialog(null, error, "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (errores.length() > 0) {
            JOptionPane.showMessageDialog(null, errores.toString(), "Datos invalidos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int asistentes = Integer.parseInt(asistentesTexto.trim());
        DTOEvento registrado;
        if (this.evento != null && this.evento.getIdEvento() > 0) {
            this.evento.setTipoEvento(tipoEvento);
            this.evento.setUbicacion(ubicacion);
            this.evento.setFechaEvento(fecha);
            this.evento.setHoraInicio(hora);
            this.evento.setHoraFin(null);
            this.evento.setNumAsistentes(asistentes);
            registrado = subsistemaEvento.actualizarEvento(this.evento);
        } else {
            DTOEvento nuevo = new DTOEvento();
            nuevo.setIdCliente(cliente.getIdCliente());
            nuevo.setTipoEvento(tipoEvento);
            nuevo.setUbicacion(ubicacion);
            nuevo.setFechaEvento(fecha);
            nuevo.setHoraInicio(hora);
            nuevo.setNumAsistentes(asistentes);
            registrado = subsistemaEvento.registrarDatosEvento(nuevo);
        }
        registrarDatosEvento(registrado);
        return true;
    }

    public void cancelarRegistrarEvento() {
        mostrarBienvenida();
    }

    public List<DTOLocalEvento> consultarLocalesDisponibles() {
        if (evento == null) {
            return new ArrayList<>();
        }
        return subsistemaEvento.obtenerLocalesDisponibles(evento, evento.getUbicacion());
    }

    public boolean confirmarLocalSeleccionado(int idLocalEvento) {
        if (evento == null) {
            return false;
        }

        try {
            evento = subsistemaEvento.seleccionarLocal(
                    evento.getIdEvento(),
                    idLocalEvento);

            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());

            return false;
        }
    }

    //---------------- RECURSOS DEL EVENTO ----------------
    public void iniciarRecursosEvento() {
        if (recursosFrmEvento != null && recursosFrmEvento.isDisplayable()) {
            recursosFrmEvento.setVisible(true);
        } else {
            subsistemaEvento.limpiarRecursosSeleccionados();
            recursosFrmEvento = new JFrameRecursosEvento(this);
            recursosFrmEvento.setVisible(true);
        }
    }

    public List<DTORecurso> obtenerCatalogoRecursos() {
        return subsistemaEvento.obtenerCatalogoRecursos();
    }

    public void cancelarRecursosEvento() {
        iniciarRegistrarEvento(this.cliente);
    }

    public void actualizarRecurso(String categoria, Map<Integer, Integer> cantidades) {
        subsistemaEvento.actualizarRecursos(categoria, cantidades);
    }

    private void mostrarPanelRecursos(String panel) {
        if (recursosFrmEvento != null) {
            recursosFrmEvento.navegarA(panel);
        }
    }

    public void finalizarRegistroRecursos(String necesidadesExtra) {
        if (evento != null) {
            evento.setNecesidadesIniciales(necesidadesExtra);
            subsistemaEvento.guardarRecursos(evento.getIdEvento());
        }
        iniciarAnalisisEvaluacion();
    }

    public void mostrarMenuRecursos() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_MENU);
    }

    public void mostrarComida() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_COMIDA);
    }

    public void mostrarEntretenimiento() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_ENTRETENIMIENTO);
    }

    public void mostrarIluminacion() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_ILUMINACION);
    }

    public void mostrarDecoracion() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_DECORACION);
    }

    public void mostrarPantallas() {
        mostrarPanelRecursos(JFrameRecursosEvento.PANEL_PANTALLAS);
    }

    //---------------- ANALISIS Y EVALUACION - F2 ----------------
    public void iniciarAnalisisEvaluacion() {
        if (analisisEvaluacion != null && analisisEvaluacion.isDisplayable()) {
            analisisEvaluacion.setVisible(true);
        } else {
            analisisEvaluacion = new JFrameAnalisisEvaluacion(this);
            analisisEvaluacion.setVisible(true);
        }
    }

    public void cancelarAnalisisEvaluacion() {
        iniciarRecursosEvento();
    }

    public void iniciarRevisarAnalisisEvaluacion() {
        JFrameRevisarAnalisisEvaluacion revisar = new JFrameRevisarAnalisisEvaluacion(this);
        revisar.setVisible(true);
    }

    public void cancelarRevisarAnalisisEvaluacion() {
        iniciarAnalisisEvaluacion();
    }

    public List<DTOLocalEvento> consultarLocalesDisponibles(DTOEvento evento, String tipoLocal) {

        if (evento == null || tipoLocal == null || tipoLocal.isBlank()) {
            return new ArrayList<>();
        }

        return subsistemaEvento.obtenerLocalesDisponibles(evento, tipoLocal);
    }

    public DTOLocalEvento consultarLocalEvento(int idLocalEvento) {
        return subsistemaEvento.consultarLocal(idLocalEvento);
    }

    //---------------- CONFIGURACION DE PROPUESTAS - F3 ----------------
    public List<DTOServicio> consultarServiciosDisponibles() {
        return subsistemaPropuesta.solicitarServicios();
    }

    public List<DTOEquipo> obtenerEquiposDisponibles() {
        return subsistemaPropuesta.solicitarEquipos();
    }

    public List<DTOInventario> obtenerInventarioDisponible() {
        return subsistemaPropuesta.consultarInventariosDisponibles();
    }

    public List<DTOPersonal> obtenerPersonalDisponible() {
        return subsistemaPropuesta.solicitarPersonal();
    }

    public List<DTOEquipo> consultarEquiposExternos() {
        return subsistemaPropuesta.consultarEquiposExternos();
    }

    public void iniciarConfigurarPropuesta() {
        if (evento == null || evento.getIdEvento() <= 0) {
            JOptionPane.showMessageDialog(null, "Debes registrar un evento antes de configurar la propuesta.");
            return;
        }
        try {
            subsistemaPropuesta.obtenerResumen(evento.getIdEvento());
            if (configurarPropuesta == null || !configurarPropuesta.isDisplayable()) {
                configurarPropuesta = new JFrameConfigurarPropuesta(this);
            }
            solicitarFolio();
            configurarPropuesta.setVisible(true);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    private void mostrarPanel(String panel) {
        if (configurarPropuesta != null) {
            configurarPropuesta.navegarA(panel);
        }
    }

    public void solicitarFolio() {
        if (configurarPropuesta != null) {
            configurarPropuesta.solicitarFolio(cliente, evento);
        }
        mostrarPanel(JFrameConfigurarPropuesta.PANEL_FOLIO);
    }

    public void solicitarServicios() {
        if (configurarPropuesta != null) {
            configurarPropuesta.solicitarServicios(consultarServiciosDisponibles());
        }
        mostrarPanel(JFrameConfigurarPropuesta.PANEL_SERVICIOS);
    }

    public void solicitarEquipos() {
        try {
            if (configurarPropuesta != null) {
                configurarPropuesta.solicitarEquipos(obtenerEquiposDisponibles());
            }
            mostrarPanel(JFrameConfigurarPropuesta.PANEL_EQUIPO);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(configurarPropuesta, ex.getMessage(), "Consulta de equipo", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void solicitarInventario() {
        if (configurarPropuesta != null) {
            configurarPropuesta.solicitarInventario(obtenerInventarioDisponible());
        }
        mostrarPanel(JFrameConfigurarPropuesta.PANEL_INVENTARIO);
    }

    public void solicitarEquiposExternos() {
        try {
            if (configurarPropuesta != null) {
                configurarPropuesta.solicitarEquiposExternos(consultarEquiposExternos());
            }
            mostrarPanel(JFrameConfigurarPropuesta.PANEL_PROVEEDOR);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(configurarPropuesta, ex.getMessage(), "Consulta de equipo", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void solicitarPersonal() {
        if (configurarPropuesta != null) {
            configurarPropuesta.solicitarPersonal(obtenerPersonalDisponible());
        }
        mostrarPanel(JFrameConfigurarPropuesta.PANEL_PERSONAL);
    }

    public void obtenerResumen() {
        if (configurarPropuesta == null || evento == null) {
            return;
        }
        try {
            DTOInventario resumen = subsistemaPropuesta.obtenerResumen(evento.getIdEvento());
            configurarPropuesta.solicitarResumen(cliente, evento, resumen.getServicios(), resumen.getEquipos(), resumen.getPersonal());
            mostrarPanel(JFrameConfigurarPropuesta.PANEL_RESUMEN);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    //---------------- SELECCION DE SERVICIOS - F3 ----------------
    public void seleccionarServicios(int idServicio, boolean seleccionado) {
        subsistemaPropuesta.seleccionarServicios(idServicio, seleccionado);
    }

    public boolean verificarSeleccionServicios() {
        return subsistemaPropuesta.verificarSeleccionServicios();
    }

    //---------------- SELECCION DE EQUIPOS - F3 ----------------
    public void seleccionarEquipos(int idEquipo, int cantidad) {
        subsistemaPropuesta.seleccionarEquipos(idEquipo, cantidad);
    }

    public boolean verificarSeleccionEquipos() {
        return subsistemaPropuesta.verificarSeleccionEquipo();
    }

    public void eliminarEquipoSeleccionado(int idEquipo) {
        seleccionarEquipos(idEquipo, 0);
    }

    public boolean procesarSeleccionCantidadEquipo(int idEquipo, String texto) {
        if (!Validaciones.esEnteroPositivo(texto)) {
            return false;
        }
        try {
            int cantidad = Integer.parseInt(texto.trim());
            return subsistemaPropuesta.seleccionarEquipos(idEquipo, cantidad);
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public boolean esCantidadEquipoValida(int idEquipo, String texto) {
        if (!Validaciones.esEnteroPositivo(texto)) {
            return false;
        }
        try {
            return subsistemaPropuesta.validarCantidadEquipo(idEquipo, Integer.parseInt(texto.trim()));
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    //---------------- EQUIPOS EXTERNOS - F3 ----------------
    public List<DTOEquipo> buscarEquiposExternos(String texto) {
        return subsistemaPropuesta.buscarEquiposExternos(texto);
    }

    public boolean busquedaValida(javax.swing.JTextField txt) {
        return Validaciones.soloLetras(txt);
    }

    //---------------- SELECCION DE PERSONAL - F3 ----------------
    public void seleccionarPersonal(int idPersonal, int cantidad) {
        subsistemaPropuesta.seleccionarPersonal(idPersonal, cantidad);
    }

    public boolean verificarSeleccionPersonal() {
        return subsistemaPropuesta.verificarSeleccionPersonal();
    }

    public boolean esCantidadPersonalValida(String texto) {
        return Validaciones.noEsNegativo(texto);
    }

    public boolean actualizarCantidadPersonal(int idEspecialidad, String texto) {
        if (!Validaciones.noEsNegativo(texto)) {
            return false;
        }
        try {
            int cantidad = Integer.parseInt(texto.trim());
            return subsistemaPropuesta.seleccionarPersonal(idEspecialidad, cantidad);
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    //---------------- ENVIO HACIA COTIZACION - F3 ----------------
    /**
     * Envía la propuesta y continúa hacia el flujo de cotización.
     *
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param comentarios Comentarios adicionales de la propuesta.
     * @return true si se generó la cotización correctamente.
     */
    public boolean enviarPropuestaHaciaCotizacion(String horarioMontaje, String horarioDesmontaje, String comentarios) {
        try {
            DTOCotizacion pendiente = subsistemaPropuesta.enviarPropuestaHaciaCotizacion(horarioMontaje, horarioDesmontaje, comentarios);

            if (pendiente == null || pendiente.getIdPropuesta() <= 0) {
                throw new IllegalStateException("No se pudo guardar la propuesta.");
            }

            DTOPropuesta guardada = subsistemaPropuesta.consultarPropuesta(pendiente.getIdPropuesta());

            if (guardada == null) {
                throw new IllegalStateException("No se encontró la propuesta.");
            }

            propuestaActual = guardada;
            cotizacion = null;
            versionCotizacion = null;
            horarioMontajePropuesta = convertirHorario(guardada.getHorarioMontaje());
            horarioDesmontajePropuesta = convertirHorario(guardada.getHorarioDesmontaje());
            comentariosPropuesta = guardada.getComentarios();

            iniciarResumenCotizacion();

            return cotizacion != null && versionCotizacion != null;

        } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
            return false;
        }
    }

    private LocalTime convertirHorario(String horario) {
        if (horario == null || horario.isBlank()) {
            return null;
        }
        return LocalTime.parse(horario.trim());
    }

    public LocalTime getHorarioMontajePropuesta() {
        return horarioMontajePropuesta;
    }

    public LocalTime getHorarioDesmontajePropuesta() {
        return horarioDesmontajePropuesta;
    }

    public String getComentariosPropuesta() {
        return comentariosPropuesta;
    }

    //Volver para atras en flujo 3 xd
    public void volverRevisarAnalisisEvaluacion() {
        if (configurarPropuesta != null) {
            configurarPropuesta.dispose();
        }

        iniciarRevisarAnalisisEvaluacion();
    }

    //---------------- COTIZACION - F4 ----------------
    public DTOCotizacion getCotizacion() {
        return cotizacion;
    }

    public DTOVersionCotizacion getVersionCotizacion() {
        return versionCotizacion;
    }

    public int getIdPropuestaActual() {
        return propuestaActual == null ? 0 : propuestaActual.getIdPropuesta();
    }

    public boolean iniciarRegistrarCotizacion() {
        if ((cotizacion == null || versionCotizacion == null) && !generarCotizacion()) {
            return false;
        }
        try {
            JFrameRegistrarCotizacion registrarCotizacion = new JFrameRegistrarCotizacion(this);
            registrarCotizacion.setVisible(true);
            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error al registrar cotización", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void iniciarResumenCotizacion() {
        if (!generarCotizacion()) {
            return;
        }
        if (resumenCotizacion != null && resumenCotizacion.isDisplayable()) {
            mostrarResumenCotizacion();
            resumenCotizacion.setVisible(true);
            resumenCotizacion.toFront();
            return;
        }
        resumenCotizacion = new JFrameResumenCotizacion(this);
        mostrarResumenCotizacion();
        if (configurarPropuesta != null) {
            configurarPropuesta.dispose();
        }
        resumenCotizacion.setVisible(true);
    }

    private Object[][] obtenerFilasConceptosCotizacion() {
        List<Object[]> filas = new ArrayList<>();
        if (versionCotizacion == null) {
            return new Object[0][4];
        }
        List<DTODetalleCotizacion> detalles = subsistemaCotizacion.consultarDetallesVersion(versionCotizacion.getID());
        if (detalles == null) {
            return new Object[0][4];
        }
        for (DTODetalleCotizacion detalle : detalles) {
            if (detalle != null && detalle.getConceptos() != null) {
                for (DTOConceptoCotizacion concepto : detalle.getConceptos()) {
                    filas.add(new Object[]{
                        concepto.getNombre(),
                        concepto.getCantidad() + " " + (concepto.getUnidadMedida() == null ? "" : concepto.getUnidadMedida()),
                        String.format(java.util.Locale.US, "$%,.2f", concepto.getPrecioUnitario()),
                        String.format(java.util.Locale.US, "$%,.2f", concepto.getImporte())
                    });
                }
            }
        }
        return filas.toArray(new Object[0][]);
    }

    public void mostrarResumenCotizacion() {
        if (resumenCotizacion == null || cotizacion == null || versionCotizacion == null) {
            return;
        }

        resumenCotizacion.setIDCotizacion(String.valueOf(cotizacion.getID()));
        resumenCotizacion.setVersion(String.valueOf(versionCotizacion.getNumero()));
        resumenCotizacion.setEstado(versionCotizacion.getEstado());

        DTOInventario inventario = null;
        List<DTODetalleCotizacion> detalles = subsistemaCotizacion.consultarDetallesVersion(versionCotizacion.getID());

        if (detalles != null && !detalles.isEmpty()) {
            DTODetalleCotizacion detalle = detalles.get(0);

            resumenCotizacion.setEvento(detalle.getTipoEvento());
            resumenCotizacion.setOperacion(formatearHorario(detalle.getHoraInicioEvento(), detalle.getHoraFinEvento()));

            String montaje = detalle.getHorarioFases() == null ? "Por definir" : detalle.getHorarioFases().toString();
            String desmontaje = detalle.getHorarioDesmontaje() == null ? "Por definir" : detalle.getHorarioDesmontaje();

            resumenCotizacion.setHorariosPropuesta(montaje, desmontaje);

            if (detalle.getInventario() != null && !detalle.getInventario().isEmpty()) {
                inventario = detalle.getInventario().get(0);
            }
        } else {
            resumenCotizacion.setEvento("Sin información");
            resumenCotizacion.setOperacion("Por definir");
            resumenCotizacion.setHorariosPropuesta("Por definir", "Por definir");
        }

        if (inventario != null) {
            resumenCotizacion.setServicios(serviciosDeInventario(inventario));
            resumenCotizacion.setEquipos(equiposDeInventario(inventario));
            resumenCotizacion.setPersonalOperativo(personalDeInventario(inventario));
        } else {
            resumenCotizacion.setServicios(new ArrayList<>());
            resumenCotizacion.setEquipos(new ArrayList<>());
            resumenCotizacion.setPersonalOperativo(new ArrayList<>());
        }

        resumenCotizacion.setImportes(versionCotizacion.getSubtotal(), versionCotizacion.getDescuento(),
                versionCotizacion.getImporteDescuento(), versionCotizacion.getImporteIVA(), versionCotizacion.getTotal());

        resumenCotizacion.setConceptosCotizacion(obtenerFilasConceptosCotizacion());
        resumenCotizacion.ajustarTamano();
    }

    public void actualizarDescuentoCotizacion(float porcentaje) {
        if (versionCotizacion == null) {
            JOptionPane.showMessageDialog(null, "No hay una versión de cotización disponible.");
            return;
        }
        try {
            versionCotizacion = subsistemaCotizacion.actualizarDescuentoVersion(versionCotizacion.getID(), porcentaje);
            mostrarResumenCotizacion();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error al actualizar descuento", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DTOInventario obtenerInventarioPropuestaActual() {
        if (propuestaActual == null || propuestaActual.getIdPropuesta() <= 0) {
            return null;
        }
        return subsistemaPropuesta.consultarRecursosPropuesta(propuestaActual.getIdPropuesta());
    }

    private List<String> serviciosDeInventario(DTOInventario inventario) {
        List<String> nombres = new ArrayList<>();
        if (inventario.getServicios() == null) {
            return nombres;
        }
        for (DTOServicio servicio : inventario.getServicios()) {
            if (servicio != null && servicio.isSeleccionado()) {
                nombres.add(servicio.getNombre());
            }
        }
        return nombres;
    }

    private List<String> equiposDeInventario(DTOInventario inventario) {
        List<String> nombres = new ArrayList<>();
        if (inventario.getEquipos() == null) {
            return nombres;
        }
        for (DTOEquipo equipo : inventario.getEquipos()) {
            if (equipo != null && equipo.getCantidadSeleccionada() > 0) {
                nombres.add(equipo.getNombre() + " (x" + equipo.getCantidadSeleccionada() + ")");
            }
        }
        return nombres;
    }

    private List<String> personalDeInventario(DTOInventario inventario) {
        List<String> nombres = new ArrayList<>();
        if (inventario.getPersonal() == null) {
            return nombres;
        }
        for (DTOPersonal personal : inventario.getPersonal()) {
            if (personal != null && personal.getCantidad() > 0) {
                nombres.add(personal.getEspecialidad() + " (x" + personal.getCantidad() + ")");
            }
        }
        return nombres;
    }

    private String formatearHorario(LocalTime inicio, LocalTime fin) {
        if (inicio == null) {
            return "";
        }
        if (fin == null) {
            return inicio.toString();
        }
        return inicio + " - " + fin;
    }

    private boolean generarCotizacion() {
        try {
            if (propuestaActual == null || propuestaActual.getIdPropuesta() <= 0) {
                throw new IllegalStateException("Primero debes guardar una propuesta válida.");
            }
            cotizacion = subsistemaCotizacion.calcularCotizacion(propuestaActual.getIdPropuesta());
            if (cotizacion == null) {
                throw new IllegalStateException("No se pudo generar la cotización.");
            }
            versionCotizacion = subsistemaCotizacion.consultarUltimaVersion(cotizacion.getID());
            if (versionCotizacion == null) {
                throw new IllegalStateException("La cotización no tiene una versión registrada.");
            }
            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error al generar cotización", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private List<String> serviciosSeleccionados() {
        DTOInventario inventario = obtenerInventarioPropuestaActual();
        return inventario == null ? new ArrayList<>() : serviciosDeInventario(inventario);
    }

    public void iniciarGenerarOrden() {
        JFrameGenerarOrden generarOrden = new JFrameGenerarOrden(this);
        generarOrden.setVisible(true);
    }

    public List<String> obtenerServiciosCotizadosConPrecio() {
        return serviciosSeleccionados();
    }

    //---------------- SUBSISTEMA ORDEN - F5 ----------------
    public void establecerContextoOrdenActual() {
        int idEvento = evento != null ? evento.getIdEvento() : -1;
        int idCotizacion = cotizacion != null ? cotizacion.getID() : -1;
        int idVersion = versionCotizacion != null ? versionCotizacion.getID() : -1;
        subsistemaOrden.establecerContextoOrden(idEvento, idCotizacion, idVersion);
    }

    public List<String> obtenerServiciosCotizados() {
        establecerContextoOrdenActual();
        return subsistemaOrden.obtenerServiciosCotizados();
    }

    //arreglar
    public DTORespuestaCliente generarRespuestaClienteAleatoria() {
        establecerContextoOrdenActual();
        List<String> conceptos = subsistemaOrden.obtenerServiciosCotizados();
        return FachadaInfraestructura.getInstance().generarRespuestaCliente(conceptos);
    }

    public boolean registrarDecisionCotizacion(String decision, List<String> serviciosSeleccionados) {
        if (decision == null || decision.isBlank() || "Selecciona una decisión".equals(decision)) {
            JOptionPane.showMessageDialog(null, "Selecciona el tipo de decisión del cliente.");
            return false;
        }
        establecerContextoOrdenActual();

        List<String> todosLosConceptos = subsistemaOrden.obtenerServiciosCotizados();
        List<String> conceptosSeleccionados = serviciosSeleccionados == null
                ? new ArrayList<>() : new ArrayList<>(serviciosSeleccionados);
        List<String> conceptosAutorizados = new ArrayList<>();

        if ("Aceptación total".equals(decision)) {
            if (conceptosSeleccionados.size() != todosLosConceptos.size()
                    || !conceptosSeleccionados.containsAll(todosLosConceptos)) {
                JOptionPane.showMessageDialog(null,
                        "Para registrar una aceptación total debes seleccionar todos los conceptos.",
                        "Selección incompleta", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            conceptosAutorizados.addAll(todosLosConceptos);
        } else if ("Aceptación parcial".equals(decision)) {
            if (conceptosSeleccionados.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Selecciona los conceptos que el cliente acepta.");
                return false;
            }
            conceptosAutorizados.addAll(conceptosSeleccionados);
        }

        try {
            boolean procesada = subsistemaOrden.registrarDecisionCotizacion(
                    decision,
                    conceptosAutorizados
            );

            if (!procesada) {
                JOptionPane.showMessageDialog(null, "No se pudo registrar la decisión de la cotización.");
                return false;
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al registrar la decisión: " + ex.getMessage());
            return false;
        }

        serviciosAceptados.clear();

        for (int i = 0; i < conceptosAutorizados.size(); i++) {
            String nombre = conceptosAutorizados.get(i);

            if (nombre != null && !nombre.trim().isEmpty()) {
                serviciosAceptados.add(new DTOServicio(
                        0,
                        nombre.trim(),
                        "Concepto autorizado por el cliente",
                        true,
                        ""
                ));
            }
        }

        if ("Solicitud de modificación".equals(decision)
                || "Solicitud de modificacion".equals(decision)) {

            JOptionPane.showMessageDialog(null,
                    "El cliente solicita modificaciones. Regresando a la configuración de la propuesta.");

            iniciarConfigurarPropuesta();
            return true;
        }

        if ("Negación total".equals(decision)) {

            JOptionPane.showMessageDialog(null,
                    "La cotización fue rechazada. El evento ha sido cancelado.");

            cliente = null;
            evento = null;
            cotizacion = null;
            versionCotizacion = null;

            iniciarSesion();
            return true;
        }

        iniciarGenerarOrden();
        return true;
    }

    public List<DTOServicio> getServiciosAceptados() {
        return new ArrayList<>(serviciosAceptados);
    }

    //---------------- CANCELACION DEL EVENTO ----------------
    public void cancelarEventoGuardandoRegistro() {
        if (evento != null) {
            evento.setEstadoAtencion("Cancelado");
            subsistemaEvento.actualizarEvento(evento);
        }
        if (cliente != null && subsistemaEvento.ingresarTelefono(cliente.getTelefono()) == null) {
            subsistemaEvento.registrarCliente(cliente);
        }
        mostrarBienvenida();
    }

    //---------------- GENERACION DE ORDEN - F5 ----------------    
    public boolean generarOrdenServicio() {

        if (evento == null || cotizacion == null) {
            JOptionPane.showMessageDialog(null,
                    "No hay un evento o cotización seleccionados.");
            return false;
        }

        List<String> nombresServicios = new ArrayList<>();

        for (int i = 0; i < serviciosAceptados.size(); i++) {
            nombresServicios.add(serviciosAceptados.get(i).getNombre());
        }

        try {
            establecerContextoOrdenActual();

            DTOOrdenServicio orden = subsistemaOrden.generarOrdenServicio(
                    evento.getIdEvento(),
                    cotizacion.getID(),
                    nombresServicios
            );

            return orden != null;

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo generar la orden: " + ex.getMessage());
            return false;
        }
    }

    //METODOS DEL CU MODIFICAR EVENTO
    /**
     * Regresa a la pantalla de bienvenida: cierra lo que haya quedado abierto,
     * limpia el contexto y muestra una pantalla inicial nueva.
     */
    public void mostrarBienvenida() {
        cerrarVentanasDelFlujo();
        reiniciarContextoFlujo();
        new JFrameBienvenida(this).setVisible(true);
    }

    public void iniciarConsultaEventosConfirmados() {
        try {
            JFrameEventosConfirmados ventana
                    = new JFrameEventosConfirmados(this);
            ventana.setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron consultar los eventos confirmados: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public List<DTOEvento> obtenerEventosConfirmados() {
        try {
            List<DTOEvento> eventos
                    = subsistemaModificacion.obtenerEventosConfirmados();

            return eventos == null ? new ArrayList<>() : eventos;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los eventos confirmados: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return new ArrayList<>();
        }
    }

    public List<DTOEvento> obtenerEventosModificables() {
        try {
            List<DTOEvento> eventos
                    = subsistemaModificacion.obtenerEventosModificables();

            return eventos == null ? new ArrayList<>() : eventos;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los eventos modificables: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return new ArrayList<>();
        }
    }

    public boolean iniciarModificarEvento(int idEvento) {
        try {
            DTOEvento evento
                    = subsistemaModificacion.consultarEventoSeleccionado(idEvento);

            if (evento == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "No se encontró el evento seleccionado.",
                        "Evento no encontrado",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }

            List<DTODetalleSolicitud> recursos
                    = subsistemaModificacion.obtenerRecursosEventoSolicitado(idEvento);

            JFrameModificarEvento ventana
                    = new JFrameModificarEvento(this, evento, recursos);

            ventana.setVisible(true);
            return true;

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    ex.getMessage(),
                    "No se puede modificar el evento",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo abrir la modificación: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public boolean confirmarCambiosModificacion(
            DTOEvento datosEvento,
            List<DTODetalleSolicitud> recursosEvento) {
        try {
            boolean guardado = subsistemaModificacion.confirmar(
                    datosEvento,
                    recursosEvento,
                    null
            );

            if (!guardado) {
                JOptionPane.showMessageDialog(
                        null,
                        "No se pudieron guardar todos los cambios.",
                        "Error al modificar",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            return guardado;

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    ex.getMessage(),
                    "No se pueden guardar los cambios",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Ocurrió un error al guardar los cambios: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public String obtenerNombreClienteEvento(DTOEvento evento) {
        if (evento == null || evento.getIdCliente() <= 0) {
            return "Cliente no asociado";
        }

        DTOCliente cliente
                = subsistemaEvento.consultarClientePorId(
                        evento.getIdCliente()
                );

        if (cliente == null
                || cliente.getNombre() == null
                || cliente.getNombre().isBlank()) {
            return "Cliente no asociado";
        }

        return cliente.getNombre();
    }

    public boolean confirmarCambiosModificacion(
            DTOEvento datosEvento,
            List<DTODetalleSolicitud> recursosEvento,
            int idLocalEvento) {
        try {
            if (datosEvento == null) {
                JOptionPane.showMessageDialog(
                        null,
                        "Los datos del evento no pueden ser nulos.",
                        "Datos inválidos",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }

            datosEvento.setIdLocalEvento(idLocalEvento);

            return subsistemaModificacion.confirmar(
                    datosEvento,
                    recursosEvento,
                    null
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    ex.getMessage(),
                    "No se pudieron guardar los cambios",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Ocurrió un error al guardar los cambios: "
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public void iniciarConsultaEspacios(JFrameBienvenida bienvenida) {
        JFrameConsultarEspacios ventana = new JFrameConsultarEspacios(bienvenida);
        ventana.setVisible(true);
        bienvenida.setVisible(false);
    }

   

    public void abrirSeleccion(JFrameBienvenida bienvenida) {
        this.bienvenidaCierre = bienvenida;
        JFrameSeleccionCierre ventana = new JFrameSeleccionCierre(this);
        bienvenidaCierre.setVisible(false);
        ventana.setLocationRelativeTo(bienvenidaCierre);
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
     * Actualiza la tabla de selección con los eventos que cumplen los
     * criterios.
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

        JFrameRegistrarCierre formulario
                = new JFrameRegistrarCierre(this, evento, orden);
        formulario.setLocationRelativeTo(ventanaSeleccion);
        formulario.setVisible(true);
        ventanaSeleccion.dispose();
    }

    /**
     * Valida y envía los datos reales al subsistema de eventos para registrar
     * el cierre.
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
     * @return {@code true} cuando el registro y el cierre concluyen
     * correctamente.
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
     * Cierra la ventana actual del flujo y vuelve a mostrar la pantalla
     * inicial.
     *
     * @param ventanaActual ventana que se debe cerrar.
     */
    public void volverABienvenida(java.awt.Window ventanaActual) {
        ventanaActual.dispose();
        bienvenidaCierre.setVisible(true);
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

    public void iniciarGestionLocales(JFrameBienvenida bienvenida) {
        presentacion.vistasLocalesEvento.GestionLocales ventana
                = new presentacion.vistasLocalesEvento.GestionLocales();
        ventana.setLocationRelativeTo(bienvenida);
        ventana.setVisible(true);
        bienvenida.setVisible(false);
        
    }
    
    public void iniciarAsignarPersonal(JFrameBienvenida bienvenida) {
    controlPresentacion control = new controlPresentacion();
    JFrameAsignarPersonal ventana =new JFrameAsignarPersonal(control);
    ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    ventana.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosed(WindowEvent e) {
            bienvenida.setVisible(true);
        }
    });
    bienvenida.setVisible(false);
    ventana.setVisible(true);
}
}
