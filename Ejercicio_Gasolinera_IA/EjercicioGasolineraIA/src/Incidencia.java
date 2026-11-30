import java.time.LocalDateTime;

public class Incidencia {

    private int id;
    private String referencia;
    private String descripcion;
    private LocalDateTime fechaApertura;
    private String estado; // ABIERTA, EN_PROCESO, CERRADA
    private Integer empleadoResponsableId; // puede ser null

    public Incidencia(int id, String referencia, String descripcion, LocalDateTime fechaApertura,
                      String estado, Integer empleadoResponsableId) {
        this.id = id;
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.fechaApertura = fechaApertura;
        this.estado = estado;
        this.empleadoResponsableId = empleadoResponsableId;
    }

    public int getId() { return id; }
    public String getReferencia() { return referencia; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public String getEstado() { return estado; }
    public Integer getEmpleadoResponsableId() { return empleadoResponsableId; }

    public void setEstado(String estado) { this.estado = estado; }
    public void setEmpleadoResponsableId(Integer empleadoResponsableId) {
        this.empleadoResponsableId = empleadoResponsableId;
    }

    @Override
    public String toString() {
        return "Incidencia{id=" + id + ", ref='" + referencia + "', estado='" + estado
                + "', responsable=" + empleadoResponsableId + ", descripcion='" + descripcion + "'}";
    }
}