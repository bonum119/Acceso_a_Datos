import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venta {

    private int id;
    private String referenciaTicket;
    private LocalDateTime fechaHora;
    private Integer clienteId; // null = venta anónima
    private List<LineaVenta> lineas = new ArrayList<>();

    public Venta(int id, String referenciaTicket, LocalDateTime fechaHora, Integer clienteId) {
        this.id = id;
        this.referenciaTicket = referenciaTicket;
        this.fechaHora = fechaHora;
        this.clienteId = clienteId;
    }

    public void addLinea(LineaVenta linea) {
        this.lineas.add(linea);
    }

    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaVenta l : lineas) {
            total = total.add(l.getImporte());
        }
        return total;
    }

    public int getId() { return id; }
    public String getReferenciaTicket() { return referenciaTicket; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Integer getClienteId() { return clienteId; }
    public List<LineaVenta> getLineas() { return lineas; }

    @Override
    public String toString() {
        return "Venta{id=" + id + ", ticket='" + referenciaTicket + "', cliente=" + clienteId
                + ", total=" + calcularTotal() + ", lineas=" + lineas.size() + "}";
    }
}