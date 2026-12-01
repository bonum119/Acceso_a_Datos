import java.time.LocalDateTime;

/** Incidencia de trabajo. Mantiene el constructor legacy de la demo inicial. */
public class Incidencia {

    private int id;
    private String referencia;
    private String descripcion;
    private Gasolinera gasolinera; // null solo en objetos legacy creados en memoria
    private LocalDateTime fechaApertura;
    private EstadoIncidencia estado;
    private Empleado empleadoResponsable; // null permitido
    private LocalDateTime fechaCierre;

    /** Constructor legacy usado por el menú: estado interpretado como enum. */
    public Incidencia(int id, String referencia, String descripcion, LocalDateTime fechaApertura,
                      String estado, Integer empleadoResponsableId) {
        this(id, referencia, descripcion, null, fechaApertura,
                estado == null ? EstadoIncidencia.ABIERTA : EstadoIncidencia.valueOf(estado),
                null, null);
    }

    public Incidencia(int id, String referencia, String descripcion, Gasolinera gasolinera,
                      LocalDateTime fechaApertura, EstadoIncidencia estado,
                      Empleado empleadoResponsable, LocalDateTime fechaCierre) {
        if (referencia == null || descripcion == null) {
            throw new IllegalArgumentException("Referencia y descripción son obligatorias.");
        }
        this.id = id;
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.gasolinera = gasolinera;
        this.fechaApertura = fechaApertura;
        this.estado = estado == null ? EstadoIncidencia.ABIERTA : estado;
        this.empleadoResponsable = empleadoResponsable;
        this.fechaCierre = fechaCierre;
    }

    public void asignarResponsable(Empleado empleado) {
        if (estado == EstadoIncidencia.CERRADA) {
            throw new IllegalStateException("No se puede asignar responsable de una incidencia cerrada.");
        }
        this.empleadoResponsable = empleado;
        if (empleado != null && estado == EstadoIncidencia.ABIERTA) {
            this.estado = EstadoIncidencia.EN_PROCESO;
        }
    }

    public void cerrar(LocalDateTime fechaCierre) {
        if (fechaCierre == null || fechaCierre.isBefore(fechaApertura)) {
            throw new IllegalArgumentException("La fecha de cierre no puede ser anterior a la apertura.");
        }
        this.estado = EstadoIncidencia.CERRADA;
        this.fechaCierre = fechaCierre;
    }

    public int getId() { return id; }
    public String getReferencia() { return referencia; }
    public String getDescripcion() { return descripcion; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public EstadoIncidencia getEstado() { return estado; }
    public Empleado getEmpleadoResponsable() { return empleadoResponsable; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }

    @Override
    public String toString() {
        return "Incidencia{id=" + id + ", ref='" + referencia + "', descripcion='" + descripcion
                + "', estado=" + estado + ", responsable="
                + (empleadoResponsable == null ? null : empleadoResponsable.getNumeroInterno()) + "}";
    }
}
