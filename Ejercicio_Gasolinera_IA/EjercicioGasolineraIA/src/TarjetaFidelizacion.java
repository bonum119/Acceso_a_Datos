import java.time.LocalDate;

/** Tarjeta de fidelización: puede existir sin titular. */
public class TarjetaFidelizacion {

    private int id;
    private Cliente cliente; // null = lote recibido pero no entregado
    private String numeroTarjeta;
    private LocalDate fechaEmision;
    private LocalDate fechaAsignacion;

    public TarjetaFidelizacion(int id, String numeroTarjeta, LocalDate fechaEmision) {
        this.id = id;
        this.numeroTarjeta = numeroTarjeta;
        this.fechaEmision = fechaEmision;
    }

    public void asignar(Cliente cliente, LocalDate fechaAsignacion) {
        if (cliente == null || fechaAsignacion == null) {
            throw new IllegalArgumentException("Titular y fecha de asignación son obligatorios.");
        }
        if (fechaAsignacion.isBefore(fechaEmision)) {
            throw new IllegalArgumentException("No se puede asignar antes de emitir la tarjeta.");
        }
        this.cliente = cliente;
        this.fechaAsignacion = fechaAsignacion;
        cliente.setTarjeta(this);
    }

    public void liberar() {
        if (cliente != null && cliente.getTarjeta() == this) {
            cliente.setTarjeta(null);
        }
        this.cliente = null;
        this.fechaAsignacion = null;
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public String getNumeroTarjeta() { return numeroTarjeta; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public LocalDate getFechaAsignacion() { return fechaAsignacion; }
    public boolean estaAsignada() { return cliente != null; }

    @Override
    public String toString() {
        return "TarjetaFidelizacion{id=" + id + ", numero='" + numeroTarjeta + "', titular="
                + (cliente == null ? null : cliente.getCodigoCliente()) + "}";
    }
}
