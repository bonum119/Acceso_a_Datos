import java.math.BigDecimal;

/** Condiciones de la función de cajero. */
public class DetalleCajero extends DetalleFuncion {

    private final BigDecimal limiteDevoluciones;

    public DetalleCajero(BigDecimal limiteDevoluciones) {
        if (limiteDevoluciones == null || limiteDevoluciones.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El límite de devoluciones no puede ser negativo.");
        }
        this.limiteDevoluciones = limiteDevoluciones;
    }

    @Override
    public TipoFuncion getTipoFuncion() { return TipoFuncion.CAJERO; }

    public BigDecimal getLimiteDevoluciones() { return limiteDevoluciones; }
}
