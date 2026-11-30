import java.math.BigDecimal;

public class Producto {

    private int id;
    private String referencia;
    private String descripcion;
    private BigDecimal precioVenta;
    private boolean activo;

    public Producto(int id, String referencia, String descripcion, BigDecimal precioVenta, boolean activo) {
        this.id = id;
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.precioVenta = precioVenta;
        this.activo = activo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", ref='" + referencia + "', desc='" + descripcion
                + "', precio=" + precioVenta + ", activo=" + activo + "}";
    }
}