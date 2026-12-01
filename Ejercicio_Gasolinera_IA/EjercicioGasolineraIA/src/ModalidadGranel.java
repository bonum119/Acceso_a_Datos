import java.math.BigDecimal;
import java.math.RoundingMode;

/** Productos a granel: kilos decimales múltiplos de la precisión de pesada. */
public class ModalidadGranel implements ModalidadVenta {

    private final BigDecimal precisionPesada;

    public ModalidadGranel(BigDecimal precisionPesada) {
        if (precisionPesada == null || precisionPesada.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La precisión de pesada debe ser mayor que cero.");
        }
        this.precisionPesada = precisionPesada;
    }

    public BigDecimal getPrecisionPesada() {
        return precisionPesada;
    }

    @Override
    public String getTipo() {
        return "GRANEL";
    }

    @Override
    public BigDecimal validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad en kilogramos debe ser positiva.");
        }
        BigDecimal[] division = cantidad.divideAndRemainder(precisionPesada);
        if (division[1].compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Cantidad " + cantidad
                    + " no compatible con la precisión de pesada " + precisionPesada);
        }
        return cantidad;
    }

    @Override
    public BigDecimal calcularImporte(BigDecimal cantidad, BigDecimal precioUnitario) {
        BigDecimal kilos = validarCantidad(cantidad);
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        return kilos.multiply(precioUnitario).setScale(2, RoundingMode.HALF_UP);
    }
}
