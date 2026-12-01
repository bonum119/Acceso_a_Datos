# Reglas de negocio: garantizadas y pendientes

Este documento relaciona cada regla del enunciado con **dónde queda recogida**.
Se distingue entre:

- **BD**: restricción declarativa de MySQL (PK, UNIQUE, NOT NULL, FK, CHECK).
- **TRIGGER**: comportamiento automático en MySQL (`02_triggers.sql`).
- **JAVA (fase 2)**: control adicional que habrá que implementar con transacciones.
- **JAVA (modelo)**: ya implementado en el dominio de esta fase 1.

No se presenta como automático nada que solo se cumpla porque los datos de
ejemplo sean correctos.

## 1. Reglas ya garantizadas

| Regla | Dónde | Evidencia |
|---|---|---|
| Código interno de estación único | BD: `UNIQUE(gasolinera.codigo_interno)` | `01_esquema.sql`; error E1 en `05_errores_esperados.sql` |
| Una estación ↔ una ficha de facturación; ficha no compartida | BD: `UNIQUE(configuracion_facturacion.gasolinera_id)` + `UNIQUE(codigo_configuracion)` + FK NOT NULL | E7; consulta A1 |
| Surtidor con estación destino obligatoria | BD: `surtidor.gasolinera_id NOT NULL` + FK | E6 |
| Código de equipo único global | BD: `UNIQUE(surtidor.codigo_equipo)` | `01_esquema.sql` |
| Número de surtidor único dentro de la estación (repetible entre estaciones) | BD: `UNIQUE(gasolinera_id, numero_visible)` | Datos: G-001 tiene 1,2,3 y G-002 tiene 1 (A1) |
| Estado de servicio acotado | BD: `CHECK estado_servicio IN (...)` con DEFAULT `ACTIVO` | `01_esquema.sql` |
| Empleado con número interno y documento únicos | BD: dos `UNIQUE` | `01_esquema.sql` |
| Un empleado no se supervisa a sí mismo | BD: `CHECK (supervisor_id IS NULL OR supervisor_id <> id)` | `01_esquema.sql` |
| Supervisión actual: como máximo un supervisor | BD: columna FK única por empleado; NULL permitido | A3 |
| Periodo de función con fin >= inicio | BD: `CHECK` en `asignacion_funcion` | `01_esquema.sql` |
| Detalle de función propio de una asignación | BD: `UNIQUE(asignacion_funcion_id)` en cada tabla de detalle | `01_esquema.sql` |
| Cliente registrado con código único | BD: `UNIQUE(cliente.codigo_cliente)` | E2 (análogo) y `01_esquema.sql` |
| Matrícula legacy única cuando está informada | BD: `UNIQUE(cliente.matricula)` (admite NULL) | `01_esquema.sql` |
| Contacto parcial permitido | BD: `email`, `telefono`, `direccion` admiten NULL; `nombre` obligatorio | Datos CLI-002/CLI-003/CLI-005 (A2) |
| Tarjeta con número único y un solo titular | BD: `UNIQUE(numero_tarjeta)` y `UNIQUE(cliente_id)` | E8 |
| Tarjeta sin titular permitida | BD: `cliente_id NULL`; CHECK exige `fecha_asignacion` solo si hay titular | A2 (TARJ-0003/0004) |
| Producto con referencia única y precio > 0 | BD: `UNIQUE(referencia_comercial)`, `CHECK(precio_venta_vigente > 0)` | E2, E10 |
| Modalidad estable acotada a dos valores | BD: `CHECK tipo_modalidad IN ('ENVASADO','GRANEL')` | `01_esquema.sql` |
| Formato de envase / precisión de pesada por subtipo | BD: tablas `producto_envasado` y `producto_granel` con FK UNIQUE; precisión > 0 | A5 |
| Producto retirado identificable | BD: `estado_comercializacion = 'RETIRADO'` permitido; FK desde líneas | REF-RET-01 en A5 |
| Proveedor con código y fiscal únicos | BD: dos `UNIQUE` | `01_esquema.sql` |
| Acuerdo proveedor-producto no duplicado | BD: `UNIQUE(proveedor_id, producto_id)` | E4 |
| Precio de compra > 0 y plazo >= 0 | BD: `CHECK` | `01_esquema.sql` |
| Campaña con fin >= inicio | BD: `CHECK(fecha_fin >= fecha_inicio)` | `01_esquema.sql` |
| Inscripción única cliente-campaña | BD: `UNIQUE(cliente_id, campana_id)` | E3 |
| Ticket único en la empresa | BD: `UNIQUE(venta.referencia_ticket)` | `01_esquema.sql` |
| Línea con orden único dentro del ticket | BD: `UNIQUE(venta_id, numero_linea)` | `01_esquema.sql` |
| Precio cobrado guardado en la línea | BD: `linea_venta.precio_unitario_aplicado` (no se recalcula) | B4 |
| Pagos: legacy vs cobro de venta diferenciados | BD: `tipo_pago` + `CHECK` de coherencia | E9; pagos legacy en A9 |
| Venta anónima permitida | BD: `venta.cliente_id NULL` | TCK-2026-0002 / 0005 (A9) |
| Estado de cobro acotado | BD: `CHECK estado_pago IN ('PENDIENTE_PAGO','PAGADA')` con DEFAULT | A9 |
| Devolución ligada a línea y empleado | BD: FKs NOT NULL | `01_esquema.sql` |
| Cantidad de devolución positiva e importe no negativo | BD: `CHECK` | `01_esquema.sql` |
| Mercancía apta para reventa registrada | BD: `apta_para_venta TINYINT(1) NOT NULL` | A10 |
| Incidencia con referencia única y estado acotado | BD: `UNIQUE` + `CHECK` + DEFAULT `ABIERTA` | A8 |
| Responsable de incidencia actual puede faltar | BD: `empleado_responsable_id NULL` | INC-001 (A8) |
| Historial de precios: solo cambios reales | TRIGGER: `AFTER UPDATE` con `IF NOT (OLD <=> NEW)` | B1, B2, B3 |
| Historial no se escribe en el alta | TRIGGER: solo `UPDATE`, no `INSERT` | `02_triggers.sql`, `03_datos.sql` |
| `ROLLBACK` elimina cambio y entrada histórica | TRIGGER + InnoDB (misma transacción) | B5 |
| Todas las tablas con PK entera autoincremental | BD: 24 tablas verificadas | `01_esquema.sql` |
| Cantidad según modalidad (enteros o precisión de pesada) | JAVA (modelo): `ModalidadEnvasado` / `ModalidadGranel` | Demo §1 |
| Importe `HALF_UP` a 2 decimales y precio cobrado inmutable | JAVA (modelo): `LineaVenta.getImporte()` usa el precio de la línea | Demo §2 y §3 |
| Número visible de surtidor no repetido en la estación | JAVA (modelo): `Gasolinera.addSurtidor` | Demo §4 |
| Funciones distintas simultáneas, sin solape del mismo tipo | JAVA (modelo): `Empleado.asignarFuncion` | Demo §5 |
| Sin ciclos directos/indirectos de supervisión | JAVA (modelo): `Empleado.setSupervisor` / `puedeSupervisar` | Demo §5 |
| Acuerdo proveedor-producto e inscripción cliente-campaña no duplicados | JAVA (modelo): `Proveedor.addAcuerdo` / `CampanaPromocional.inscribir` | Demo §6 y §7 |
| Venta `PAGADA` solo si hay líneas y la suma de cobros coincide | JAVA (modelo): `Venta.confirmarPago` | Demo §8 |
| Devolución ≤ cantidad de línea, calculada con el precio original | JAVA (modelo): `Devolucion` | Demo §8 |

