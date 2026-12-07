/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package presentacion.control;

import javax.swing.SwingUtilities;
import presentacion.vistas.JFrameBienvenida;

public class SistemaGestorEventos {

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> {
                ControlPresentacion control = new ControlPresentacion();
                new JFrameBienvenida(control).setVisible(true);
        });
    }
}