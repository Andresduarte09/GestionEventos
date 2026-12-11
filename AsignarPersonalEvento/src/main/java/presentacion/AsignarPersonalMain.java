package presentacion;

import javax.swing.SwingUtilities;
import control.controlPresentacion;
import vistas.JFrameAsignarPersonal;

/**
 * Punto de entrada del CU-03.
 *
 * @author Andre
 */
public class AsignarPersonalMain {

    /**
     * Inicia la aplicación en el hilo de eventos Swing.
     *
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            controlPresentacion control = new controlPresentacion();
            JFrameAsignarPersonal frame = new JFrameAsignarPersonal(control);
            frame.setVisible(true);
        });
    }
}