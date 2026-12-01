import java.math.BigDecimal;

/**
 * Estrategia de venta de un producto. Centraliza las decisiones de cantidad e
 * importe para que la línea de ticket no tenga que distinguir modalidades.
 */
public interface ModalidadVenta {

    /** Nombre persistido en producto.tipo_modalidad. */
    String getTipo();

    /** Valida la cantidad según la modalidad y devuelve la cantidad normalizada. */
    BigDecimal validarCantidad(BigDecimal cantidad);

    /** Calcula el importe aplicando redondeo monetario común HALF_UP a 2 decimales. */
    BigDecimal calcularImporte(BigDecimal cantidad, BigDecimal precioUnitario);
}
