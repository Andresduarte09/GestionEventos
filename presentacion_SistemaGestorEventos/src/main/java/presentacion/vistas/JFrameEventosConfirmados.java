/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.vistas;

import dto.DTOEvento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import presentacion.control.ControlPresentacion;

public class JFrameEventosConfirmados extends JFrame {

    private static final Color VERDE = new Color(0, 151, 82);
    private static final Color TURQUESA = new Color(119, 213, 198);
    private static final Color MAGENTA = new Color(213, 45, 165);
    private static final Color MORADO = new Color(140, 27, 105);
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ControlPresentacion control;
    private final List<DTOEvento> todosConfirmados = new ArrayList<>();
    private final List<DTOEvento> eventosMostrados = new ArrayList<>();

    private final JComboBox<String> filtroEventos =
            new JComboBox<>(new String[]{
                "Todos los eventos",
                "Solo eventos modificables"
            });

    private final JComboBox<String> filtroTipo =
            new JComboBox<>(new String[]{
                "Todos los eventos",
                "Cumpleaños",
                "Boda",
                "Festejo"
            });

    private final JComboBox<String> ordenFecha =
            new JComboBox<>(new String[]{
                "Más cercano",
                "Más lejano"
            });

    private final JTable tabla = new JTable();

    public JFrameEventosConfirmados(ControlPresentacion control) {
        this.control = control;

        setTitle("Eventos confirmados");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1100, 730);
        setLocationRelativeTo(null);

        construirVista();

        List<DTOEvento> eventos = control.obtenerEventosConfirmados();
        if (eventos != null) {
            todosConfirmados.addAll(eventos);
        }

