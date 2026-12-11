package vistas;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import control.controlPresentacion;
import objetosDTO.DTOEvento;

/**
 * Pantalla de búsqueda y selección del evento.
 * @author Andre
 */
public class PanelSeleccionarEvento extends JPanel {
    private final controlPresentacion control;
    private final JFrameAsignarPersonal frame;
    private List<DTOEvento> eventos=List.of();
    private final JTextField busqueda=new JTextField();
    private final JTable tabla=new JTable();
    private final JLabel seleccionado=new JLabel("Seleccionado: ninguno");
    private final JButton abrir=new JButton("Seleccionar evento");

    /**
     * Crea la pantalla.
     * @param control controlador
     * @param frame ventana principal
     */
    public PanelSeleccionarEvento(controlPresentacion control, JFrameAsignarPersonal frame) {
        this.control=control;
        this.frame=frame;
        tabla.setModel(new DefaultTableModel(new String[] {"Folio", "Evento / cliente", "Fecha", "Estado"}, 0) {
            /**
             * Impide editar las celdas de la tabla.
             * @param fila fila de la celda
             * @param columna columna de la celda
             * @return false, porque la tabla es de solo lectura
             */
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        tabla.setRowHeight(31);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowGrid(false);
        tabla.setFillsViewportHeight(true);
        abrir.setBackground(new Color(43, 43, 43));
        abrir.setForeground(Color.WHITE);
        abrir.setFocusPainted(false);
        abrir.setBorder(new EmptyBorder(10, 18, 10, 18));
        abrir.setOpaque(true);
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        JPanel arriba=new JPanel();
        arriba.setBackground(new Color(220, 220, 220));
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        JLabel titulo=new JLabel("Seleccionar evento");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 19f));
        arriba.add(titulo);
        arriba.add(Box.createVerticalStrut(10));
        arriba.add(new JLabel("Busca por folio. Deja el campo vacío para mostrar todos los eventos."));
        arriba.add(Box.createVerticalStrut(12));
        JPanel buscar=new JPanel();
        buscar.setBackground(new Color(220, 220, 220));
        buscar.setLayout(new BorderLayout(8, 0));
        JButton b=new JButton("Buscar");
        b.setBackground(new Color(43, 43, 43));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.setOpaque(true);
        b.addActionListener(e->buscarEventos());
        busqueda.addActionListener(e->buscarEventos());
        buscar.add(busqueda);
        buscar.add(b, BorderLayout.EAST);
        arriba.add(buscar);
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel abajo=new JPanel();
        abajo.setBackground(new Color(220, 220, 220));
        abajo.setLayout(new BorderLayout());
        abrir.setEnabled(false);
        abrir.addActionListener(e-> {
            int r=tabla.getSelectedRow();
            if(r>=0)seleccionarEvento((Integer)tabla.getValueAt(r, 0));
            else JOptionPane.showMessageDialog(this, "Selecciona un evento.");
        });
        abajo.add(seleccionado);
        abajo.add(abrir, BorderLayout.EAST);
        add(abajo, BorderLayout.SOUTH);
        tabla.getSelectionModel().addListSelectionListener(e-> {
            int r=tabla.getSelectedRow();
            boolean completo=r>=0 && "Completo".equalsIgnoreCase(String.valueOf(tabla.getValueAt(r, 3)));
            abrir.setEnabled(r>=0 && !completo);
            abrir.setToolTipText(completo?"Este evento ya tiene todo el personal asignado.":null);
            seleccionado.setText(r<0?"Seleccionado: ninguno":"Seleccionado: Folio "+tabla.getValueAt(r, 0)+" · "+tabla.getValueAt(r, 1)+(completo?" (completo)":""));
        });
    }

    /**
     * Atiende el botón Buscar.
     */
    public void buscarEventos() {
        try {
            List<DTOEvento> encontrados=control.consultarEventos(busqueda.getText());
            mostrarEventos(encontrados);
            if(encontrados.isEmpty() && !busqueda.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Evento no encontrado.");
            }
        } catch(IllegalArgumentException ex) {
            mostrarEventos(List.of());
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /**
     * Carga la tabla.
     * @param eventos eventos a mostrar
     * @return true si se cargó
     */
    public boolean mostrarEventos(List<DTOEvento> eventos) {
        this.eventos=List.copyOf(eventos);
        var m=(DefaultTableModel)tabla.getModel();
        m.setRowCount(0);
        for(DTOEvento e:this.eventos)m.addRow(new Object[] {
            e.getIdEvento(), e.getNombre(), e.getFecha().format(DateTimeFormatter.ofPattern("dd MMM yyyy", java.util.Locale.forLanguageTag("es-MX"))), e.getEstado()
        });
        if(m.getRowCount()>0) {
            tabla.setRowSelectionInterval(0, 0);
        } else {
            abrir.setEnabled(false);
            abrir.setToolTipText(null);
            seleccionado.setText("Seleccionado: ninguno");
        }
        return true;
    }

    /**
     * Abre únicamente los eventos que aún requieren personal.
     * @param idEvento folio seleccionado
     */
    public void seleccionarEvento(int idEvento) {
        DTOEvento evento=control.abrirAsignacion(idEvento);
        if(evento==null) {
            JOptionPane.showMessageDialog(this, "Evento no encontrado.");
            return;
        }
        if("Completo".equalsIgnoreCase(evento.getEstado())) {
            JOptionPane.showMessageDialog(this, "Este evento ya tiene todo el personal asignado.", "Evento completo", JOptionPane.INFORMATION_MESSAGE);
            buscarEventos();
            return;
        }
        frame.abrir(evento);
    }
}
