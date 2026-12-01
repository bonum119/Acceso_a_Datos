import java.math.BigDecimal;
import java.math.RoundingMode;

/** Productos envasados: unidades completas, importe con HALF_UP a 2 decimales. */
public class ModalidadEnvasado implements ModalidadVenta {

    @Override
    public String getTipo() {
        return "ENVASADO";
    }

    @Override
    public BigDecimal validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad en unidades debe ser positiva.");
        }
        BigDecimal normalizada = cantidad.stripTrailingZeros();
        if (normalizada.scale() > 0) {
            throw new IllegalArgumentException(
                    "Un producto envasado solo admite unidades completas: " + cantidad);
        }
        return normalizada;
    }

    @Override
    public BigDecimal calcularImporte(BigDecimal cantidad, BigDecimal precioUnitario) {
        BigDecimal unidades = validarCantidad(cantidad);
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        return unidades.multiply(precioUnitario).setScale(2, RoundingMode.HALF_UP);
    }
}
