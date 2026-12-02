package subsistemaInfraestructura.interfaces;
import java.util.List;
import subsistemaInfraestructura.dto.DTOEquipoProveedor;
import subsistemaInfraestructura.dto.DTORecursoProveedor;
import subsistemaInfraestructura.dto.DTORespuestaCliente;

public interface IInfraestructuraBO {
    List<DTOEquipoProveedor> consultarEquipos();
    List<DTORecursoProveedor> consultarRecursos();
    DTORespuestaCliente generarRespuestaCliente(List<String> conceptosCotizados);
}
