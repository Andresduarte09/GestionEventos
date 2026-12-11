/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion.utilidades;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import java.time.LocalDate;

/**
 *
 * @author Andres
 */
public class DatePickerFactory {
   
    private DatePickerFactory() {
    }

    public static DatePicker crearDatePicker(LocalDate fechaMinima) {
        DatePickerSettings settings = new DatePickerSettings();

        DatePicker datePicker = new DatePicker(settings);
        settings.setDateRangeLimits(fechaMinima, null);

        return datePicker;
    }
}
