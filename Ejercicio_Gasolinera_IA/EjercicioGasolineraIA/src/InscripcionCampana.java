import java.time.LocalDate;

/** Inscripción de un cliente registrado en una campaña. */
public class InscripcionCampana {

    private int id;
    private Cliente cliente;
    private CampanaPromocional campana;
    private LocalDate fechaInscripcion;

    public InscripcionCampana(int id, Cliente cliente, CampanaPromocional campana,
                              LocalDate fechaInscripcion) {
        if (cliente == null || campana == null || fechaInscripcion == null) {
            throw new IllegalArgumentException("Cliente, campaña y fecha son obligatorios.");
        }
        this.id = id;
        this.cliente = cliente;
        this.campana = campana;
        this.fechaInscripcion = fechaInscripcion;
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public CampanaPromocional getCampana() { return campana; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }

    @Override
    public String toString() {
        return "InscripcionCampana{cliente=" + cliente.getCodigoCliente() + ", campana="
                + campana.getCodigoCampana() + ", fecha=" + fechaInscripcion + "}";
    }
}
