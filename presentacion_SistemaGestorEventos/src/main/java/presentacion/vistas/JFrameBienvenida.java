/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
        setMinimumSize(new Dimension(760, 680));
        setSize(760, 680);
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

        JLabel titulo = new JLabel(
                "<html><div style='text-align:center'>"
                + "Sistema para<br>gestionar eventos"
                + "</div></html>",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(TEXTO);

        JLabel descripcion = new JLabel(
                "<html><div style='text-align:center; width:500px;'>"
                + "Organiza solicitudes, recursos y propuestas para eventos. "
                + "Inicia el registro de un evento o consulta eventos "
                + "confirmados para revisar cuáles se pueden modificar."
                + "</div></html>",
                SwingConstants.CENTER
        );
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 17));
        descripcion.setForeground(new Color(91, 105, 100));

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
        gbc.insets = new Insets(0, 0, 26, 0);
        centro.add(titulo, gbc);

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

        JPanel barraInferior = new JPanel(new BorderLayout());
        barraInferior.setOpaque(false);
        barraInferior.add(modificar, BorderLayout.WEST);

        tarjeta.add(centro, BorderLayout.CENTER);
        tarjeta.add(barraInferior, BorderLayout.SOUTH);
        raiz.add(tarjeta, BorderLayout.CENTER);

        setContentPane(raiz);
    }
}