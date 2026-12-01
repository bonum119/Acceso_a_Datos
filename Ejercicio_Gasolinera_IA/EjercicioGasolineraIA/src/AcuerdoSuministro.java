import java.math.BigDecimal;

/** Acuerdo de suministro proveedor-producto. */
public class AcuerdoSuministro {

    private int id;
    private Proveedor proveedor;
    private Producto producto;
    private String referenciaProveedor;
    private BigDecimal precioCompraAcordado;
    private int plazoEntregaDias;

    public AcuerdoSuministro(int id, Proveedor proveedor, Producto producto,
                             String referenciaProveedor, BigDecimal precioCompraAcordado,
                             int plazoEntregaDias) {
        if (proveedor == null || producto == null) {
            throw new IllegalArgumentException("Proveedor y producto son obligatorios.");
        }
        if (precioCompraAcordado == null || precioCompraAcordado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de compra debe ser mayor que cero.");
        }
        if (plazoEntregaDias < 0) {
            throw new IllegalArgumentException("El plazo de entrega no puede ser negativo.");
        }
        this.id = id;
        this.proveedor = proveedor;
        this.producto = producto;
        this.referenciaProveedor = referenciaProveedor;
        this.precioCompraAcordado = precioCompraAcordado;
        this.plazoEntregaDias = plazoEntregaDias;
    }

    public int getId() { return id; }
    public Proveedor getProveedor() { return proveedor; }
    public Producto getProducto() { return producto; }
    public String getReferenciaProveedor() { return referenciaProveedor; }
    public BigDecimal getPrecioCompraAcordado() { return precioCompraAcordado; }
    public int getPlazoEntregaDias() { return plazoEntregaDias; }

    @Override
    public String toString() {
        return "AcuerdoSuministro{id=" + id + ", proveedor=" + proveedor.getCodigoInterno()
                + ", producto=" + producto.getReferencia() + ", precio=" + precioCompraAcordado + "}";
    }
}
