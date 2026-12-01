import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entrada del historial automático de precios. Se crea en MySQL mediante trigger;
 * la clase solo representa la lectura, no ofrece operaciones de edición.
 */
public final class HistorialPrecioProducto {

    private final int id;
    private final Producto producto;
    private final BigDecimal precioAnterior;
    private final BigDecimal precioNuevo;
    private final LocalDateTime fechaHoraCambio;

    public HistorialPrecioProducto(int id, Producto producto, BigDecimal precioAnterior,
                                   BigDecimal precioNuevo, LocalDateTime fechaHoraCambio) {
        if (producto == null || precioAnterior == null || precioNuevo == null || fechaHoraCambio == null) {
            throw new IllegalArgumentException("Todos los campos del historial son obligatorios.");
        }
        if (precioAnterior.compareTo(precioNuevo) == 0) {
            throw new IllegalArgumentException("El historial solo registra cambios reales de precio.");
        }
        this.id = id;
        this.producto = producto;
        this.precioAnterior = precioAnterior;
        this.precioNuevo = precioNuevo;
        this.fechaHoraCambio = fechaHoraCambio;
    }

    public int getId() { return id; }
    public Producto getProducto() { return producto; }
    public BigDecimal getPrecioAnterior() { return precioAnterior; }
    public BigDecimal getPrecioNuevo() { return precioNuevo; }
    public LocalDateTime getFechaHoraCambio() { return fechaHoraCambio; }

    @Override
    public String toString() {
        return "HistorialPrecioProducto{producto=" + producto.getReferencia() + ", anterior="
                + precioAnterior + ", nuevo=" + precioNuevo + ", cuando=" + fechaHoraCambio + "}";
    }
}
