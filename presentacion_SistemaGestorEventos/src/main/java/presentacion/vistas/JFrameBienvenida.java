/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import presentacion.control.ControlPresentacion;

public class JFrameBienvenida extends JFrame {

    private static final Color FONDO = new Color(242, 247, 245);
    private static final Color VERDE = new Color(0, 153, 102);
    private static final Color TEXTO = new Color(35, 48, 44);

    private final ControlPresentacion control;

    public JFrameBienvenida(ControlPresentacion control) {
        this.control = control;

        setTitle("Sistema Gestor de Eventos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 760));
        setSize(860, 760);
        setLocationRelativeTo(null);

        construirVista();
    }

    private void construirVista() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(213, 229, 222), 1
                ),
                BorderFactory.createEmptyBorder(32, 38, 24, 38)
        ));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new javax.swing.BoxLayout(
                textos,
                javax.swing.BoxLayout.Y_AXIS
        ));

        JLabel tituloLinea1 = new JLabel(
                "Sistema para",
                SwingConstants.CENTER
        );
        tituloLinea1.setFont(new Font("SansSerif", Font.BOLD, 34));
        tituloLinea1.setForeground(TEXTO);
        tituloLinea1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tituloLinea2 = new JLabel(
                "gestionar eventos",
                SwingConstants.CENTER
        );
        tituloLinea2.setFont(new Font("SansSerif", Font.BOLD, 34));
        tituloLinea2.setForeground(TEXTO);
        tituloLinea2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea descripcion = new JTextArea(
                "Este es un sistema para recibir la solicitud de un evento y procesarla. "
                + "Se ingresan los datos y se determinan los datos de la propuesta  "
                + "para calcular la cotizacion y generar una orden del evento."
        );
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 17));
        descripcion.setForeground(new Color(91, 105, 100));
        descripcion.setOpaque(false);
        descripcion.setEditable(false);
        descripcion.setFocusable(false);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        descripcion.setBorder(BorderFactory.createEmptyBorder());
        descripcion.setAlignmentX(Component.CENTER_ALIGNMENT);
        descripcion.setMaximumSize(new Dimension(500, 90));

        textos.add(tituloLinea1);
        textos.add(Box.createVerticalStrut(2));
        textos.add(tituloLinea2);
        textos.add(Box.createVerticalStrut(24));
        textos.add(descripcion);

        JButton comenzar = new JButton("Comenzar");
        comenzar.setFont(new Font("SansSerif", Font.BOLD, 23));
        comenzar.setForeground(Color.WHITE);
        comenzar.setBackground(VERDE);
        comenzar.setFocusPainted(false);
        comenzar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        comenzar.setPreferredSize(new Dimension(280, 76));
        comenzar.setBorder(BorderFactory.createEmptyBorder(16, 30, 16, 30));
        comenzar.addActionListener(e -> {
            dispose();
            control.iniciarSesion();
        });

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        centro.add(textos, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 34, 0);
        centro.add(descripcion, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        centro.add(comenzar, gbc);

        JButton modificar = new JButton("Modificar evento");
        modificar.setFont(new Font("SansSerif", Font.BOLD, 15));
        modificar.setForeground(new Color(0, 94, 72));
        modificar.setBackground(new Color(226, 242, 236));
        modificar.setFocusPainted(false);
        modificar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        modificar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(176, 215, 200)
                ),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        modificar.addActionListener(e -> {
            dispose();
            control.iniciarConsultaEventosConfirmados();
        });
        
        /*
        * CU-03 AsignarPersonalEvento
        */
        
        JButton btnAsignarPersonal = new JButton("Asignar personal");
        btnAsignarPersonal.setFont(modificar.getFont());
        btnAsignarPersonal.setForeground(modificar.getForeground());
        btnAsignarPersonal.setBackground(modificar.getBackground());
        btnAsignarPersonal.setBorder(modificar.getBorder());
        btnAsignarPersonal.setFocusPainted(false);
        btnAsignarPersonal.setCursor(modificar.getCursor());
        btnAsignarPersonal.addActionListener(e -> control.iniciarAsignarPersonal(this));
        JButton consultarEspacios = new JButton("Consultar espacios");
        consultarEspacios.setFont(modificar.getFont());
        consultarEspacios.setForeground(modificar.getForeground());
        consultarEspacios.setBackground(modificar.getBackground());
        consultarEspacios.setFocusPainted(false);
        consultarEspacios.setCursor(modificar.getCursor());
        consultarEspacios.setBorder(modificar.getBorder());
        consultarEspacios.addActionListener(e -> control.iniciarConsultaEspacios(this));

        /**
         * Inicia el flujo CU-06 para registrar la ejecución y cerrar un evento.
         */
        JButton btnCerrarEvento = new JButton("Cerrar evento");
        btnCerrarEvento.setName("btnCerrarEvento");
        btnCerrarEvento.setFont(modificar.getFont());
        btnCerrarEvento.setForeground(modificar.getForeground());
        btnCerrarEvento.setBackground(modificar.getBackground());
        btnCerrarEvento.setFocusPainted(false);
        btnCerrarEvento.setCursor(modificar.getCursor());
        btnCerrarEvento.setBorder(modificar.getBorder());
        btnCerrarEvento.addActionListener(e
                -> control.abrirSeleccion(this));

        
        /**
         * Caso de uso Gestionar Locales de evento
         */
        JButton btnGestorionarLocal = new JButton("Gestión Locales");
        btnGestorionarLocal.setFont(modificar.getFont());
        btnGestorionarLocal.setForeground(modificar.getForeground());
        btnGestorionarLocal.setBackground(modificar.getBackground());
        btnGestorionarLocal.setFocusPainted(false);
        btnGestorionarLocal.setCursor(modificar.getCursor());
        btnGestorionarLocal.setBorder(modificar.getBorder());
        btnGestorionarLocal.addActionListener(e 
                -> control.iniciarGestionLocales(this));
        
        JPanel barraInferior = new JPanel(new java.awt.GridLayout(0, 3, 10, 10));
        barraInferior.setOpaque(false);
        barraInferior.add(modificar);
        barraInferior.add(consultarEspacios);
        barraInferior.add(btnCerrarEvento);
        barraInferior.add(btnGestorionarLocal);
        barraInferior.add(btnAsignarPersonal);
        tarjeta.add(centro, BorderLayout.CENTER);
        tarjeta.add(barraInferior, BorderLayout.SOUTH);
        raiz.add(tarjeta, BorderLayout.CENTER);
        setContentPane(raiz);
    }
}