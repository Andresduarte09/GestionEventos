/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.vistas;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.components.TimePicker;
import dto.DTODetalleSolicitud;
import dto.DTOLocalEvento;
import dto.DTOEvento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import presentacion.control.ControlPresentacion;

public class JFrameModificarEvento extends JFrame {

    private static final Color FONDO = new Color(247, 249, 248);
    private static final Color VERDE = new Color(0, 151, 96);
    private static final Color GRIS = new Color(232, 232, 232);
    private static final Color MORADO = new Color(140, 32, 110);

    private final ControlPresentacion control;
    private final DTOEvento eventoOriginal;
    private final List<DTODetalleSolicitud> recursos;
    private final List<DTODetalleSolicitud> recursosVisibles =
            new ArrayList<>();
    private final List<DTOLocalEvento> localesDisponibles =
            new ArrayList<>();

    private final JComboBox<String> comboTipo =
            new JComboBox<>(new String[]{
                "Cumpleaños", "Boda", "Festejo"
            });

    private final JComboBox<DTOLocalEvento> comboUbicacion =
            new JComboBox<>();

    private final DatePickerSettings fechaSettings;
    private final DatePicker fechaPicker;

    private final TimePicker horaInicioPicker =
            new TimePicker();

    private final TimePicker horaFinPicker =
            new TimePicker();

    private final JTextField txtAsistentes =
            new JTextField();

    private final DefaultListModel<String> modeloCategorias =
            new DefaultListModel<>();

    private final JList<String> listaCategorias =
            new JList<>(modeloCategorias);

    private final JTable tablaRecursos =
            new JTable();

    private int filaFormulario;

    public JFrameModificarEvento(
            ControlPresentacion control,
            DTOEvento evento,
            List<DTODetalleSolicitud> recursos) {

        if (control == null || evento == null) {
            throw new IllegalArgumentException(
                    "El controlador y el evento son obligatorios."
            );
        }

        this.control = control;
        this.eventoOriginal = copiarEvento(evento);
        this.recursos = copiarRecursos(recursos);
        this.fechaSettings = new DatePickerSettings();
        this.fechaSettings.setAllowKeyboardEditing(false);
        this.fechaPicker = new DatePicker(fechaSettings);

        this.fechaSettings.setDateRangeLimits(
                LocalDate.now().plusDays(8),
                null
        );

        this.fechaPicker.setPreferredSize(
                new Dimension(220, 36)
        );
        this.fechaPicker.setMinimumSize(
                new Dimension(200, 32)
        );

        setTitle("Modificar evento");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(950, 620));
        setSize(1000, 680);
        setLocationRelativeTo(null);

        configurarComboUbicacion();
        construirVista();
        cargarDatos();
        cargarCategorias();
        cargarLocalesRecomendados();

