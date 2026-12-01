import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Cobro de una venta de tienda. En MySQL se guarda en pago con tipo COBRO_VENTA. */
public class CobroVenta {

    private int id;
    private Venta venta;
    private Cliente cliente;
    private LocalDateTime fechaHora;
    private BigDecimal importe;
    private MedioPago medioPago;

    public CobroVenta(int id, Venta venta, Cliente cliente, LocalDateTime fechaHora,
                      BigDecimal importe, MedioPago medioPago) {
        if (venta == null) {
            throw new IllegalArgumentException("Un cobro de venta necesita una venta.");
        }
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe cobrado debe ser positivo.");
        }
        if (medioPago == null) {
            throw new IllegalArgumentException("El medio de pago es obligatorio.");
        }
        this.id = id;
        this.venta = venta;
        this.cliente = cliente;
        this.fechaHora = fechaHora;
        this.importe = importe;
        this.medioPago = medioPago;
    }

    public String getTipoPago() { return "COBRO_VENTA"; }

    public int getId() { return id; }
    public Venta getVenta() { return venta; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public BigDecimal getImporte() { return importe; }
    public MedioPago getMedioPago() { return medioPago; }

    @Override
    public String toString() {
        return "CobroVenta{id=" + id + ", importe=" + importe + ", medio=" + medioPago + "}";
    }
}
