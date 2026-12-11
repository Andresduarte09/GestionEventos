package vistas;

import java.awt.*;
import java.util.List;
import java.util.Collections;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import control.controlPresentacion;
import objetosDTO.*;

/**
 * Revisa la asignación y su cobertura antes de confirmarla.
 * @author Andre
 */
public class PanelRevisarCobertura extends JPanel {
    private final controlPresentacion control;
    private final JFrameAsignarPersonal frame;
    private DTOEvento evento;
    private List<DTOAsignacionPersonal> asignaciones=List.of();
    private final JLabel titulo=new JLabel("Revisar asignación"), cobertura=new JLabel();
    private final JTable tabla=new JTable();

    /**
     * Crea la pantalla de revisión.
     * @param control controlador
     * @param frame ventana principal
     */
    public PanelRevisarCobertura(controlPresentacion control, JFrameAsignarPersonal frame) {
        this.control=control;
        this.frame=frame;
        tabla.setModel(new DefaultTableModel(new String[] {"Persona", "Actividad"}, 0) {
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
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 19f));
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tabla));
        JPanel abajo=new JPanel();
        abajo.setBackground(new Color(220, 220, 220));
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        abajo.add(cobertura);
        abajo.add(Box.createVerticalStrut(20));
        JPanel acciones=new JPanel();
        acciones.setBackground(new Color(220, 220, 220));
        acciones.setLayout(new BorderLayout());
        JButton confirmar=new JButton("Confirmar");
        confirmar.setBackground(new Color(43, 43, 43));
        confirmar.setForeground(Color.WHITE);
        confirmar.setFocusPainted(false);
        confirmar.setBorder(new EmptyBorder(10, 18, 10, 18));
        confirmar.setOpaque(true);
        confirmar.addActionListener(e->confirmarAsignacion());
        acciones.add(confirmar, BorderLayout.EAST);
        abajo.add(acciones);
        add(abajo, BorderLayout.SOUTH);
    }

    /**
     * Muestra resumen y cobertura.
     * @param evento evento actual
     * @param asignaciones selección
     * @return true si se cargó
     */
    public boolean mostrarResumen(DTOEvento evento, List<DTOAsignacionPersonal> asignaciones) {
        this.evento=evento;
        this.asignaciones=List.copyOf(asignaciones);
        titulo.setText("Folio "+evento.getIdEvento()+" · Revisar asignación");
        var m=(DefaultTableModel)tabla.getModel();
        m.setRowCount(0);
        for(DTOAsignacionPersonal a:asignaciones)m.addRow(new Object[] {
            frame.nombrePersonal(a.getIdPersonal()), frame.nombreActividad(a.getEspecialidad())
        });
        boolean completa=control.solicitarResumen(evento.getIdEvento(), frame.seleccionados());
        int cubiertas=0;
        for(String s:new java.util.LinkedHashSet<>(frame.requeridas()))cubiertas+=Math.min(Collections.frequency(frame.requeridas(), s), (int)asignaciones.stream().filter(a->a.getEspecialidad().equals(s)).count());
        cobertura.setForeground(completa?new Color(49, 95, 32):new Color(140, 90, 20));
        cobertura.setText(cubiertas+" de "+frame.requeridas().size()+" personas · "+(completa?"Cobertura completa":"Cobertura insuficiente · Pendiente"));
        return true;
    }

    /**
     * Atiende el botón Confirmar.
     */
    public void confirmarAsignacion() {
        if(evento!=null)frame.confirmar();
    }
}
