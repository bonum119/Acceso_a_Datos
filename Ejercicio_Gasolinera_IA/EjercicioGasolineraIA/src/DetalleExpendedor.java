import java.time.LocalDate;

/** Condiciones de la función de expendedor. */
public class DetalleExpendedor extends DetalleFuncion {

    private final String numeroAcreditacion;
    private final LocalDate caducidadAcreditacion;

    public DetalleExpendedor(String numeroAcreditacion, LocalDate caducidadAcreditacion) {
        if (numeroAcreditacion == null || numeroAcreditacion.isBlank()) {
            throw new IllegalArgumentException("La acreditación es obligatoria.");
        }
        if (caducidadAcreditacion == null) {
            throw new IllegalArgumentException("La caducidad de la acreditación es obligatoria.");
        }
        this.numeroAcreditacion = numeroAcreditacion;
        this.caducidadAcreditacion = caducidadAcreditacion;
    }

    @Override
    public TipoFuncion getTipoFuncion() { return TipoFuncion.EXPENDEDOR; }

    public String getNumeroAcreditacion() { return numeroAcreditacion; }
    public LocalDate getCaducidadAcreditacion() { return caducidadAcreditacion; }

    public boolean estaVigente(LocalDate fecha) {
        return !fecha.isAfter(caducidadAcreditacion);
    }
}
