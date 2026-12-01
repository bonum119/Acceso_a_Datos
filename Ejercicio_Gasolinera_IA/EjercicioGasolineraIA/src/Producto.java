import java.math.BigDecimal;

/**
 * Producto del catálogo. La modalidad de venta es estable y se guarda como
 * estrategia; el precio vigente puede cambiar sin afectar a tickets antiguos.
 */
public class Producto {

    public static final String ACTIVO = "ACTIVO";
    public static final String RETIRADO = "RETIRADO";

    private int id;
    private String referencia;
    private String descripcion;
    private BigDecimal precioVenta;
    private String estadoComercializacion;
    private final ModalidadVenta modalidad;
    private String formatoEnvase;

    /** Constructor legacy usado por el menú: se considera producto envasado activo. */
    public Producto(int id, String referencia, String descripcion, BigDecimal precioVenta, boolean activo) {
        this(id, referencia, descripcion, precioVenta,
                activo ? ACTIVO : RETIRADO, new ModalidadEnvasado(), null);
    }

    public Producto(int id, String referencia, String descripcion, BigDecimal precioVenta,
                    String estadoComercializacion, ModalidadVenta modalidad) {
        this(id, referencia, descripcion, precioVenta, estadoComercializacion, modalidad, null);
    }

    public Producto(int id, String referencia, String descripcion, BigDecimal precioVenta,
                    String estadoComercializacion, ModalidadVenta modalidad, String formatoEnvase) {
        if (precioVenta == null || precioVenta.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor que cero.");
        }
        if (modalidad == null) {
            throw new IllegalArgumentException("La modalidad del producto es obligatoria.");
        }
        this.id = id;
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.precioVenta = precioVenta;
        this.estadoComercializacion = estadoComercializacion == null ? ACTIVO : estadoComercializacion;
        this.modalidad = modalidad;
        this.formatoEnvase = formatoEnvase;
    }

    public BigDecimal validarCantidad(BigDecimal cantidad) {
        return modalidad.validarCantidad(cantidad);
    }

    public BigDecimal calcularImporte(BigDecimal cantidad, BigDecimal precioUnitario) {
        return modalidad.calcularImporte(cantidad, precioUnitario);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecioVenta() { return precioVenta; }

    /** Cambio real de precio: en MySQL este UPDATE dispara el trigger de historial. */
    public void setPrecioVenta(BigDecimal precioVenta) {
        if (precioVenta == null || precioVenta.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor que cero.");
        }
        this.precioVenta = precioVenta;
    }

    public boolean isActivo() { return ACTIVO.equals(estadoComercializacion); }

    public String getEstadoComercializacion() { return estadoComercializacion; }

    public void setEstadoComercializacion(String estadoComercializacion) {
        this.estadoComercializacion = estadoComercializacion;
    }

    /** Modalidad inmutable: no hay setter. */
    public ModalidadVenta getModalidad() { return modalidad; }

    public String getFormatoEnvase() { return formatoEnvase; }

    public BigDecimal getPrecisionPesada() {
        return modalidad instanceof ModalidadGranel granel ? granel.getPrecisionPesada() : null;
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", ref='" + referencia + "', desc='" + descripcion
                + "', precio=" + precioVenta + ", estado=" + estadoComercializacion
                + ", modalidad=" + modalidad.getTipo() + "}";
    }
}
