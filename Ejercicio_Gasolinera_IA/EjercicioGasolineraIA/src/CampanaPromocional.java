import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Campaña promocional: puede registrarse sin inscritos. */
public class CampanaPromocional {

    private int id;
    private String codigoCampana;
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private final List<InscripcionCampana> inscripciones = new ArrayList<>();

    public CampanaPromocional(int id, String codigoCampana, String nombre, String descripcion,
                              LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        this.id = id;
        this.codigoCampana = codigoCampana;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public InscripcionCampana inscribir(Cliente cliente, LocalDate fechaInscripcion) {
        if (cliente == null) {
            throw new IllegalArgumentException("La inscripción exige un cliente registrado.");
        }
        for (InscripcionCampana inscripcion : inscripciones) {
            if (inscripcion.getCliente() == cliente) {
                throw new IllegalStateException("El cliente ya está inscrito en esta campaña.");
            }
        }
        InscripcionCampana nueva = new InscripcionCampana(
                inscripciones.size() + 1, cliente, this, fechaInscripcion);
        inscripciones.add(nueva);
        return nueva;
    }

    public int getId() { return id; }
    public String getCodigoCampana() { return codigoCampana; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public List<InscripcionCampana> getInscripciones() { return inscripciones; }

    @Override
    public String toString() {
        return "CampanaPromocional{id=" + id + ", codigo='" + codigoCampana
                + "', inscritos=" + inscripciones.size() + "}";
    }
}
