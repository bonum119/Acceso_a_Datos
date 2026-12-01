# Tres operaciones JDBC previstas para la fase 2

No están implementadas: esta fase solo prepara el esquema, el trigger y el
modelo de dominio. Se describen con entradas, reglas y esquema de transacción
para que la futura capa JDBC tenga un contrato claro. **Ninguna desactiva
claves foráneas** y ninguna inserta historial de precios desde Java.

## Operación 1 — Alta atómica de estación + ficha + surtidores

**Entradas**: `codigoInterno`, `nombreComercial`, `direccion`, `telefono`,
`fechaApertura`, `codigoConfiguracion`, `serieTickets`, `textoPie` y una lista no
vacía de surtidores (`codigoEquipo`, `numeroVisible`, `tipoCombustible`).

**Por qué necesita transacción**: `configuracion_facturacion.gasolinera_id` es
`UNIQUE`, pero una estación sin ficha sería válida a nivel de BD. La regla
"toda estación tiene ficha y al menos un surtidor" es de agregación mínima;
MySQL no tiene FKs diferidas.

**Secuencia prevista** (`autocommit=false`):

1. `INSERT INTO gasolinera (...)` → recuperar `LAST_INSERT_ID()`.
2. `INSERT INTO configuracion_facturacion (gasolinera_id, ...)` con ese ID.
3. `INSERT INTO surtidor (...)` para cada elemento; validar en Java que no haya
   `numeroVisible` repetido antes de enviarlos.
4. `COMMIT`. Ante cualquier error, `ROLLBACK` de los tres bloques.

**Evidencia de la limitación**: `04_comprobaciones.sql`, caso D1.

## Operación 2 — Confirmación de cobro de una venta

**Entradas**: `ventaId` y una lista de cobros (`importe`, `medioPago`,
`clienteId` opcional), todos con `tipo_pago = 'COBRO_VENTA'`.

**Por qué necesita transacción**: `venta.estado_pago` solo está acotado por un
CHECK. Que `SUM(pago.importe) = venta.importe_total` y que exista al menos una
línea son reglas dinámicas: dos cobros concurrentes podrían sumar distinto si se
leyera sin bloqueo.

**Secuencia prevista**:

1. `SELECT importe_total, estado_pago FROM venta WHERE id = ? FOR UPDATE`.
2. `SELECT COUNT(*) FROM linea_venta WHERE venta_id = ?` y exigir `> 0`.
3. `INSERT INTO pago (...)` por cada cobro.
4. `SELECT COALESCE(SUM(importe),0) FROM pago WHERE venta_id = ?
   AND tipo_pago = 'COBRO_VENTA'`; comparar con `importe_total` usando
   `BigDecimal` (no `double`).
5. `UPDATE venta SET estado_pago = 'PAGADA' WHERE id = ?` solo si coincide;
   si no, `ROLLBACK`. Si ya estaba `PAGADA`, rechazar cobros nuevos.

Los pagos antiguos de repostaje conviven con `tipo_pago='REPOSTAJE_LEGACY'` y
**no** entran en la suma. El esquema ya distingue los dos tipos con un CHECK de
coherencia (`05_errores_esperados.sql`, E9).

**Evidencia de la limitación**: `04_comprobaciones.sql`, caso D7.

## Operación 3 — Registro de devolución acumulada

**Entradas**: `lineaVentaId`, `empleadoId`, `cantidad`, `motivo`,
`apta_para_venta`.

**Por qué necesita transacción**: una sola devolución puede ser válida y varias
acumuladas superar la cantidad o el importe de la línea. Hay que sumar el
histórico y bloquear la línea para evitar dos devoluciones concurrentes que
cien por separado.

**Secuencia prevista**:

1. `SELECT cantidad, precio_unitario_aplicado, importe_linea
   FROM linea_venta WHERE id = ? FOR UPDATE`.
2. `SELECT COALESCE(SUM(cantidad),0), COALESCE(SUM(importe_reintegrado),0)
   FROM devolucion WHERE linea_venta_id = ?`.
3. Validar en Java con `BigDecimal` que la nueva cantidad no excede la comprada
   y que `importeReintegrado` usa **el precio de la línea**, no el catálogo.
   La modalidad del producto vuelve a validar enteros o precisión de pesada.
4. `INSERT INTO devolucion (...)` con `importe_reintegrado` no negativo.
5. `COMMIT`. El reintegro va en `devolucion`, nunca en `pago`.

**Evidencia de la limitación**: `docs/reglas-negocio.md` §2, caso D6.

## Notas comunes

- Todas usarán `Connection` con `autocommit=false` y `try-with-resources`;
  `PreparedStatement` para todos los valores.
- No se usa `SET FOREIGN_KEY_CHECKS = 0` en ningún momento.
- Los IDs se obtienen con `AUTO_INCREMENT`; Java no los inventa. Los objetos
  legacy siguen usando `max + 1` solo en memoria/CSV/JSON.
- El trigger `trg_producto_historial_precio_au` se dispara cuando la operación 2
  o cualquier mantenedor de catálogo ejecute un `UPDATE` de precio; Java no
  inserta en `historial_precio_producto`.
