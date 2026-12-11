package vistas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;
import control.controlPresentacion;
import objetosDTO.*;

/**
 * Ventana única con barra lateral y paneles intercambiables.
 * @author Andre
 */
public class JFrameAsignarPersonal extends JFrame {
    private final controlPresentacion control;
    private final CardLayout tarjetas=new CardLayout();
    private final JPanel contenido=new JPanel(tarjetas);
    private final Map<String, JButton> botones=new LinkedHashMap<>();
    private final PanelSeleccionarEvento seleccion;
    private final PanelAsignarPersonalActividad personal;
    private final PanelRevisarCobertura resumen;
    private final PanelConfirmarAsignacion resultado;
    private DTOEvento evento;
    private List<DTOPersonal> seleccionados=new ArrayList<>();
    private List<String> requeridas=List.of();

    /**
     * Crea el contenedor de las pantallas.
     * @param control controlador de presentación
     */
    public JFrameAsignarPersonal(controlPresentacion control) {
        super("Eventos · Asignar personal");
        this.control=control;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 550);
        setMinimumSize(new Dimension(760, 460));
        setLocationRelativeTo(null);
        JPanel lateral=new JPanel();
        lateral.setBackground(Color.BLACK);
        lateral.setPreferredSize(new Dimension(155, 0));
        lateral.setBorder(new EmptyBorder(20, 12, 20, 12));
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        JLabel marca=new JLabel("EVENTOS");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 16f));
        lateral.add(marca);
        lateral.add(Box.createVerticalStrut(28));
        for(String s:List.of("Eventos", "Personal", "Resumen")) {
            JButton b=new JButton(s);
            b.setBackground(new Color(43, 43, 43));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setBorder(new EmptyBorder(10, 18, 10, 18));
            b.setOpaque(true);
            b.setMaximumSize(new Dimension(145, 40));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.addActionListener(e->seleccionarOpcionLateral(s));
            botones.put(s, b);
            lateral.add(b);
            lateral.add(Box.createVerticalStrut(16));
        }
        
        lateral.add(Box.createVerticalGlue());

        JButton btnVolverMenu = new JButton("Volver al menú");

        btnVolverMenu.setBackground(new Color(43, 43, 43));
        btnVolverMenu.setForeground(Color.WHITE);
        btnVolverMenu.setFocusPainted(false);
        btnVolverMenu.setBorder(new EmptyBorder(10, 18, 10, 18));
        btnVolverMenu.setOpaque(true);
        btnVolverMenu.setMaximumSize(new Dimension(145, 40));
        btnVolverMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnVolverMenu.addActionListener(e -> dispose());

        lateral.add(btnVolverMenu);
        seleccion=new PanelSeleccionarEvento(control, this);
        personal=new PanelAsignarPersonalActividad(control, this);
        resumen=new PanelRevisarCobertura(control, this);
        resultado=new PanelConfirmarAsignacion(control, this);
        contenido.add(seleccion, "Eventos");
        contenido.add(personal, "Personal");
        contenido.add(resumen, "Resumen");
        contenido.add(resultado, "Resultado");
        add(lateral, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
        volverEventos();
    }

    /**
     * Muestra una tarjeta existente.
     * @param nombrePanel nombre de tarjeta
     * @return true si se mostró
     */
    public boolean mostrarPanel(String nombrePanel) {
        if(!List.of("Eventos", "Personal", "Resumen", "Resultado").contains(nombrePanel))return false;
        tarjetas.show(contenido, nombrePanel);
        return resaltarOpcionLateral(nombrePanel.equals("Resultado")?"Resumen":nombrePanel);
    }

    /**
     * Resalta la opción activa.
     * @param opcion opción lateral
     * @return true si existe
     */
    public boolean resaltarOpcionLateral(String opcion) {
        if(!botones.containsKey(opcion))return false;
        botones.forEach((n, b)-> {
            b.setBackground(n.equals(opcion)?Color.WHITE:new Color(43, 43, 43));
            b.setForeground(n.equals(opcion)?Color.BLACK:Color.WHITE);
            b.setEnabled(n.equals("Eventos")||evento!=null);
        });
        return true;
    }

    /**
     * Atiende el botón lateral.
     * @param opcion opción pulsada
     */
    public void seleccionarOpcionLateral(String opcion) {
        switch(opcion) {
            case "Eventos" -> {
                if(evento==null)volverEventos();
                else {
                    personal.mostrarConfirmacionCancelacion();
                    mostrarPanel("Personal");
                }
            }
            case "Personal" -> {
                if(evento!=null) {
                    personal.mostrarAsignacion(evento);
                    mostrarPanel("Personal");
                }
            }
            case "Resumen" -> {
                if(evento!=null)revisar();
            }
            default -> {
            }
        }
    }
    boolean abrir(DTOEvento e) {
        if(e==null || "Completo".equalsIgnoreCase(e.getEstado()))return false;
        evento=e;
        seleccionados=new ArrayList<>();
        requeridas=control.consultarEspecialidadesRequeridas(e.getIdEvento());
        personal.mostrarAsignacion(e);
        return mostrarPanel("Personal");
    }
    boolean revisar() {
        if(evento==null)return false;
        List<DTOAsignacionPersonal> a=seleccionados.stream().map(p->new DTOAsignacionPersonal(0, evento.getIdEvento(), p.getIdPersonal(), p.getEspecialidad())).toList();
        resumen.mostrarResumen(evento, a);
        return mostrarPanel("Resumen");
    }
    boolean confirmar() {
        try {
            List<DTOAsignacionPersonal> guardadas=control.guardarAsignacion(evento.getIdEvento(), seleccionados);
            resultado.mostrarResultado(guardadas);
            evento=null;
            return mostrarPanel("Resultado");
        } catch(IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    boolean volverEventos() {
        evento=null;
        seleccionados.clear();
        requeridas=List.of();
        seleccion.mostrarEventos(control.consultarEventos());
        return mostrarPanel("Eventos");
    }
    List<String> requeridas() {
        return requeridas;
    }
    List<DTOPersonal> seleccionados() {
        return List.copyOf(seleccionados);
    }
    boolean guardarEspecialidad(String especialidad, List<DTOPersonal> lista) {
        seleccionados.removeIf(p->p.getEspecialidad().equals(especialidad));
        seleccionados.addAll(lista);
        return true;
    }
    String nombrePersonal(int id) {
        return seleccionados.stream().filter(p->p.getIdPersonal()==id).map(DTOPersonal::getNombre).findFirst().orElse("Personal "+id);
    }
    DTOEvento evento() {
        return evento;
    }
    /**
     * Obtiene el nombre breve de la actividad que se muestra en los paneles.
     * @param especialidad especialidad del personal
     * @return nombre de la actividad
     */
    String nombreActividad(String especialidad) {
        String texto=especialidad.toLowerCase(Locale.ROOT);
        if (texto.contains("montaje")) return "Montaje";
        if (texto.contains("audio")) return "Audio";
        if (texto.contains("iluminación")) return "Iluminación";
        if (texto.contains("logística")) return "Logística";
        return especialidad;
    }

}
