import java.math.BigDecimal;

/** Condiciones de la función de responsable de tienda. */
public class DetalleResponsableTienda extends DetalleFuncion {

    private final BigDecimal presupuestoCompras;

    public DetalleResponsableTienda(BigDecimal presupuestoCompras) {
        if (presupuestoCompras == null || presupuestoCompras.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El presupuesto no puede ser negativo.");
        }
        this.presupuestoCompras = presupuestoCompras;
    }

    @Override
    public TipoFuncion getTipoFuncion() { return TipoFuncion.RESPONSABLE_TIENDA; }

    public BigDecimal getPresupuestoCompras() { return presupuestoCompras; }
}
