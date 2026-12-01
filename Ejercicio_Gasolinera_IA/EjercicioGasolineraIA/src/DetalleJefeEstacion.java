/** Condiciones de la función de jefe de estación. */
public class DetalleJefeEstacion extends DetalleFuncion {

    private final String nivelAutorizacion;

    public DetalleJefeEstacion(String nivelAutorizacion) {
        if (nivelAutorizacion == null || nivelAutorizacion.isBlank()) {
            throw new IllegalArgumentException("El nivel de autorización es obligatorio.");
        }
        this.nivelAutorizacion = nivelAutorizacion;
    }

    @Override
    public TipoFuncion getTipoFuncion() { return TipoFuncion.JEFE_ESTACION; }

    public String getNivelAutorizacion() { return nivelAutorizacion; }
}
