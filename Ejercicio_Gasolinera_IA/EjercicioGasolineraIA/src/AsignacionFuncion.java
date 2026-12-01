import java.time.LocalDate;

/** Periodo en el que un empleado desempeña una función con unas condiciones. */
public class AsignacionFuncion {

    private int id;
    private Empleado empleado;
    private TipoFuncion tipoFuncion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin; // null = vigente
    private DetalleFuncion detalle;

    public AsignacionFuncion(int id, Empleado empleado, TipoFuncion tipoFuncion,
                             LocalDate fechaInicio, LocalDate fechaFin, DetalleFuncion detalle) {
        if (empleado == null || tipoFuncion == null || fechaInicio == null || detalle == null) {
            throw new IllegalArgumentException("Empleado, tipo, fecha de inicio y detalle son obligatorios.");
        }
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        if (detalle.getTipoFuncion() != tipoFuncion) {
            throw new IllegalArgumentException("El detalle no corresponde al tipo de función.");
        }
        this.id = id;
        this.empleado = empleado;
        this.tipoFuncion = tipoFuncion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.detalle = detalle;
    }

    public boolean esVigente(LocalDate fecha) {
        return !fecha.isBefore(fechaInicio) && (fechaFin == null || !fecha.isAfter(fechaFin));
    }

    /** Cierra el periodo; el historial anterior permanece intacto. */
    public void finalizar(LocalDate fechaFin) {
        if (fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("Fecha de fin inválida.");
        }
        this.fechaFin = fechaFin;
    }

    @SuppressWarnings("unchecked")
    public <T extends DetalleFuncion> T getDetalle() {
        return (T) detalle;
    }

    public int getId() { return id; }
    public Empleado getEmpleado() { return empleado; }
    public TipoFuncion getTipoFuncion() { return tipoFuncion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }

    @Override
    public String toString() {
        return "AsignacionFuncion{id=" + id + ", tipo=" + tipoFuncion + ", inicio=" + fechaInicio
                + ", fin=" + fechaFin + ", detalle=" + detalle.getClass().getSimpleName() + "}";
    }
}