> Las reglas marcadas como JAVA (modelo) están garantizadas **en memoria** por la
> demo; para garantizarlas con concurrencia y persistencia hay que llevarlas a
> las transacciones descritas en la sección 2.

## 2. Reglas pendientes de control adicional (fase 2)

| Regla | Por qué no basta BD/trigger | Tratamiento propuesto | Evidencia de la limitación |
|---|---|---|---|
| Alta atómica estación + ficha | `UNIQUE` impide ficha huérfana, pero no impide estación sin ficha si se confirman por separado; MySQL no tiene FKs diferidas | Servicio JDBC: `INSERT` estación + `INSERT` ficha en una sola transacción; `COMMIT` único | D1 en `04_comprobaciones.sql` |
| Estación con al menos un surtidor; no retirar el último | Restricción de agregación mínima | Transacción de alta/baja con `SELECT COUNT(*) ... FOR UPDATE` antes de borrar; opcional trigger `BEFORE DELETE` | D2 |
| Proveedor y producto no aislados por borrar el último acuerdo | Agregación mínima en M:N en ambos sentidos | Transacción que verifica que ambos siguen con >= 1 acuerdo antes de confirmar | D3 |
| No solapamiento del mismo tipo de función para un empleado | Java ya lo valida en memoria, pero UNIQUE no controla rangos de fechas ni concurrencia | Reutilizar `Empleado.asignarFuncion` dentro de una transacción con `SELECT ... FOR UPDATE` sobre las filas del empleado/tipo | D4 |
| Coherencia `tipo_funcion` ↔ tabla de detalle | MySQL no impone herencia | Servicio de dominio que crea la fila de detalle adecuada; opcional trigger de consistencia | `docs/modelo-relacional.md` §2.6 |
| Sin ciclos directos/indirectos de supervisión | Java ya recorre la cadena en memoria; CHECK solo ve un registro | Reutilizar `puedeSupervisar` antes del `UPDATE` con bloqueo de las filas implicadas | D5 |
| Modalidad inmutable del producto | Java ya no expone setter, pero CHECK no prohíbe cambiar `ENVASADO` a `GRANEL` desde SQL | No exponer `UPDATE` de `tipo_modalidad`; opcional trigger `BEFORE UPDATE` | §2.9 del modelo |
| Venta con al menos una línea al confirmarse | Conteo mínimo | Crear venta y líneas en la misma transacción y marcar estado solo si hay líneas | D7 (variante) |
| Venta `PAGADA` ⇔ `SUM(pagos) = importe_total` | Java ya lo valida en memoria; falta bloqueo y persistencia atómica | Transacción de cobro que sume con bloqueo y actualice el estado | D7 |
| Devoluciones acumuladas ≤ cantidad e importe de línea | Java valida una devolución sobre la línea; falta la suma histórica concurrente | `SELECT ... FOR UPDATE` sobre `linea_venta`, sumar devoluciones y validar cantidad/importe antes de insertar | D6 |
| No editar/borrar entradas del historial de precios | BD no distingue usuario de aplicación | No exponer operaciones; revocar `UPDATE`/`DELETE` al usuario de aplicación | §4 del modelo |
| No modificar líneas de ventas cerradas | Regla de negocio | Control en aplicación; trigger opcional propuesto como ampliación | D7 / enunciado |

