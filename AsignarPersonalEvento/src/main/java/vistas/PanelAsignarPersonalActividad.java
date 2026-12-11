package vistas;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import control.controlPresentacion;
import objetosDTO.*;

/**
 * Permite elegir personal disponible por especialidad y cancelar la edición.
 * @author Andre
 */
public class PanelAsignarPersonalActividad extends JPanel {
    private final controlPresentacion control;
    private final JFrameAsignarPersonal frame;
    private DTOEvento evento;
    private List<DTOPersonal> personalDisponible=List.of();
    private List<DTOPersonal> personalSeleccionado=new ArrayList<>();
    private final CardLayout tarjetas=new CardLayout();
    private final JPanel edicion=new JPanel(), cancelacion=new JPanel();
    private final JLabel titulo=new JLabel("Seleccionar personal"), horario=new JLabel(), cantidad=new JLabel(), disponibles=new JLabel(), tituloCancelar=new JLabel("Cancelar asignación");
    private final JComboBox<String> especialidades=new JComboBox<>();
    private final JPanel lista=new JPanel();
    private String especialidadActual;
    private boolean cargando;

    /**
     * Crea el panel de personal.
     * @param control controlador
     * @param frame ventana principal
     */
    public PanelAsignarPersonalActividad(controlPresentacion control, JFrameAsignarPersonal frame) {
        this.control=control;
        this.frame=frame;
        edicion.setBackground(new Color(220, 220, 220));
        cancelacion.setBackground(new Color(220, 220, 220));
        lista.setBackground(new Color(220, 220, 220));
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 19f));
        tituloCancelar.setFont(tituloCancelar.getFont().deriveFont(Font.BOLD, 19f));
        setLayout(tarjetas);
        setBackground(new Color(220, 220, 220));
        edicion.setLayout(new BorderLayout(10, 10));
        edicion.setBorder(new EmptyBorder(24, 24, 24, 24));
        JPanel sup=new JPanel();
        sup.setBackground(new Color(220, 220, 220));
        sup.setLayout(new BoxLayout(sup, BoxLayout.Y_AXIS));
        sup.add(titulo);
        sup.add(Box.createVerticalStrut(10));
        sup.add(horario);
        sup.add(Box.createVerticalStrut(12));
        sup.add(new JLabel("Especialidad"));
        JPanel filtro=new JPanel();
        filtro.setBackground(new Color(220, 220, 220));
        filtro.setLayout(new BorderLayout(8, 0));
        filtro.add(especialidades);
        sup.add(filtro);
        disponibles.setForeground(new Color(49, 95, 32));
        sup.add(disponibles);
        edicion.add(sup, BorderLayout.NORTH);
        edicion.add(new JScrollPane(lista), BorderLayout.CENTER);
        JPanel inf=new JPanel();
        inf.setBackground(new Color(220, 220, 220));
        inf.setLayout(new BoxLayout(inf, BoxLayout.Y_AXIS));
        cantidad.setForeground(new Color(49, 95, 32));
        inf.add(cantidad);
        inf.add(Box.createVerticalStrut(12));
        JPanel acciones=new JPanel();
        acciones.setBackground(new Color(220, 220, 220));
        acciones.setLayout(new BorderLayout());
        JButton cancelar=new JButton("Cancelar");
        cancelar.setBackground(Color.WHITE);
        cancelar.setForeground(Color.BLACK);
        cancelar.setFocusPainted(false);
        cancelar.setBorder(new EmptyBorder(10, 18, 10, 18));
        cancelar.setOpaque(true);
        JButton guardar=new JButton("Guardar selección");
        guardar.setBackground(new Color(43, 43, 43));
        guardar.setForeground(Color.WHITE);
        guardar.setFocusPainted(false);
        guardar.setBorder(new EmptyBorder(10, 18, 10, 18));
        guardar.setOpaque(true);
        cancelar.addActionListener(e->cancelar());
        guardar.addActionListener(e->guardarSeleccion());
        acciones.add(cancelar, BorderLayout.WEST);
        acciones.add(guardar, BorderLayout.EAST);
        inf.add(acciones);
        edicion.add(inf, BorderLayout.SOUTH);
        cancelacion.setLayout(new BorderLayout(10, 10));
        cancelacion.setBorder(new EmptyBorder(24, 24, 24, 24));
        cancelacion.add(tituloCancelar, BorderLayout.NORTH);
        JPanel caja=new JPanel();
        caja.setBackground(Color.WHITE);
        caja.setBorder(new EmptyBorder(24, 24, 24, 24));
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        JLabel pregunta=new JLabel("¿Salir sin confirmar?");
        pregunta.setFont(pregunta.getFont().deriveFont(Font.BOLD, 19f));
        caja.add(pregunta);
        caja.add(Box.createVerticalStrut(20));
        caja.add(new JLabel("La asignación del evento no quedará confirmada."));
        caja.add(new JLabel("Puedes seguir editando o volver a la lista de eventos."));
        caja.add(Box.createVerticalStrut(30));
        JPanel opciones=new JPanel(new GridLayout(1, 2, 10, 0));
        opciones.setOpaque(false);
        JButton seguir=new JButton("Seguir editando");
        seguir.setBackground(Color.WHITE);
        seguir.setForeground(Color.BLACK);
        seguir.setFocusPainted(false);
        seguir.setBorder(new EmptyBorder(10, 18, 10, 18));
        seguir.setOpaque(true);
        JButton salir=new JButton("Salir sin confirmar");
        salir.setBackground(new Color(43, 43, 43));
        salir.setForeground(Color.WHITE);
        salir.setFocusPainted(false);
        salir.setBorder(new EmptyBorder(10, 18, 10, 18));
        salir.setOpaque(true);
        seguir.addActionListener(e->seguirEditando());
        salir.addActionListener(e->salirSinConfirmar());
        opciones.add(seguir);
        opciones.add(salir);
        caja.add(opciones);
        cancelacion.add(caja);
        cancelacion.add(new JLabel("Salir no cambia las asignaciones ya confirmadas."), BorderLayout.SOUTH);
        add(edicion, "edicion");
        add(cancelacion, "cancelacion");
        especialidades.addActionListener(e-> {
            if(!cargando)seleccionarEspecialidad((String)especialidades.getSelectedItem());
        });
    }

    /**
     * Muestra las especialidades del evento.
     * @param evento evento seleccionado
     * @return true si se cargó
     */
    public boolean mostrarAsignacion(DTOEvento evento) {
        if(evento==null)return false;
        boolean mismo=this.evento!=null&&this.evento.getIdEvento()==evento.getIdEvento();
        this.evento=evento;
        titulo.setText("Folio "+evento.getIdEvento()+" · Seleccionar personal");
        tituloCancelar.setText("Folio "+evento.getIdEvento()+" · Cancelar asignación");
        String anterior=mismo?especialidadActual:null;
        cargando=true;
        especialidades.removeAllItems();
        for(String s:new LinkedHashSet<>(frame.requeridas()))especialidades.addItem(s);
        if(anterior!=null)especialidades.setSelectedItem(anterior);
        cargando=false;
        seleccionarEspecialidad((String)especialidades.getSelectedItem());
        tarjetas.show(this, "edicion");
        return true;
    }

    /**
     * Consulta candidatos por especialidad.
     * @param especialidad especialidad elegida
     * @return true si se consultó
     */
    public boolean seleccionarEspecialidad(String especialidad) {
        if(especialidad==null||evento==null)return false;
        especialidadActual=especialidad;
        personalSeleccionado=new ArrayList<>(frame.seleccionados().stream().filter(p->p.getEspecialidad().equals(especialidad)).toList());
        horario.setText(frame.nombreActividad(especialidad)+" · "+evento.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es-MX")))+" · "+evento.getHoraInicio()+"–"+evento.getHoraFin());
        cantidad.setText("Se necesitan "+Collections.frequency(frame.requeridas(), especialidad)+" personas para "+frame.nombreActividad(especialidad).toLowerCase());
        return mostrarPersonalDisponible(control.consultarPersonalDisponible(evento.getIdEvento(), especialidad));
    }

    /**
     * Presenta los candidatos.
     * @param personal lista disponible
     * @return true si se mostró
     */
    public boolean mostrarPersonalDisponible(List<DTOPersonal> personal) {
        personalDisponible=List.copyOf(personal);
        personalSeleccionado.removeIf(p->personalDisponible.stream().noneMatch(x->x.getIdPersonal()==p.getIdPersonal()));
        lista.removeAll();
        disponibles.setText(personal.size()+" disponibles");
        int maximo=Collections.frequency(frame.requeridas(), especialidadActual);
        for(DTOPersonal p:personal) {
            JCheckBox c=new JCheckBox(p.getNombre(), personalSeleccionado.stream().anyMatch(x->x.getIdPersonal()==p.getIdPersonal()));
            c.setEnabled(c.isSelected() || personalSeleccionado.size()<maximo);
            c.setBackground(Color.WHITE);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            c.setBorder(new EmptyBorder(6, 8, 6, 8));
            c.addActionListener(e-> {
                if(!seleccionarPersonal(p.getIdPersonal())) {
                    c.setSelected(false);
                }
                for(Component componente:lista.getComponents()) {
                    if(componente instanceof JCheckBox casilla) {
                        casilla.setEnabled(casilla.isSelected() || personalSeleccionado.size()<maximo);
                    }
                }
            });
            lista.add(c);
            lista.add(Box.createVerticalStrut(5));
        }
        lista.revalidate();
        lista.repaint();
        return true;
    }

    /**
     * Alterna la selección sin superar la cantidad requerida por especialidad.
     * @param idPersonal identificador
     * @return true si se actualizó; false si no está disponible o se alcanzó el máximo
     */
    public boolean seleccionarPersonal(int idPersonal) {
        if(personalSeleccionado.removeIf(p->p.getIdPersonal()==idPersonal)) {
            return true;
        }
        int maximo=Collections.frequency(frame.requeridas(), especialidadActual);
        if(personalSeleccionado.size()>=maximo) {
            return false;
        }
        DTOPersonal p=personalDisponible.stream().filter(x->x.getIdPersonal()==idPersonal).findFirst().orElse(null);
        if(p==null)return false;
        personalSeleccionado.add(p);
        return true;
    }

    /**
     * Guarda la selección temporal y avanza a la siguiente actividad.
     */
    public void guardarSeleccion() {
        if(especialidadActual==null)return;
        int n=Collections.frequency(frame.requeridas(), especialidadActual);
        if(personalSeleccionado.size()>n) {
            JOptionPane.showMessageDialog(this, "No puedes seleccionar más de "+n+" personas para esta especialidad.", "Límite de personal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(personalSeleccionado.size()<n)mostrarAdvertencia("Personal insuficiente. Se pondrá como pendiente al confirmar.");
        frame.guardarEspecialidad(especialidadActual, personalSeleccionado);
        int i=especialidades.getSelectedIndex();
        if(i+1<especialidades.getItemCount())especialidades.setSelectedIndex(i+1);
        else frame.revisar();
    }

    /**
     * Atiende el botón Cancelar.
     */
    public void cancelar() {
        mostrarConfirmacionCancelacion();
    }

    /**
     * Muestra una advertencia.
     * @param mensaje mensaje
     * @return true al cerrar
     */
    public boolean mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Personal insuficiente", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    /**
     * Atiende el botón Seguir editando.
     */
    public void seguirEditando() {
        tarjetas.show(this, "edicion");
    }

    /**
     * Descarta la edición si se confirma la salida.
     */
    public void salirSinConfirmar() {
        personalSeleccionado.clear();
        personalDisponible=List.of();
        especialidadActual=null;
        evento=null;
        frame.volverEventos();
    }

    /**
     * Muestra la pantalla de cancelación.
     * @return true si se mostró
     */
    public boolean mostrarConfirmacionCancelacion() {
        tarjetas.show(this, "cancelacion");
        return true;
    }
}
