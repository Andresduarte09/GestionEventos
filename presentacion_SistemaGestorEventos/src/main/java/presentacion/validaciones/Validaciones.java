/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.validaciones;

import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JTextField;

/**
 *
 * @author Andre
 */
public class Validaciones {
    
    public Validaciones(){
        
    }
    
    public static boolean soloNumeros(JTextField txt) {
        String texto = txt.getText().trim();
        
        if (texto.isEmpty())            
            return false;  
        
        for (int i = 0; i < texto.length(); i++){
            if(!Character.isDigit(texto.charAt(i))) return false;  
        }
        
        return true;  
    }

    public static boolean soloLetras(JTextField txt) {
        String texto = txt.getText().trim();
        
        if (texto.isEmpty()) 
            return false; 
        
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isLetter(texto.charAt(i)) && texto.charAt(i) != ' ') return false;
        }
        
        return true;
    }
    
    public static boolean telefonoValido(String telefono) {
       if (telefono == null) 
           return false;
       String limpio = telefono.trim();
       if (limpio.length() != 10) 
           return false;
       for (int i = 0; i < limpio.length(); i++) {
           if (!Character.isDigit(limpio.charAt(i))) 
               return false;
       }
       return true;
   }
    
    
    public static boolean correoValido(String correo) {
        if (correo == null) 
            return false;
        return correo.trim().matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
    
    public static boolean fechaValida(LocalDate fecha) {
        return fecha != null && !fecha.isBefore(java.time.LocalDate.now());
    }

    public static boolean horaValida(LocalTime hora) {
        return hora != null;
    }

    public static boolean esEnteroPositivo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        try {
            return Integer.parseInt(texto.trim()) > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
    //parecido al de arriba pero este admite 0
    public static boolean noEsNegativo(String texto) {
       if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        try {
            return Integer.parseInt(texto.trim()) >= 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
    public static String validarDatosEvento(String tipoEvento, String ubicacion, LocalDate fecha, LocalTime hora,
            String asistentesTexto){
        if (!textoValido(tipoEvento)) {
            return "Selecciona un tipo de evento.";
        }

        if (!textoValido(ubicacion)) {
            return "Selecciona una ubicación.";
        }

        if (!fechaValida(fecha)) {
            return "La fecha no es valida";
        }

        if (!horaValida(hora)) {
            return "Selecciona un horario.";
        }

        if (!esEnteroPositivo(asistentesTexto)) {
            return "El número de asistentes debe ser un entero positivo.";
        }

        return null;
    }

}