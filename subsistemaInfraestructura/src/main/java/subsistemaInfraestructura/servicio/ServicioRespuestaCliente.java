package subsistemaInfraestructura.servicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import subsistemaInfraestructura.dto.DTORespuestaCliente;

/**
 * Simula la respuesta de un cliente externo.
 * La clase queda en Infraestructura para que Presentacion no genere decisiones.
 */
public class ServicioRespuestaCliente {

    public DTORespuestaCliente generarRespuesta(List<String> conceptosCotizados) {
        List<String> conceptos = conceptosCotizados == null
                ? new ArrayList<>() : new ArrayList<>(conceptosCotizados);

        List<String> decisiones = new ArrayList<>();
        decisiones.add("Aceptación total");
        if (conceptos.size() > 1) {
            decisiones.add("Aceptación parcial");
        }
        decisiones.add("Solicitud de modificacion");
        decisiones.add("Negación total");

        String decision = decisiones.get(ThreadLocalRandom.current().nextInt(decisiones.size()));
        List<String> autorizados = new ArrayList<>();
        String mensaje;

        switch (decision) {
            case "Aceptación total" -> {
                autorizados.addAll(conceptos);
                mensaje = "El cliente acepta todos los conceptos de la cotización.";
            }
            case "Aceptación parcial" -> {
                List<String> copia = new ArrayList<>(conceptos);
                Collections.shuffle(copia);
                int cantidad = ThreadLocalRandom.current().nextInt(1, copia.size());
                autorizados.addAll(copia.subList(0, cantidad));
                mensaje = "El cliente acepta parcialmente la cotización. Conceptos autorizados: "
                        + String.join(", ", autorizados) + ".";
            }
            case "Solicitud de modificacion" ->
                mensaje = "El cliente solicita cambios antes de aceptar la cotización.";
            default ->
                mensaje = "El cliente rechaza todos los conceptos de la cotización.";
        }

        return new DTORespuestaCliente(decision, mensaje, autorizados);
    }
}