        fechaPicker.addDateChangeListener(
                event -> cargarLocalesRecomendados()
        );
        horaInicioPicker.addTimeChangeListener(
                event -> cargarLocalesRecomendados()
        );
        horaFinPicker.addTimeChangeListener(
                event -> cargarLocalesRecomendados()
        );
    }

    private void configurarComboUbicacion() {
        comboUbicacion.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focus) {

                super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        selected,
                        focus
                );

                if (value instanceof DTOLocalEvento local) {
                    setText(local.getNombreLocal());
                } else if (value == null) {
                    setText("Selecciona un local recomendado");
                }

                return this;
            }
        });
    }

    private void construirVista() {
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBackground(FONDO);
        raiz.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel titulo = new JLabel(
                "Modificando evento de: "
                + control.obtenerNombreClienteEvento(eventoOriginal)
        );
        titulo.setFont(new Font("SansSerif", Font.PLAIN, 27));
        titulo.setForeground(new Color(45, 45, 45));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(
                                        new Color(220, 220, 220)
                                ),
                                "Información del evento"
                        ),
                        BorderFactory.createEmptyBorder(12, 10, 12, 10)
                )
        );

        filaFormulario = 0;
        agregarCampo(formulario, "Tipo", comboTipo);
        agregarCampo(formulario, "Ubicación", comboUbicacion);
        agregarCampo(formulario, "Fecha", fechaPicker);
        agregarCampo(formulario, "Hora de inicio", horaInicioPicker);
        agregarCampo(formulario, "Hora de fin", horaFinPicker);
        agregarCampo(
                formulario,
                "Número de asistentes",
                txtAsistentes
        );

        listaCategorias.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        listaCategorias.setFixedCellHeight(46);
        listaCategorias.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );
        listaCategorias.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        JPanel panelCategorias =
                new JPanel(new BorderLayout());
        panelCategorias.setBackground(GRIS);
        panelCategorias.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        JScrollPane scrollCategorias =
                new JScrollPane(listaCategorias);
        scrollCategorias.setBorder(
                BorderFactory.createLineBorder(
                        new Color(206, 93, 229),
                        2
                )
        );
        panelCategorias.add(
                scrollCategorias,
                BorderLayout.CENTER
        );

        tablaRecursos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablaRecursos.setRowHeight(42);
        tablaRecursos.getTableHeader().setReorderingAllowed(false);

        JPanel panelRecursos =
                new JPanel(new BorderLayout(8, 8));
        panelRecursos.setBackground(GRIS);
        panelRecursos.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
        panelRecursos.add(
                new JScrollPane(tablaRecursos),
                BorderLayout.CENTER
        );

        JButton sumar = new JButton("+");
        JButton restar = new JButton("−");
        sumar.setFont(new Font("SansSerif", Font.BOLD, 23));
        restar.setFont(new Font("SansSerif", Font.BOLD, 23));

        JPanel ajustes = new JPanel();
        ajustes.setOpaque(false);
        ajustes.add(sumar);
        ajustes.add(restar);
        panelRecursos.add(ajustes, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        GridBagConstraints gbcCentro = new GridBagConstraints();
        gbcCentro.gridy = 0;
        gbcCentro.fill = GridBagConstraints.BOTH;
        gbcCentro.weighty = 1.0;

        gbcCentro.gridx = 0;
        gbcCentro.weightx = 0.34;
        gbcCentro.weighty = 1.0;
        gbcCentro.fill = GridBagConstraints.BOTH;
        gbcCentro.anchor = GridBagConstraints.NORTH;
        gbcCentro.insets = new Insets(0, 0, 0, 14);
        centro.add(formulario, gbcCentro);

        gbcCentro.gridx = 1;
        gbcCentro.weightx = 0.30;
        gbcCentro.insets = new Insets(0, 0, 0, 14);
        centro.add(panelCategorias, gbcCentro);

        gbcCentro.gridx = 2;
        gbcCentro.weightx = 0.36;
        gbcCentro.insets = new Insets(0, 0, 0, 0);
        centro.add(panelRecursos, gbcCentro);

        JButton cancelar = new JButton("Cancelar");
        cancelar.setBackground(MORADO);
        cancelar.setForeground(Color.WHITE);
        cancelar.setFocusPainted(false);

        JButton confirmar = new JButton("Confirmar cambios");
        confirmar.setBackground(VERDE);
        confirmar.setForeground(Color.WHITE);
        confirmar.setFocusPainted(false);

        JPanel acciones =
                new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.add(cancelar, BorderLayout.WEST);
        acciones.add(confirmar, BorderLayout.EAST);

        raiz.add(titulo, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(acciones, BorderLayout.SOUTH);

        listaCategorias.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                actualizarTablaRecursos();
            }
        });

        sumar.addActionListener(event -> ajustarCantidad(1));
        restar.addActionListener(event -> ajustarCantidad(-1));
        cancelar.addActionListener(event -> volverAConfirmados());
        confirmar.addActionListener(event -> confirmarCambios());

        setContentPane(raiz);
    }

    private void agregarCampo(
            JPanel panel,
            String etiqueta,
            java.awt.Component componente) {

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = filaFormulario;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        if (componente instanceof DatePicker) {
            componente.setPreferredSize(
                    new Dimension(220, 36)
            );
            componente.setMinimumSize(
                    new Dimension(200, 34)
            );
        }

        panel.add(componente, gbc);
        filaFormulario++;
    }

    private void cargarDatos() {
        if (eventoOriginal.getTipoEvento() != null) {
            comboTipo.setSelectedItem(
                    eventoOriginal.getTipoEvento()
            );
        }

        LocalDate fechaInicial =
                eventoOriginal.getFechaEvento();

        if (fechaInicial != null
                && fechaInicial.isAfter(
                        LocalDate.now().plusDays(7))) {
            fechaPicker.setDate(fechaInicial);
        } else {
            fechaPicker.setDate(null);
        }

        horaInicioPicker.setTime(
                eventoOriginal.getHoraInicio()
        );
        horaFinPicker.setTime(
                eventoOriginal.getHoraFin()
        );

        txtAsistentes.setText(
                Integer.toString(
                        eventoOriginal.getNumAsistentes()
                )
        );
    }

    private void cargarLocalesRecomendados() {
        LocalDate fecha = fechaPicker.getDate();
        LocalTime horaInicio = horaInicioPicker.getTime();
        LocalTime horaFin = horaFinPicker.getTime();

        if (fecha == null
                || horaInicio == null
                || horaFin == null) {
            return;
        }

        String tipoLocal = obtenerTipoLocalActual();
        if (tipoLocal == null) {
            return;
        }

        DTOEvento borrador = copiarEvento(eventoOriginal);
        borrador.setFechaEvento(fecha);
        borrador.setHoraInicio(horaInicio);
        borrador.setHoraFin(horaFin);

        String textoAsistentes =
                txtAsistentes.getText().trim();

        if (textoAsistentes.matches("\\d+")) {
            borrador.setNumAsistentes(
                    Integer.parseInt(textoAsistentes)
            );
        }

        List<DTOLocalEvento> recomendados =
                control.consultarLocalesDisponibles(
                        borrador,
                        tipoLocal
                );

        localesDisponibles.clear();
        comboUbicacion.removeAllItems();

        if (recomendados != null) {
            localesDisponibles.addAll(recomendados);

            for (DTOLocalEvento local : recomendados) {
                comboUbicacion.addItem(local);
            }
        }

        for (int i = 0; i < localesDisponibles.size(); i++) {
            if (localesDisponibles.get(i).getIdLocalEvento()
                    == eventoOriginal.getIdLocalEvento()) {
                comboUbicacion.setSelectedIndex(i);
                return;
            }
        }

        if (comboUbicacion.getItemCount() > 0) {
            comboUbicacion.setSelectedIndex(0);
        }
    }

    private String obtenerTipoLocalActual() {
        if (eventoOriginal.getIdLocalEvento() > 0) {
            DTOLocalEvento local =
                    control.consultarLocalEvento(
                            eventoOriginal.getIdLocalEvento()
                    );

            if (local != null) {
                return local.getTipoLocal();
            }
        }

        String ubicacion = eventoOriginal.getUbicacion();
        if (ubicacion == null) {
            return null;
        }

        String normalizada = ubicacion.toLowerCase();

        if (normalizada.contains("auditorio")) {
            return "Auditorio";
        }
        if (normalizada.contains("jardín")
                || normalizada.contains("jardin")) {
            return "Jardín";
        }
        if (normalizada.contains("salón")
                || normalizada.contains("salon")) {
            return "Salón";
        }

        return null;
    }

    private void cargarCategorias() {
        String categoriaSeleccionada =
                listaCategorias.getSelectedValue();

        modeloCategorias.clear();

        for (DTODetalleSolicitud recurso : recursos) {
            if (recurso == null) {
                continue;
            }

            String categoria =
                    recurso.getCategoriaSolicitada();

            if (categoria != null
                    && !categoria.isBlank()
                    && !modeloCategorias.contains(categoria)) {
                modeloCategorias.addElement(categoria);
            }
        }

        if (modeloCategorias.isEmpty()) {
            listaCategorias.clearSelection();
            actualizarTablaRecursos();
            return;
        }

        if (categoriaSeleccionada != null
                && modeloCategorias.contains(
                        categoriaSeleccionada
                )) {
            listaCategorias.setSelectedValue(
                    categoriaSeleccionada,
                    true
            );
        } else {
            listaCategorias.setSelectedIndex(0);
        }

        actualizarTablaRecursos();
    }

    private void actualizarTablaRecursos() {
        String categoria =
                listaCategorias.getSelectedValue();

        recursosVisibles.clear();

        DefaultTableModel modelo =
                new DefaultTableModel(
                        new Object[]{"Recurso", "Cantidad"},
                        0
                ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }
        };

        for (DTODetalleSolicitud recurso : recursos) {
            if (recurso != null
                    && categoria != null
                    && categoria.equals(
                            recurso.getCategoriaSolicitada()
                    )) {
                recursosVisibles.add(recurso);
                modelo.addRow(new Object[]{
                    nombreRecurso(recurso),
                    recurso.getCantidadEstimada()
                });
            }
        }

        tablaRecursos.setModel(modelo);
    }

    private void ajustarCantidad(int cambio) {
        int fila = tablaRecursos.getSelectedRow();

        if (fila < 0
                || fila >= recursosVisibles.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un recurso primero.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        DTODetalleSolicitud recurso =
                recursosVisibles.get(fila);

        int nuevaCantidad =
                recurso.getCantidadEstimada() + cambio;

        if (nuevaCantidad < 0) {
            return;
        }

        recurso.setCantidadEstimada(nuevaCantidad);
        actualizarTablaRecursos();

        if (fila < tablaRecursos.getRowCount()) {
            tablaRecursos.setRowSelectionInterval(fila, fila);
        }
    }

    private void confirmarCambios() {
        try {
            String asistentesTexto =
                    txtAsistentes.getText().trim();

            if (!asistentesTexto.matches("[1-9]\\d*")) {
                throw new IllegalArgumentException(
                        "El número de asistentes debe ser un entero positivo."
                );
            }

            LocalDate fecha = fechaPicker.getDate();
            LocalTime horaInicio =
                    horaInicioPicker.getTime();
            LocalTime horaFin =
                    horaFinPicker.getTime();

            if (fecha == null
                    || horaInicio == null
                    || horaFin == null) {
                throw new IllegalArgumentException(
                        "Selecciona la fecha del calendario "
                        + "y completa ambos horarios."
                );
            }

            if (!fecha.isAfter(
                    LocalDate.now().plusDays(7))) {
                throw new IllegalArgumentException(
                        "La fecha debe ser posterior a los próximos siete días."
                );
            }

            DTOLocalEvento local =
                    (DTOLocalEvento)
                            comboUbicacion.getSelectedItem();

            if (local == null) {
                throw new IllegalArgumentException(
                        "Selecciona un local recomendado."
                );
            }

            DTOEvento datos = copiarEvento(eventoOriginal);
            datos.setTipoEvento(
                    (String) comboTipo.getSelectedItem()
            );
            datos.setFechaEvento(fecha);
            datos.setHoraInicio(horaInicio);
            datos.setHoraFin(horaFin);
            datos.setNumAsistentes(
                    Integer.parseInt(asistentesTexto)
            );
            datos.setIdLocalEvento(
                    local.getIdLocalEvento()
            );

            for (DTODetalleSolicitud recurso : recursos) {
                recurso.setIdEvento(datos.getIdEvento());
            }

            boolean guardado =
                    control.confirmarCambiosModificacion(
                            datos,
                            new ArrayList<>(recursos),
                            local.getIdLocalEvento()
                    );

            if (guardado) {
                JOptionPane.showMessageDialog(
                        this,
                        "Los cambios se guardaron correctamente."
                );
                volverAConfirmados();
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "No se pudieron guardar los cambios",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void volverAConfirmados() {
        dispose();
        control.iniciarConsultaEventosConfirmados();
    }

    private String nombreRecurso(
            DTODetalleSolicitud recurso) {

        String descripcion =
                recurso.getDescripcionSolicitud();

        if (descripcion == null
                || descripcion.isBlank()) {
            return "Recurso " + recurso.getIdRecurso();
        }

        return descripcion;
    }

    private DTOEvento copiarEvento(DTOEvento origen) {
        DTOEvento copia = new DTOEvento();

        copia.setIdEvento(origen.getIdEvento());
        copia.setIdCliente(origen.getIdCliente());
        copia.setTipoEvento(origen.getTipoEvento());
        copia.setFechaEvento(origen.getFechaEvento());
        copia.setUbicacion(origen.getUbicacion());
        copia.setFechaRegistro(origen.getFechaRegistro());
        copia.setNumAsistentes(origen.getNumAsistentes());
        copia.setNecesidadesIniciales(
                origen.getNecesidadesIniciales()
        );
        copia.setHoraInicio(origen.getHoraInicio());
        copia.setHoraFin(origen.getHoraFin());
        copia.setObservaciones(origen.getObservaciones());
        copia.setEstadoAtencion(origen.getEstadoAtencion());
        copia.setIdLocalEvento(origen.getIdLocalEvento());
        copia.setDetallesSolicitud(
                copiarRecursos(origen.getDetallesSolicitud())
        );

        return copia;
    }

    private List<DTODetalleSolicitud> copiarRecursos(
            List<DTODetalleSolicitud> origen) {

        List<DTODetalleSolicitud> copia = new ArrayList<>();

        if (origen == null) {
            return copia;
        }

        for (DTODetalleSolicitud detalle : origen) {
            if (detalle == null) {
                continue;
            }

            DTODetalleSolicitud nuevo =
                    new DTODetalleSolicitud();

            nuevo.setIdDetalleSolicitud(
                    detalle.getIdDetalleSolicitud()
            );
            nuevo.setIdEvento(detalle.getIdEvento());
            nuevo.setIdRecurso(detalle.getIdRecurso());
            nuevo.setCategoriaSolicitada(
                    detalle.getCategoriaSolicitada()
            );
            nuevo.setDescripcionSolicitud(
                    detalle.getDescripcionSolicitud()
            );
            nuevo.setPreferencias(detalle.getPreferencias());
            nuevo.setCantidadEstimada(
                    detalle.getCantidadEstimada()
            );
            nuevo.setObservaciones(detalle.getObservaciones());

            copia.add(nuevo);
        }

        return copia;
    }
}