import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Venta de tienda. Mantiene el total de líneas, sus cobros y sus devoluciones. */
public class Venta {

    private int id;
    private String referenciaTicket;
    private LocalDateTime fechaHora;
    private Integer clienteId; // compatibilidad con la demo legacy; null = anónima
    private Cliente cliente;   // referencia de dominio; null = anónima
    private Gasolinera gasolinera;
    private Empleado empleado;
    private EstadoPago estadoPago = EstadoPago.PENDIENTE_PAGO;
    private final List<LineaVenta> lineas = new ArrayList<>();
    private final List<CobroVenta> pagos = new ArrayList<>();
    private final List<Devolucion> devoluciones = new ArrayList<>();

    /** Constructor legacy usado por el menú. */
    public Venta(int id, String referenciaTicket, LocalDateTime fechaHora, Integer clienteId) {
        this.id = id;
        this.referenciaTicket = referenciaTicket;
        this.fechaHora = fechaHora;
        this.clienteId = clienteId;
    }

    public Venta(int id, String referenciaTicket, LocalDateTime fechaHora,
                 Gasolinera gasolinera, Empleado empleado, Cliente cliente) {
        this.id = id;
        this.referenciaTicket = referenciaTicket;
        this.fechaHora = fechaHora;
        this.gasolinera = gasolinera;
        this.empleado = empleado;
        this.cliente = cliente;
        this.clienteId = cliente == null ? null : cliente.getId();
    }

    public void addLinea(LineaVenta linea) {
        for (LineaVenta existente : lineas) {
            if (existente.getNumeroLinea() == linea.getNumeroLinea()) {
                throw new IllegalArgumentException("Número de línea repetido en el ticket: "
                        + linea.getNumeroLinea());
            }
        }
        lineas.add(linea);
    }

    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaVenta l : lineas) {
            total = total.add(l.getImporte());
        }
        return total;
    }

    public void registrarPago(CobroVenta pago) {
        if (pago == null || pago.getVenta() != this) {
            throw new IllegalArgumentException("El cobro debe pertenecer a esta venta.");
        }
        pagos.add(pago);
    }

    public BigDecimal getTotalPagado() {
        BigDecimal total = BigDecimal.ZERO;
        for (CobroVenta pago : pagos) {
            total = total.add(pago.getImporte());
        }
        return total;
    }

    /** Confirma la venta como pagada solo si la suma coincide exactamente. */
    public void confirmarPago() {
        if (lineas.isEmpty()) {
            throw new IllegalStateException("Una venta registrada debe tener al menos una línea.");
        }
        if (getTotalPagado().compareTo(calcularTotal()) != 0) {
            throw new IllegalStateException("La suma de pagos (" + getTotalPagado()
                    + ") no coincide con el total de la venta (" + calcularTotal() + ").");
        }
        this.estadoPago = EstadoPago.PAGADA;
    }

    public void addDevolucion(Devolucion devolucion) {
        devoluciones.add(devolucion);
    }

    public int getId() { return id; }
    public String getReferenciaTicket() { return referenciaTicket; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Integer getClienteId() { return clienteId; }
    public Cliente getCliente() { return cliente; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public Empleado getEmpleado() { return empleado; }
    public EstadoPago getEstadoPago() { return estadoPago; }
    public List<LineaVenta> getLineas() { return lineas; }
    public List<CobroVenta> getPagos() { return pagos; }
    public List<Devolucion> getDevoluciones() { return devoluciones; }

    @Override
    public String toString() {
        return "Venta{id=" + id + ", ticket='" + referenciaTicket + "', cliente=" + clienteId
                + ", estado=" + estadoPago + ", total=" + calcularTotal()
                + ", lineas=" + lineas.size() + "}";
    }
}