## 3. Cómo se harán las altas conjuntas en la fase 2

- **Estación + configuración + surtidores**: una transacción; la configuración se
  inserta antes del `COMMIT`, y se exige al menos un surtidor antes de confirmar.
- **Proveedor + producto + acuerdo**: transacción que inserta proveedor, producto,
  sus filas de subtipo y el acuerdo; se verifica que ninguno quede sin acuerdo.
- **Empleado + asignaciones**: la identidad se crea primero; las funciones se
  añaden después, permitiendo temporalmente empleados sin funciones.
- **Cobro de venta**: líneas → pagos → comprobación de suma → estado `PAGADA`.
- **Devolución**: bloqueo de la línea, validación acumulada e inserción; el
  reintegro va en `devolucion`, nunca en `pago`.

## 4. Evidencias disponibles en esta fase

- `sql/01_esquema.sql`: 24 tablas, todas con PK `id` autoincremental y FKs.
- `sql/02_triggers.sql`: trigger de precios con condición `OLD <> NEW`.
- `sql/03_datos.sql`: datos de ejemplo con totales de venta coherentes
  (11.90 / 7.50 / 24.00 / 22.45 / 5.60) y al menos 11 líneas.
- `sql/04_comprobaciones.sql`: secciones A (datos) y B (trigger y rollback).
- `sql/05_errores_esperados.sql`: E1–E10 para UNIQUE, FK y CHECK.
- `DemoModalidadesProducto.java`: comprobaciones Java de modalidades, precio,
  funciones, estación, campaña, acuerdo, cobro y devolución (incluye rechazos).
- `GestorArchivosCSV` / `GestorArchivosJSON`: lectura y escritura verificadas de
  4 clientes y 4 pagos legacy sin cambios de formato.

> Nota: en el entorno de desarrollo no hay servidor MySQL instalado, por lo que
> las evidencias son los propios scripts y sus resultados esperados documentados.
> La ejecución real contra MySQL queda registrada cuando se disponga de servidor.
