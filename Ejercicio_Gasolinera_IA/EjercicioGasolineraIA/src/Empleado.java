import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Identidad laboral: conserva antigüedad aunque cambie de estación o funciones. */
public class Empleado {

    private int id;
    private Gasolinera gasolinera;      // adscripción actual
    private Empleado supervisor;        // null permitido
    private String numeroInterno;
    private String documentoIdentidad;
    private String nombre;
    private String datosContacto;
    private LocalDate fechaIncorporacion;
    private final List<AsignacionFuncion> funciones = new ArrayList<>();

    public Empleado(int id, Gasolinera gasolinera, String numeroInterno, String documentoIdentidad,
                    String nombre, String datosContacto, LocalDate fechaIncorporacion) {
        if (gasolinera == null) {
            throw new IllegalArgumentException("El empleado debe estar adscrito a una estación.");
        }
        this.id = id;
        this.gasolinera = gasolinera;
        this.numeroInterno = numeroInterno;
        this.documentoIdentidad = documentoIdentidad;
        this.nombre = nombre;
        this.datosContacto = datosContacto;
        this.fechaIncorporacion = fechaIncorporacion;
    }

    /**
     * Añade un periodo de función. Se permiten funciones distintas simultáneas,
     * pero no dos periodos solapados del mismo tipo para la misma persona.
     */
    public void asignarFuncion(AsignacionFuncion asignacion) {
        if (asignacion.getEmpleado() != this) {
            throw new IllegalArgumentException("La asignación pertenece a otro empleado.");
        }
        for (AsignacionFuncion existente : funciones) {
            if (existente.getTipoFuncion() != asignacion.getTipoFuncion()) {
                continue;
            }
            LocalDate inicioNuevo = asignacion.getFechaInicio();
            LocalDate finNuevo = asignacion.getFechaFin() == null
                    ? LocalDate.MAX : asignacion.getFechaFin();
            LocalDate inicioViejo = existente.getFechaInicio();
            LocalDate finViejo = existente.getFechaFin() == null
                    ? LocalDate.MAX : existente.getFechaFin();
            boolean solapa = !finNuevo.isBefore(inicioViejo) && !finViejo.isBefore(inicioNuevo);
            if (solapa) {
                throw new IllegalStateException("Ya existe un periodo de " + asignacion.getTipoFuncion()
                        + " que se solapa con el nuevo.");
            }
        }
        funciones.add(asignacion);
    }

    public List<AsignacionFuncion> getFuncionesVigentes(LocalDate fecha) {
        List<AsignacionFuncion> vigentes = new ArrayList<>();
        for (AsignacionFuncion af : funciones) {
            if (af.esVigente(fecha)) {
                vigentes.add(af);
            }
        }
        return vigentes;
    }

    /** Devuelve el detalle de la primera asignación de ese tipo. */
    @SuppressWarnings("unchecked")
    public <T extends DetalleFuncion> T getDetalleFuncion(TipoFuncion tipo) {
        for (AsignacionFuncion af : funciones) {
            if (af.getTipoFuncion() == tipo) {
                return (T) af.getDetalle();
            }
        }
        throw new IllegalArgumentException("El empleado no tiene la función " + tipo);
    }

    /** Comprueba que candidato no depende ya de este empleado (evita ciclos). */
    public boolean puedeSupervisar(Empleado candidato) {
        if (candidato == null || candidato == this) {
            return false;
        }
        Empleado actual = candidato;
        while (actual != null) {
            if (actual == this) {
                return false;
            }
            actual = actual.supervisor;
        }
        return true;
    }

    public void setSupervisor(Empleado supervisor) {
        if (supervisor == this) {
            throw new IllegalArgumentException("Un empleado no puede supervisarse a sí mismo.");
        }
        if (supervisor != null && !puedeSupervisar(supervisor)) {
            throw new IllegalArgumentException("La supervisión crearía un ciclo.");
        }
        this.supervisor = supervisor;
    }

    public void cambiarAdscripcion(Gasolinera nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La estación de adscripción es obligatoria.");
        }
        this.gasolinera = nueva;
    }

    public int getId() { return id; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public Empleado getSupervisor() { return supervisor; }
    public String getNumeroInterno() { return numeroInterno; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public String getNombre() { return nombre; }
    public String getDatosContacto() { return datosContacto; }
    public LocalDate getFechaIncorporacion() { return fechaIncorporacion; }
    public List<AsignacionFuncion> getFunciones() { return funciones; }

    @Override
    public String toString() {
        return "Empleado{id=" + id + ", num='" + numeroInterno + "', nombre='" + nombre
                + "', supervisor=" + (supervisor == null ? null : supervisor.getNumeroInterno()) + "}";
    }
}
