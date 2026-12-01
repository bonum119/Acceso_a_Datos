import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Devolución parcial o total de una línea ya vendida. El importe se calcula
 * siempre con el precio cobrado en la línea original, nunca con el catálogo.
 */
public class Devolucion {

    private int id;
    private LineaVenta lineaVenta;
    private Empleado empleado;
    private BigDecimal cantidad;
    private String motivo;
    private LocalDateTime fechaHora;
    private BigDecimal importeReintegrado;
    private boolean aptaParaVenta;

    public Devolucion(int id, LineaVenta lineaVenta, Empleado empleado, BigDecimal cantidad,
                      String motivo, LocalDateTime fechaHora, boolean aptaParaVenta) {
        if (lineaVenta == null) {
            throw new IllegalArgumentException("La devolución debe referenciar una línea de venta.");
        }
        if (empleado == null) {
            throw new IllegalArgumentException("La devolución debe tener un empleado que la acepte.");
        }
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad devuelta debe ser positiva.");
        }
        BigDecimal cantidadValidada = lineaVenta.getProducto() == null
                ? cantidad : lineaVenta.getProducto().validarCantidad(cantidad);
        if (cantidadValidada.compareTo(lineaVenta.getCantidad()) > 0) {
            throw new IllegalArgumentException("No se puede devolver más de lo comprado en la línea.");
        }
        this.id = id;
        this.lineaVenta = lineaVenta;
        this.empleado = empleado;
        this.cantidad = cantidadValidada;
        this.motivo = motivo;
        this.fechaHora = fechaHora;
        this.aptaParaVenta = aptaParaVenta;
        this.importeReintegrado = calcularImporte(cantidadValidada, lineaVenta);
    }

    private static BigDecimal calcularImporte(BigDecimal cantidad, LineaVenta linea) {
        Producto producto = linea.getProducto();
        if (producto != null) {
            return producto.calcularImporte(cantidad, linea.getPrecioUnitarioAplicado());
        }
        return cantidad.multiply(linea.getPrecioUnitarioAplicado()).setScale(2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public LineaVenta getLineaVenta() { return lineaVenta; }
    public Empleado getEmpleado() { return empleado; }
    public BigDecimal getCantidad() { return cantidad; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public BigDecimal getImporteReintegrado() { return importeReintegrado; }
    public boolean isAptaParaVenta() { return aptaParaVenta; }

    @Override
    public String toString() {
        return "Devolucion{id=" + id + ", linea=" + lineaVenta.getId() + ", cantidad=" + cantidad
                + ", reintegro=" + importeReintegrado + ", apta=" + aptaParaVenta + "}";
    }
}
