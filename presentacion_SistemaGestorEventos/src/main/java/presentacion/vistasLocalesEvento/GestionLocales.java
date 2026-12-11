/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.vistasLocalesEvento;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 *
 * @author Ale
 */
public class GestionLocales extends JFrame{
    
     // ---------------------- Colores y fuentes ----------------------
    static final Color GRIS_FONDO = new Color(217, 217, 217);
    static final Color GRIS_CAMPO = new Color(232, 230, 230);
    static final Color ROSA_PANEL = new Color(255, 242, 242);
    static final Color NEGRO_BOTON = new Color(40, 40, 40);
    static final Color SELECCION = new Color(120, 120, 120);
    static final Font TITULO = new Font("SansSerif", Font.PLAIN, 24);
    static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 12);
    static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 12);

    static final String[] TIPOS = {"Salón", "Jardín", "Terraza"};

    // ---------------------- Modelo ----------------------
    static class Local {

        String nombre, tipo, condicionesAcceso, distribucion, restricciones;
        String dimensiones, imagen, necesidadesDetectadas;
        double precio;
        int capacidad;
        boolean tieneReservas;

        Local(String nombre, String tipo, double precio, String condicionesAcceso,
                String distribucion, String restricciones, String dimensiones,
                int capacidad, boolean tieneReservas) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.precio = precio;
            this.condicionesAcceso = condicionesAcceso;
            this.distribucion = distribucion;
            this.restricciones = restricciones;
            this.dimensiones = dimensiones;
            this.capacidad = capacidad;
            this.tieneReservas = tieneReservas;
            this.imagen = "";
            this.necesidadesDetectadas = "";
        }
    }

    // ---------------------- Estado ----------------------
    private final List<Local> locales = new ArrayList<>();
    private Local seleccionado = null;
    private String filtroTexto = "";
    private String filtroTipo = "Todos";
    private JPanel listaPanel;

    public GestionLocales() {
        super("Locales");
        cargarDatosDeEjemplo();
        construirPantallaPrincipal();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    private void cargarDatosDeEjemplo() {
        locales.add(new Local("Salón Los Angeles", "Salón de eventos", 15000,
                "Acceso por entrada principal", "Escenario y pista", "No fumar", "30m x 20m", 200, false));
        locales.add(new Local("Salón La Joya", "Salón de eventos", 18000,
                "Acceso por entrada principal", "Escenario y pista", "No fumar", "35m x 30m", 250, true));
        locales.add(new Local("Jardín de eventos La Colibrí", "Jardín", 22000,
                "Acceso por portón lateral; piso de pasto", "Área de mesas y pista al aire libre",
                "Música permitida hasta las 23:00", "40m x 25m", 350, false));
    }
    
    

    // ---------------------- Pantalla principal ----------------------
    private void construirPantallaPrincipal() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(GRIS_FONDO);
        raiz.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Encabezado: título + botones de acción
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("LOCALES");
        titulo.setFont(TITULO);
        encabezado.add(titulo, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(botonAccion("Filtrar", "Filtrar locales", e -> accionFiltrar()));
        acciones.add(botonAccion("Editar", "Editar local seleccionado", e -> accionEditar()));
        acciones.add(botonAccion("Eliminar", "Eliminar local seleccionado", e -> accionEliminar()));
        acciones.add(botonAccion("+", "Registrar nuevo local", e -> accionAgregar()));
        encabezado.add(acciones, BorderLayout.EAST);
        encabezado.setBorder(new EmptyBorder(0, 0, 12, 0));
        raiz.add(encabezado, BorderLayout.NORTH);

        // Lista de locales (panel rosa con tarjetas grises)
        listaPanel = new JPanel();
        listaPanel.setLayout(new BoxLayout(listaPanel, BoxLayout.Y_AXIS));
        listaPanel.setBackground(ROSA_PANEL);
        listaPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JScrollPane scroll = new JScrollPane(listaPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(scroll, BorderLayout.CENTER);
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnCancelar.setBackground(Color.GRAY);
        btnCancelar.setForeground(Color.DARK_GRAY);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JPanel acciones2 = new JPanel(new BorderLayout());
        acciones2.setOpaque(false);
        acciones2.add(btnCancelar, BorderLayout.WEST);
        btnCancelar.addActionListener(e -> dispose());
        addWindowListener(new java.awt.event.WindowAdapter() {
        } );
        raiz.add(acciones2, BorderLayout.SOUTH);
        setContentPane(raiz);
        refrescarLista();
    }

    private JButton botonAccion(String texto, String tooltip, ActionListener al) {
        JButton b = new JButton(texto);
        b.setToolTipText(tooltip);
        b.setFocusPainted(false);
        b.addActionListener(al);
        return b;
    }

    private void refrescarLista() {
        listaPanel.removeAll();
        for (Local l : locales) {
            if (!cumpleFiltro(l)) {
                continue;
            }
            listaPanel.add(crearTarjeta(l));
            listaPanel.add(Box.createVerticalStrut(10));
        }
        listaPanel.revalidate();
        listaPanel.repaint();
    }

    private boolean cumpleFiltro(Local l) {
        boolean texto = filtroTexto.isEmpty()
                || l.nombre.toLowerCase().contains(filtroTexto.toLowerCase());
        boolean tipo = filtroTipo.equals("Todos") || l.tipo.equals(filtroTipo);
        return texto && tipo;
    }

    private JPanel crearTarjeta(Local l) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 4));
        tarjeta.setBackground(GRIS_FONDO);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        actualizarBordeTarjeta(tarjeta, l == seleccionado);

        JLabel nombre = new JLabel(l.nombre);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 14));
        tarjeta.add(nombre, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 3, 15, 0));
        columnas.setOpaque(false);
        columnas.add(columna(
                campo("Tipo de local", l.tipo),
                campo("Dimensión", l.dimensiones)));
        columnas.add(columna(
                campo("Capacidad", String.valueOf(l.capacidad)),
                campo("Condiciones de acceso", l.condicionesAcceso)));
        columnas.add(columna(
                campo("Restricciones", l.restricciones),
                campo("Distribución", l.distribucion)));
        tarjeta.add(columnas, BorderLayout.CENTER);

        MouseAdapter seleccionar = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionado = (seleccionado == l) ? null : l;
                refrescarLista();
            }
        };
        instalarClick(tarjeta, seleccionar);
        return tarjeta;
    }

    private void instalarClick(Component c, MouseListener ml) {
        c.addMouseListener(ml);
        if (c instanceof Container) {
            for (Component hijo : ((Container) c).getComponents()) {
                instalarClick(hijo, ml);
            }
        }
    }

    private void actualizarBordeTarjeta(JPanel tarjeta, boolean activa) {
        Border interno = new EmptyBorder(8, 10, 8, 10);
        Border externo = activa
                ? new LineBorder(SELECCION, 2)
                : new LineBorder(GRIS_FONDO, 2);
        tarjeta.setBorder(new CompoundBorder(externo, interno));
    }

    private JPanel columna(JComponent... hijos) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (JComponent h : hijos) {
            p.add(h);
        }
        return p;
    }

    private JPanel campo(String titulo, String valor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo);
        t.setFont(NEGRITA);
        JLabel v = new JLabel(valor == null || valor.isEmpty() ? "-" : valor);
        v.setFont(NORMAL);
        p.add(t);
        p.add(v);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    // ---------------------- Acciones de la pantalla principal ----------------------
    private void accionFiltrar() {
        JTextField txt = new JTextField(filtroTexto, 18);
        JComboBox<String> cmb = new JComboBox<>();
        cmb.addItem("Todos");
        for (String t : TIPOS) {
            cmb.addItem(t);
        }
        cmb.setSelectedItem(filtroTipo);

        JPanel p = new JPanel(new GridLayout(4, 1, 0, 4));
        p.add(new JLabel("Nombre del local:"));
        p.add(txt);
        p.add(new JLabel("Tipo de local:"));
        p.add(cmb);

        int r = JOptionPane.showConfirmDialog(this, p, "Filtrar locales",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            filtroTexto = txt.getText().trim();
            filtroTipo = (String) cmb.getSelectedItem();
            refrescarLista();
        }
    }

    private void accionAgregar() {
        FormularioLocal f = new FormularioLocal(this, null, locales);
        f.setVisible(true);
        if (f.guardado) {
            refrescarLista();
        }
    }

    private void accionEditar() {
        if (!hayLocalSeleccionado()) {
            return;
        }
        if (seleccionado.tieneReservas) {
            mensajeError(this, "No se puede borrar o editar un local con reservas");
            return;
        }
        FormularioLocal f = new FormularioLocal(this, seleccionado, locales);
        f.setVisible(true);
        if (f.guardado) {
            refrescarLista();
        }
    }

    private void accionEliminar() {
        if (!hayLocalSeleccionado()) {
            return;
        }
        if (seleccionado.tieneReservas) {
            mensajeError(this, "No se puede borrar o editar un local con reservas");
            return;
        }
        int r = JOptionPane.showOptionDialog(this,
                "Esta seguro de eliminar el local seleccionado",
                "¡Advertencia!", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, new Object[]{"Aceptar", "cancelar"}, "cancelar");
        if (r == 0) {
            locales.remove(seleccionado);
            seleccionado = null;
            refrescarLista();
            mensajeExito(this, "El Local se ha eliminado correctamente");
        }
    }

    private boolean hayLocalSeleccionado() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un local de la lista.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    // ---------------------- Mensajes ----------------------
    static void mensajeExito(Component padre, String texto) {
        JOptionPane.showOptionDialog(padre, texto, "¡Exito!", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, new Object[]{"Aceptar"}, "Aceptar");
    }

    static void mensajeError(Component padre, String texto) {
        JOptionPane.showOptionDialog(padre, texto, "¡Error!", JOptionPane.DEFAULT_OPTION,
                JOptionPane.ERROR_MESSAGE, null, new Object[]{"Aceptar"}, "Aceptar");
    }

    // ---------------------- Formulario Registrar ----------------------
    static class FormularioLocal extends JDialog {

        boolean guardado = false;

        private final Local original;         
        private final List<Local> todos;

        private final JTextField txtNombre = new JTextField();
        private final JComboBox<String> cmbTipo = new JComboBox<>(TIPOS);
        private final JTextField txtPrecio = new JTextField();
        private final JTextArea areaAcceso = new JTextArea(3, 20);
        private final JTextArea areaDistribucion = new JTextArea(3, 20);
        private final JTextArea areaRestricciones = new JTextArea(3, 20);
        private final JTextField txtDimensiones = new JTextField();
        private final JTextField txtCapacidad = new JTextField();
        private final JTextArea areaNecesidades = new JTextArea(4, 20);
        private final JLabel lblImagen = new JLabel("Arrastrar o agregar imagen", SwingConstants.CENTER);
        private String rutaImagen = "";

        FormularioLocal(JFrame padre, Local local, List<Local> todos) {
            super(padre, true);
            this.original = local;
            this.todos = todos;
            boolean editando = local != null;
            setTitle(editando ? "Editar Local" : "Registrar Local");

            JPanel raiz = new JPanel(new BorderLayout());
            raiz.setBackground(GRIS_FONDO);
            raiz.setBorder(new EmptyBorder(15, 20, 15, 20));

            JLabel titulo = new JLabel(editando ? "Editar Local" : "REGISTRAR LOCAL");
            titulo.setFont(TITULO);
            titulo.setBorder(new EmptyBorder(0, 0, 10, 0));
            raiz.add(titulo, BorderLayout.NORTH);

            // Panel rosa con dos columnas
            JPanel formulario = new JPanel(new GridLayout(1, 2, 20, 0));
            formulario.setBackground(ROSA_PANEL);
            formulario.setBorder(new EmptyBorder(12, 15, 12, 15));
            formulario.add(construirColumnaIzquierda());
            formulario.add(construirColumnaDerecha());
            raiz.add(formulario, BorderLayout.CENTER);

            // Botones Cancelar / Registrar (o Guardar)
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            botones.setOpaque(false);
            botones.setBorder(new EmptyBorder(10, 0, 0, 0));
            JButton btnCancelar = botonOscuro("Cancelar");
            JButton btnOk = botonOscuro(editando ? "Guardar" : "Registrar");
            btnCancelar.addActionListener(e -> dispose());
            btnOk.addActionListener(e -> guardar());
            botones.add(btnCancelar);
            botones.add(btnOk);
            raiz.add(botones, BorderLayout.SOUTH);

            setContentPane(raiz);
            if (editando) {
                cargarDatos(local);
            }
            pack();
            setSize(Math.max(getWidth(), 760), Math.max(getHeight(), 640));
            setLocationRelativeTo(padre);
        }

        private JPanel construirColumnaIzquierda() {
            JPanel p = columnaVertical();
            estilizarCampo(txtNombre);
            cmbTipo.setSelectedIndex(-1);
            estilizarCampo(txtPrecio);
            p.add(seccion("Nombre", txtNombre));
            p.add(seccion("Tipo de local", cmbTipo));
            p.add(seccion("Precio", txtPrecio));
            p.add(seccion("Condiciones de acceso", scrollArea(areaAcceso)));
            p.add(seccion("Distribuciones de espacios", scrollArea(areaDistribucion)));
            p.add(seccion("Restricciones del local", scrollArea(areaRestricciones)));
            return p;
        }

        private JPanel construirColumnaDerecha() {
            JPanel p = columnaVertical();
            estilizarCampo(txtDimensiones);
            estilizarCampo(txtCapacidad);
            p.add(seccion("Dimensiones del lugar", txtDimensiones));
            p.add(seccion("Capacidad", txtCapacidad));
            p.add(seccion("Imagen", construirZonaImagen()));
            p.add(seccion("NecesidadesDetectadas", scrollArea(areaNecesidades)));
            return p;
        }

        private JPanel construirZonaImagen() {
            JPanel zona = new JPanel(new BorderLayout(0, 6));
            zona.setBackground(GRIS_FONDO);
            zona.setBorder(new EmptyBorder(10, 10, 10, 10));
            zona.setPreferredSize(new Dimension(200, 130));
            lblImagen.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblImagen.setHorizontalTextPosition(SwingConstants.CENTER);
            lblImagen.setVerticalTextPosition(SwingConstants.BOTTOM);
            zona.add(lblImagen, BorderLayout.CENTER);

            JButton agregar = botonOscuro("Agregar");
            agregar.addActionListener(e -> elegirImagen());
            JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER));
            sur.setOpaque(false);
            sur.add(agregar);
            zona.add(sur, BorderLayout.SOUTH);

            // Soporte para arrastrar y soltar archivos
            zona.setTransferHandler(new TransferHandler() {
                @Override
                public boolean canImport(TransferSupport s) {
                    return s.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
                }

                @Override
                @SuppressWarnings("unchecked")
                public boolean importData(TransferSupport s) {
                    try {
                        List<File> archivos = (List<File>) s.getTransferable()
                                .getTransferData(DataFlavor.javaFileListFlavor);
                        if (!archivos.isEmpty()) {
                            establecerImagen(archivos.get(0));
                        }
                        return true;
                    } catch (Exception ex) {
                        return false;
                    }
                }
            });
            return zona;
        }

        private void elegirImagen() {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Imágenes (png, jpg, jpeg, gif)", "png", "jpg", "jpeg", "gif"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                establecerImagen(fc.getSelectedFile());
            }
        }

        private void establecerImagen(File archivo) {
            ImageIcon icono = new ImageIcon(archivo.getAbsolutePath());
            if (icono.getIconWidth() <= 0) {
                mensajeError(this, "El archivo seleccionado no es una imagen válida");
                return;
            }
            rutaImagen = archivo.getAbsolutePath();
            Image esc = icono.getImage().getScaledInstance(-1, 70, Image.SCALE_SMOOTH);
            lblImagen.setIcon(new ImageIcon(esc));
            lblImagen.setText(archivo.getName());
        }

        private void cargarDatos(Local l) {
            txtNombre.setText(l.nombre);
            cmbTipo.setSelectedItem(l.tipo);
            txtPrecio.setText(String.valueOf(l.precio));
            areaAcceso.setText(l.condicionesAcceso);
            areaDistribucion.setText(l.distribucion);
            areaRestricciones.setText(l.restricciones);
            txtDimensiones.setText(l.dimensiones);
            txtCapacidad.setText(String.valueOf(l.capacidad));
            areaNecesidades.setText(l.necesidadesDetectadas);
            if (l.imagen != null && !l.imagen.isEmpty()) {
                File f = new File(l.imagen);
                if (f.exists()) {
                    establecerImagen(f);
                }
            }
        }

        // ---------- Guardar / validar ----------
        private void guardar() {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty() || cmbTipo.getSelectedItem() == null
                    || txtPrecio.getText().trim().isEmpty()
                    || txtDimensiones.getText().trim().isEmpty()
                    || txtCapacidad.getText().trim().isEmpty()) {
                mensajeError(this, "Complete todos los campos obligatorios");
                return;
            }

            double precio;
            int capacidad;
            try {
                precio = Double.parseDouble(txtPrecio.getText().trim());
                capacidad = Integer.parseInt(txtCapacidad.getText().trim());
                if (precio < 0 || capacidad <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                mensajeError(this, "Precio y capacidad deben ser valores numéricos válidos");
                return;
            }

            // El local ya existe (mismo nombre)
            for (Local l : todos) {
                if (l != original && l.nombre.equalsIgnoreCase(nombre)) {
                    mensajeError(this, "El local ya existe");
                    return;
                }
            }

            if (original == null) {
                Local nuevo = new Local(nombre, (String) cmbTipo.getSelectedItem(), precio,
                        areaAcceso.getText().trim(), areaDistribucion.getText().trim(),
                        areaRestricciones.getText().trim(), txtDimensiones.getText().trim(),
                        capacidad, false);
                nuevo.imagen = rutaImagen;
                nuevo.necesidadesDetectadas = areaNecesidades.getText().trim();
                todos.add(nuevo);
                guardado = true;
                mensajeExito(this, "El local se agrego correctamente");
            } else {
                original.nombre = nombre;
                original.tipo = (String) cmbTipo.getSelectedItem();
                original.precio = precio;
                original.condicionesAcceso = areaAcceso.getText().trim();
                original.distribucion = areaDistribucion.getText().trim();
                original.restricciones = areaRestricciones.getText().trim();
                original.dimensiones = txtDimensiones.getText().trim();
                original.capacidad = capacidad;
                original.imagen = rutaImagen;
                original.necesidadesDetectadas = areaNecesidades.getText().trim();
                guardado = true;
                mensajeExito(this, "El local se ha modificado correctamente.");
            }
            dispose();
        }

        // ---------- Utilidades de interfaz ----------
        private JPanel columnaVertical() {
            JPanel p = new JPanel();
            p.setOpaque(false);
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            return p;
        }

        private JPanel seccion(String titulo, JComponent contenido) {
            JPanel p = new JPanel(new BorderLayout(0, 2));
            p.setOpaque(false);
            JLabel l = new JLabel(titulo);
            l.setFont(NEGRITA);
            p.add(l, BorderLayout.NORTH);
            p.add(contenido, BorderLayout.CENTER);
            p.setBorder(new EmptyBorder(0, 0, 8, 0));
            p.setAlignmentX(Component.LEFT_ALIGNMENT);
            return p;
        }

        private void estilizarCampo(JTextField t) {
            t.setBackground(GRIS_CAMPO);
            t.setBorder(new EmptyBorder(5, 6, 5, 6));
        }

        private JScrollPane scrollArea(JTextArea a) {
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setBackground(GRIS_CAMPO);
            JScrollPane sp = new JScrollPane(a);
            sp.setBorder(BorderFactory.createEmptyBorder());
            return sp;
        }
    }

    static JButton botonOscuro(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(NEGRO_BOTON);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(6, 16, 6, 16));
        return b;
    }
    
    
    

    // ====================== Main ======================
    public static void main(String[] args) {
        try {
            // Look and feel multiplataforma para que se vean los colores de los botones
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
        }
        SwingUtilities.invokeLater(() -> new GestionLocales().setVisible(true));
    }
    
}
