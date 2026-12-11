package vistas;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import control.controlPresentacion;
import objetosDTO.*;

/**
 * Muestra las asignaciones guardadas y permite regresar al listado.
 * @author Andre
 */
public class PanelConfirmarAsignacion extends JPanel {
    private final controlPresentacion control;
    private final JFrameAsignarPersonal frame;
    private final JLabel titulo=new JLabel("Resultado"), estado=new JLabel("Asignación guardada"), detalle=new JLabel();
    private final JTable tabla=new JTable();

    /**
     * Crea el panel de resultado.
     * @param control controlador
     * @param frame ventana principal
     */
    public PanelConfirmarAsignacion(controlPresentacion control, JFrameAsignarPersonal frame) {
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
        estado.setFont(estado.getFont().deriveFont(Font.BOLD, 19f));
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(titulo, BorderLayout.NORTH);
        JPanel caja=new JPanel(new BorderLayout(8, 8));
        caja.setBackground(Color.WHITE);
        caja.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel arriba=new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.add(estado);
        arriba.add(detalle);
        caja.add(arriba, BorderLayout.NORTH);
        caja.add(new JScrollPane(tabla));
        add(caja);
        JPanel abajo=new JPanel();
        abajo.setBackground(new Color(220, 220, 220));
        abajo.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton volver=new JButton("Volver a eventos");
        volver.setBackground(Color.WHITE);
        volver.setForeground(Color.BLACK);
        volver.setFocusPainted(false);
        volver.setBorder(new EmptyBorder(10, 18, 10, 18));
        volver.setOpaque(true);
        volver.addActionListener(e->volverAEventos());
        abajo.add(volver);
        add(abajo, BorderLayout.SOUTH);
    }

    /**
     * Presenta la asignación guardada.
     * @param asignaciones asignaciones confirmadas
     * @return true si se mostró
     */
    public boolean mostrarResultado(List<DTOAsignacionPersonal> asignaciones) {
        DTOEvento e=frame.evento();
        titulo.setText("Folio "+e.getIdEvento()+" · Resultado");
        boolean completa=control.solicitarResumen(e.getIdEvento(), frame.seleccionados());
        estado.setForeground(completa?new Color(49, 95, 32):new Color(140, 90, 20));
        estado.setText(completa?"Asignación guardada":"Asignación guardada · Pendiente");
        long actividades=asignaciones.stream().map(DTOAsignacionPersonal::getEspecialidad).distinct().filter(s->asignaciones.stream().filter(a->a.getEspecialidad().equals(s)).count()>=java.util.Collections.frequency(frame.requeridas(), s)).count();
        detalle.setText(asignaciones.size()+" personas · "+actividades+" actividades cubiertas");
        var m=(DefaultTableModel)tabla.getModel();
        m.setRowCount(0);
        for(DTOAsignacionPersonal a:asignaciones)m.addRow(new Object[] {
            frame.nombrePersonal(a.getIdPersonal()), frame.nombreActividad(a.getEspecialidad())
        });
        return true;
    }

    /**
     * Atiende el botón Volver a eventos.
     */
    public void volverAEventos() {
        frame.volverEventos();
    }
}
