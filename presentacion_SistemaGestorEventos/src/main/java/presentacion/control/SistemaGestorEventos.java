/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package presentacion.control;

import negocioPropuesta.fachada.FachadaPropuesta;
import negocioPropuesta.interfaces.ISubsistemaPropuesta;

public class SistemaGestorEventos {

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {

            ControlPresentacion control = new ControlPresentacion();


            control.iniciarSesion();
        });
    }
}