import java.math.BigDecimal;
import java.math.RoundingMode;

public class LineaVenta {

    private int productoId;
    private String descripcionProducto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitarioAplicado;

    public LineaVenta(int productoId, String descripcionProducto, BigDecimal cantidad, BigDecimal precioUnitarioAplicado) {
        this.productoId = productoId;
        this.descripcionProducto = descripcionProducto;
        this.cantidad = cantidad;
        this.precioUnitarioAplicado = precioUnitarioAplicado;
    }

    public BigDecimal getImporte() {
        return cantidad.multiply(precioUnitarioAplicado).setScale(2, RoundingMode.HALF_UP);
    }

    public int getProductoId() { return productoId; }
    public String getDescripcionProducto() { return descripcionProducto; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitarioAplicado() { return precioUnitarioAplicado; }

    @Override
    public String toString() {
        return "LineaVenta{producto=" + productoId + ", desc='" + descripcionProducto
                + "', cantidad=" + cantidad + ", precio=" + precioUnitarioAplicado
                + ", importe=" + getImporte() + "}";
    }
}