        actualizarTabla();
    }

    private void construirVista() {
        JPanel raiz = new JPanel(new BorderLayout(0, 0));
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel titulo = new JLabel("Eventos confirmados", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.PLAIN, 34));
        titulo.setForeground(new Color(25, 45, 38));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(VERDE);
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );
        encabezado.add(titulo, BorderLayout.CENTER);

        JPanel panelFiltros = new JPanel(
                new java.awt.GridLayout(1, 3, 10, 0)
        );
        panelFiltros.setBackground(TURQUESA);
        panelFiltros.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 12, 12)
        );

        panelFiltros.add(crearPanelFiltro(
                "Eventos",
                "Filtrar",
                filtroEventos
        ));
        panelFiltros.add(crearPanelFiltro(
                "Tipo de evento",
                "Filtrar",
                filtroTipo
        ));
        panelFiltros.add(crearPanelFiltro(
                "Fecha y hora",
                "Ordenar",
                ordenFecha
        ));

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Eventos",
                    "Tipo de evento",
                    "Fecha y hora"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla.setModel(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(48);
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 15));
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );
        tabla.getTableHeader().setBackground(VERDE);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderizador =
                new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focus,
                    int row,
                    int column) {

                java.awt.Component componente =
                        super.getTableCellRendererComponent(
                                table, value, selected, focus, row, column
                        );

                componente.setBackground(
                        selected
                                ? new Color(44, 161, 137)
                                : TURQUESA
                );
                componente.setForeground(Color.WHITE);
                setBorder(
                        BorderFactory.createEmptyBorder(0, 12, 0, 8)
                );
                return componente;
            }
        };

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(renderizador);
        }

        tabla.getColumnModel().getColumn(0).setPreferredWidth(420);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(230);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(320);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(TURQUESA);
        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 220, 213)
                )
        );

        JButton cancelar = new JButton("Cancelar");
        cancelar.setBackground(MORADO);
        cancelar.setForeground(Color.WHITE);
        cancelar.setFocusPainted(false);
        cancelar.setFont(new Font("SansSerif", Font.PLAIN, 17));
        cancelar.addActionListener(event -> volverBienvenida());

        JButton modificar = new JButton("Modificar");
        modificar.setBackground(MAGENTA);
        modificar.setForeground(new Color(30, 20, 28));
        modificar.setFocusPainted(false);
        modificar.setFont(new Font("SansSerif", Font.PLAIN, 20));
        modificar.addActionListener(event -> modificarSeleccionado());

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.add(cancelar, BorderLayout.WEST);
        acciones.add(modificar, BorderLayout.EAST);

        JPanel contenido = new JPanel(new BorderLayout(0, 0));
        contenido.setBackground(TURQUESA);
        contenido.add(panelFiltros, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);

        raiz.add(encabezado, BorderLayout.NORTH);
        raiz.add(contenido, BorderLayout.CENTER);
        raiz.add(acciones, BorderLayout.SOUTH);

        filtroEventos.addActionListener(event -> actualizarTabla());
        filtroTipo.addActionListener(event -> actualizarTabla());
        ordenFecha.addActionListener(event -> actualizarTabla());

        tabla.getSelectionModel().addListSelectionListener(
                this::cambioSeleccion
        );

        setContentPane(raiz);
    }

    private JPanel crearPanelFiltro(
            String titulo,
            String etiqueta,
            java.awt.Component componente) {

        JPanel panel = new JPanel(new BorderLayout(4, 5));
        panel.setOpaque(false);

        JLabel encabezado = new JLabel(titulo, JLabel.CENTER);
        encabezado.setForeground(Color.WHITE);
        encabezado.setFont(new Font("SansSerif", Font.PLAIN, 23));

        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.add(new JLabel(etiqueta));
        fila.add(componente);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(fila, BorderLayout.CENTER);
        return panel;
    }

    private void cambioSeleccion(ListSelectionEvent event) {
        // La selección no necesita lógica adicional; evita que se
        // confunda el listener de selección con los filtros.
    }

    private void actualizarTabla() {
        List<DTOEvento> eventos = new ArrayList<>();

        if ("Solo eventos modificables".equals(
                filtroEventos.getSelectedItem())) {
            List<DTOEvento> modificables =
                    control.obtenerEventosModificables();

            if (modificables != null) {
                eventos.addAll(modificables);
            }
        } else {
            eventos.addAll(todosConfirmados);
        }

        String tipoSeleccionado =
                (String) filtroTipo.getSelectedItem();

        if (tipoSeleccionado != null
                && !"Todos los eventos".equals(tipoSeleccionado)) {
            eventos.removeIf(evento ->
                    evento == null
                    || evento.getTipoEvento() == null
                    || !tipoSeleccionado.equalsIgnoreCase(
                            evento.getTipoEvento().trim()
                    )
            );
        }

        Comparator<DTOEvento> comparador = crearComparadorFechaHora(
                "Más lejano".equals(ordenFecha.getSelectedItem())
        );
        eventos.sort(comparador);

        eventosMostrados.clear();
        eventosMostrados.addAll(eventos);

        DefaultTableModel modelo =
                (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);

        for (DTOEvento evento : eventosMostrados) {
            modelo.addRow(new Object[]{
                "Cliente: " + control.obtenerNombreClienteEvento(evento),
                texto(evento.getTipoEvento()),
                formatearFechaHora(
                        evento.getFechaEvento(),
                        evento.getHoraInicio(),
                        evento.getHoraFin()
                )
            });
        }
    }

    private Comparator<DTOEvento> crearComparadorFechaHora(
            boolean descendente) {

        return (primero, segundo) -> {
            LocalDate fechaPrimero = primero.getFechaEvento();
            LocalDate fechaSegundo = segundo.getFechaEvento();

            if (fechaPrimero == null && fechaSegundo != null) {
                return 1;
            }
            if (fechaPrimero != null && fechaSegundo == null) {
                return -1;
            }

            int comparacion = 0;

            if (fechaPrimero != null) {
                comparacion = fechaPrimero.compareTo(fechaSegundo);
            }

            if (comparacion == 0) {
                LocalTime horaPrimero = primero.getHoraInicio();
                LocalTime horaSegundo = segundo.getHoraInicio();

                if (horaPrimero == null && horaSegundo != null) {
                    return 1;
                }
                if (horaPrimero != null && horaSegundo == null) {
                    return -1;
                }
                if (horaPrimero != null) {
                    comparacion = horaPrimero.compareTo(horaSegundo);
                }
            }

            return descendente ? -comparacion : comparacion;
        };
    }

    private void modificarSeleccionado() {
        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un evento primero.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        if (filaModelo < 0 || filaModelo >= eventosMostrados.size()) {
            return;
        }

        DTOEvento evento = eventosMostrados.get(filaModelo);

        if (control.iniciarModificarEvento(evento.getIdEvento())) {
            dispose();
        }
    }

    private void volverBienvenida() {
        dispose();
        control.mostrarBienvenida();
    }

    private String formatearFechaHora(
            LocalDate fecha,
            LocalTime inicio,
            LocalTime fin) {

        String fechaTexto =
                fecha == null ? "—" : fecha.format(FECHA);

        String horario;
        if (inicio == null) {
            horario = "—";
        } else if (fin == null) {
            horario = inicio.toString();
        } else {
            horario = inicio + " - " + fin;
        }

        return fechaTexto + " | " + horario;
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }
}