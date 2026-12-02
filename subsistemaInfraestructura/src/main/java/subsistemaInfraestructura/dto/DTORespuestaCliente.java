package subsistemaInfraestructura.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DTORespuestaCliente {

    private final String decision;
    private final String mensaje;
    private final List<String> conceptosAutorizados;

    public DTORespuestaCliente(String decision, String mensaje, List<String> conceptosAutorizados) {
        this.decision = decision;
        this.mensaje = mensaje;
        this.conceptosAutorizados = new ArrayList<>(conceptosAutorizados);
    }

    public String getDecision() {
        return decision;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<String> getConceptosAutorizados() {
        return Collections.unmodifiableList(conceptosAutorizados);
    }
}
