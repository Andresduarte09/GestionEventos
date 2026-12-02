package dto;

/**
 * Representa un concepto economico con su cantidad, unidad de cobro, tarifa e importe.
 *
 * @author lui
 */
public class DTOConceptoCotizacion {

    private String tipo;
    private String nombre;
    private int cantidad;
    private float precioUnitario;
    private float importe;
    // Unidad con la que se factura el concepto: hora, pieza, porción o servicio, entre otras.
    private String unidadMedida;

    /**
     * Inicializa un concepto sin datos.
     */
    public DTOConceptoCotizacion() {
    }
    
    /**
    * Construye un concepto conservando el importe ya registrado.
    * Útil al convertir datos históricos o importes calculados previamente.
    */
    public DTOConceptoCotizacion(String tipo, String nombre, int cantidad, float precioUnitario,
            float importe, String unidadMedida) {
        if (unidadMedida == null || unidadMedida.isBlank()) {
            throw new IllegalArgumentException("La unidad de medida es obligatoria.");
        }

        if (tipo == null || tipo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El concepto debe tener tipo y nombre.");
        }

        if (cantidad <= 0 || !Float.isFinite(precioUnitario) || precioUnitario < 0) {
            throw new IllegalArgumentException("La cantidad o tarifa del concepto no es válida.");
        }

        if (!Float.isFinite(importe) || importe < 0) {
            throw new IllegalArgumentException("El importe del concepto no es válido.");
        }
        this.tipo = tipo;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.importe = importe;
        this.unidadMedida = unidadMedida;
    }
    
    /**
     * Inicializa el concepto con sus datos y calcula su importe.
     *
     * @param tipo tipo de concepto
     * @param nombre nombre del recurso o servicio
     * @param cantidad cantidad facturable
     * @param precioUnitario precio por unidad de cobro
     */
    public DTOConceptoCotizacion(String tipo, String nombre, int cantidad, float precioUnitario) {
        this(tipo, nombre, cantidad, precioUnitario, "Personal".equals(tipo) ? "hora" : "Equipo".equals(tipo) ? "pieza" : "servicio");
    }

    /**
     * Inicializa el concepto con sus datos y calcula su importe.
     *
     * @param tipo tipo de concepto
     * @param nombre nombre del recurso o servicio
     * @param cantidad cantidad facturable
     * @param precioUnitario precio por unidad de cobro
     * @param unidadMedida unidad de cobro del concepto
     */
    public DTOConceptoCotizacion(String tipo, String nombre, int cantidad, float precioUnitario, String unidadMedida) {
        if (unidadMedida == null || unidadMedida.isBlank()) {
            throw new IllegalArgumentException("La unidad de medida es obligatoria.");
        }
        this.unidadMedida = unidadMedida;
        if (tipo == null || tipo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El concepto debe tener tipo y nombre.");
        }

        if (cantidad <= 0 || !Float.isFinite(precioUnitario) || precioUnitario < 0) {
            throw new IllegalArgumentException("La cantidad o tarifa del concepto no es válida.");
        }

        double calculo = (double) cantidad * precioUnitario;

        if (!Double.isFinite(calculo) || calculo > Float.MAX_VALUE) {
            throw new IllegalArgumentException("El importe del concepto excede el límite.");
        }

        this.tipo = tipo;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.importe = (float) calculo;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public float getPrecioUnitario() {
        return precioUnitario;
    }

    public float getImporte() {
        return importe;
    }
}
