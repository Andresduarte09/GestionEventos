package validaciones;

import java.util.HashSet;
import java.util.List;

/**
 * Valida las entradas del caso de uso Asignar Personal a Evento.
 * @author Andre
 */
public class Validaciones {
    /**
     * Comprueba que se recibió un identificador positivo de evento.
     * @param idEvento identificador del evento seleccionado
     * @return true si el identificador es válido
     */
    public boolean validarIdEvento(int idEvento) {
        return idEvento > 0;
    }

    /**
     * Comprueba que los identificadores de personal sean válidos y únicos.
     * Una selección vacía se permite para el flujo de cobertura pendiente.
     * @param idsPersonal identificadores del personal
     * @return true si la selección tiene identificadores válidos y únicos
     */
    public boolean validarSeleccionPersonal(List<Integer> idsPersonal) {
        return idsPersonal != null && idsPersonal.stream().allMatch(id -> id != null && id > 0) && new HashSet<>(idsPersonal).size() == idsPersonal.size();
    }

    /**
     * Valida el folio de búsqueda como un entero positivo.
     * @param folio texto del folio
     * @return true si el folio es numérico, positivo y cabe en un int
     */
    public boolean validarFolio(String folio) {
        if (folio == null || !folio.matches("[0-9]+")) {
            return false;
        }
        try {
            return Integer.parseInt(folio) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
