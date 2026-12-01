import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Línea de ticket. Conserva el precio realmente cobrado y delega en el producto
 * la validación de cantidad y el cálculo del importe según su modalidad.
 */
public class LineaVenta {

    private int id;
    private int productoId;
    private String descripcionProducto;
    private Producto producto;
    private int numeroLinea;
    private BigDecimal cantidad;
    private BigDecimal precioUnitarioAplicado;

    /** Constructor legacy: sin objeto producto, mantiene el cálculo HALF_UP anterior. */
    public LineaVenta(int productoId, String descripcionProducto, BigDecimal cantidad,
                      BigDecimal precioUnitarioAplicado) {
        this(0, productoId, descripcionProducto, null, 0, cantidad, precioUnitarioAplicado);
    }

    public LineaVenta(int id, Producto producto, int numeroLinea, BigDecimal cantidad,
                      BigDecimal precioUnitarioAplicado) {
        this(id, producto.getId(), producto.getDescripcion(), producto, numeroLinea,
                cantidad, precioUnitarioAplicado);
        producto.validarCantidad(cantidad);
    }

    private LineaVenta(int id, int productoId, String descripcionProducto, Producto producto,
                       int numeroLinea, BigDecimal cantidad, BigDecimal precioUnitarioAplicado) {
        this.id = id;
        this.productoId = productoId;
        this.descripcionProducto = descripcionProducto;
        this.producto = producto;
        this.numeroLinea = numeroLinea;
        this.cantidad = cantidad;
        this.precioUnitarioAplicado = precioUnitarioAplicado;
    }

    public BigDecimal getImporte() {
        if (producto != null) {
            return producto.calcularImporte(cantidad, precioUnitarioAplicado);
        }
        return cantidad.multiply(precioUnitarioAplicado).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal validarCantidad() {
        return producto == null ? cantidad : producto.validarCantidad(cantidad);
    }

    public int getId() { return id; }
    public int getProductoId() { return productoId; }
    public String getDescripcionProducto() { return descripcionProducto; }
    public Producto getProducto() { return producto; }
    public int getNumeroLinea() { return numeroLinea; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitarioAplicado() { return precioUnitarioAplicado; }

    @Override
    public String toString() {
        return "LineaVenta{id=" + id + ", n=" + numeroLinea + ", producto=" + productoId
                + ", desc='" + descripcionProducto + "', cantidad=" + cantidad
                + ", precio=" + precioUnitarioAplicado + ", importe=" + getImporte() + "}";
    }
}
