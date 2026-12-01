# Modelo relacional - Fase 1

Borrador del diseño relacional para la ampliación MySQL. No incluye diagrama ER; se documenta mediante tablas y notación textual.

## 1. Convenciones

| Aspecto | Decisión |
|---|---|
| Motor | MySQL 8.x, InnoDB, `utf8mb4`, `utf8mb4_spanish_ci` (o `_unicode_ci`, a fijar en `01_esquema.sql`). |
| PK técnica | Todas las tablas tienen `id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY`. |
| Referencias de negocio | Se conservan como columnas con `UNIQUE`, `NOT NULL` o restricciones según el caso; no son PK. |
| Dinero | `DECIMAL(12,2)` para importes/precios. Redondeo monetario: **HALF_UP a 2 decimales** (criterio común; se aplicará igual en Java y en comprobaciones). |
| Cantidades | `DECIMAL(12,3)` para cantidades a granel; `INT UNSIGNED` para unidades envasadas. La validez por modalidad se controla en Java y, donde sea posible, con CHECK. |
| Fechas/horas | `DATE` para fechas sin hora; `DATETIME(2)` para instantes de negocio (ventas, pagos, devoluciones, incidencias, historial). |
| Booleanos | `TINYINT(1)` con `0/1`. |
| Borrado lógico | No se usa por defecto; los registros con trazabilidad (productos retirados, ventas, devoluciones, historial) no se borran en operación ordinaria. |
| Nombres | `snake_case`, singular para tablas (`producto`, `venta`, `linea_venta`). |

## 2. Catálogo de tablas

### 2.1 `gasolinera`

**Finalidad**: estación de servicio gestionada por la empresa.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `codigo_interno` | VARCHAR(20) | No | - | UNIQUE. Referencia de negocio. |
| `nombre_comercial` | VARCHAR(120) | No | - |  |
| `direccion` | VARCHAR(255) | No | - |  |
| `telefono` | VARCHAR(30) | No | - |  |
| `fecha_apertura` | DATE | No | - |  |

**Relaciones**: 1:1 con `configuracion_facturacion`; 1:N con `surtidor`, `empleado`, `venta`, `incidencia`.

**Reglas**: código único (BD). Alta con configuración atómica (transacción/aplicación; ver §4).

### 2.2 `configuracion_facturacion`

**Finalidad**: ficha de configuración de emisión de tickets por estación. No son datos fiscales comunes.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `gasolinera_id` | INT UNSIGNED | No | - | FK `gasolinera(id)`, UNIQUE. Garantiza 1:1 y pertenencia a una estación. |
| `codigo_configuracion` | VARCHAR(30) | No | - | UNIQUE. Identificador usado por soporte. |
| `serie_tickets` | VARCHAR(20) | No | - |  |
| `siguiente_numero_ticket` | INT UNSIGNED | No | - | > 0. |
| `texto_pie` | VARCHAR(500) | No | - |  |

**FK**: `gasolinera_id` -> `gasolinera(id)`. `ON DELETE RESTRICT ON UPDATE CASCADE`.

**Reglas**: una ficha por estación y una estación por ficha (BD por UNIQUE+NOT NULL). No compartir ficha (BD). Alta atómica estación+ficha (transacción).

### 2.3 `surtidor`

**Finalidad**: equipo de dispensación registrado en una estación.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `gasolinera_id` | INT UNSIGNED | No | - | FK `gasolinera(id)`. |
| `codigo_equipo` | VARCHAR(30) | No | - | UNIQUE global en la empresa. |
| `numero_visible` | INT UNSIGNED | No | - | Número visible dentro de la estación. |
| `tipo_combustible` | VARCHAR(40) | No | - | Catálogo simple por ahora; puede normalizarse después. |
| `estado_servicio` | VARCHAR(20) | No | `ACTIVO` | Ej.: `ACTIVO`, `AVERIADO`, `FUERA_SERVICIO`. |

**FK**: `gasolinera_id` -> `gasolinera(id)`. `ON DELETE RESTRICT ON UPDATE CASCADE`.

**Restricciones**: `UNIQUE(gasolinera_id, numero_visible)`. `UNIQUE(codigo_equipo)`.

**Reglas**: no registrar surtidor sin destino (NOT NULL FK). No retirar último surtidor (aplicación/transacción/trigger de conteo; ver §4).

### 2.4 `empleado`

**Finalidad**: identidad laboral del empleado. Conserva identidad y antigüedad aunque cambie estación o funciones.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `gasolinera_id` | INT UNSIGNED | No | - | FK estación de adscripción actual. |
| `supervisor_id` | INT UNSIGNED | Sí | NULL | FK autorreferencia a `empleado(id)`. |
| `numero_interno` | VARCHAR(20) | No | - | UNIQUE. |
| `documento_identidad` | VARCHAR(20) | No | - | UNIQUE. Referencia de negocio habitual. |
| `nombre` | VARCHAR(120) | No | - |  |
| `datos_contacto` | VARCHAR(255) | Sí | NULL | Simplificado en fase 1; puede detallarse. |
| `fecha_incorporacion` | DATE | No | - | No cambia con reasignaciones. |

**FKs**: `gasolinera_id` -> `gasolinera(id)` RESTRICT; `supervisor_id` -> `empleado(id)` RESTRICT/SET NULL a decidir (RESTRICT recomendado para no perder supervisión silenciosamente).

**Restricciones**: CHECK `supervisor_id IS NULL OR supervisor_id <> id`.

**Reglas**: supervisión actual única (FK simple). Ciclos de supervisión no garantizables solo con FK/CHECK simple (aplicación/transacción/trigger). Cambios de adscripción no alteran ventas anteriores porque `venta.empleado_id` y `venta.gasolinera_id` se guardan en la venta.

### 2.5 `asignacion_funcion`

**Finalidad**: periodo de desempeño de una función por empleado. Base del historial de funciones.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `empleado_id` | INT UNSIGNED | No | - | FK `empleado(id)`. |
| `tipo_funcion` | VARCHAR(30) | No | - | `CAJERO`, `EXPENDEDOR`, `RESPONSABLE_TIENDA`, `JEFE_ESTACION`; extensible. |
| `fecha_inicio` | DATE | No | - |  |
| `fecha_fin` | DATE | Sí | NULL | NULL = vigente. |

**FK**: `empleado_id` -> `empleado(id)` ON DELETE RESTRICT.

**Restricciones**: CHECK `fecha_fin IS NULL OR fecha_fin >= fecha_inicio`. Índice `(empleado_id, tipo_funcion, fecha_inicio)`.

**Reglas**: no solapamiento de la misma función para la misma persona (no cubierto por UNIQUE simple; requiere trigger/validación transaccional). Funciones diferentes simultáneas permitidas. Historial intacto (no borrar/editar en operación ordinaria; control de aplicación).

### 2.6 Tablas de detalle por función

Todas con PK autoincremental propia y FK UNIQUE a `asignacion_funcion`.

#### `asignacion_cajero`
| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `asignacion_funcion_id` | INT UNSIGNED | No | FK UNIQUE -> `asignacion_funcion(id)` |
| `limite_devoluciones` | DECIMAL(12,2) | No | >= 0 |

#### `asignacion_expendedor`
| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `asignacion_funcion_id` | INT UNSIGNED | No | FK UNIQUE -> `asignacion_funcion(id)` |
| `numero_acreditacion` | VARCHAR(40) | No |  |
| `caducidad_acreditacion` | DATE | No |  |

#### `asignacion_responsable_tienda`
| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `asignacion_funcion_id` | INT UNSIGNED | No | FK UNIQUE -> `asignacion_funcion(id)` |
| `presupuesto_compras` | DECIMAL(12,2) | No | >= 0 |

#### `asignacion_jefe_estacion`
| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `asignacion_funcion_id` | INT UNSIGNED | No | FK UNIQUE -> `asignacion_funcion(id)` |
| `nivel_autorizacion` | VARCHAR(30) | No |  |

**Nota de diseño**: el tipo en `asignacion_funcion` y la fila en la tabla de detalle deben ser coherentes. MySQL no impone herencia; se controlará en aplicación/transacción. Alternativa futura: triggers de consistencia.

### 2.7 `cliente`

**Finalidad**: cliente registrado. Las compras anónimas no crean cliente.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `codigo_cliente` | VARCHAR(30) | No | - | UNIQUE. Referencia de negocio. |
| `nombre` | VARCHAR(120) | No | - |  |
| `email` | VARCHAR(120) | Sí | NULL | Opcional; criterio: puede faltar si hay teléfono u otro contacto. |
| `telefono` | VARCHAR(30) | Sí | NULL | Opcional. |
| `direccion` | VARCHAR(255) | Sí | NULL | Opcional. |
| `matricula` | VARCHAR(15) | Sí | NULL | **Compatibilidad legacy**. Matrícula usada por el ejercicio CSV/JSON antiguo; UNIQUE cuando está informada. |

**Regla de contacto**: “No es obligatorio facilitar todos los medios de contacto”. Criterio propuesto: al menos nombre y código obligatorios; email/teléfono/dirección opcionales, pero se recomienda CHECK suave o validación de aplicación para exigir al menos un medio de contacto. Se documentará la decisión final en esquema.

### 2.8 `tarjeta_fidelizacion`

**Finalidad**: tarjeta de fidelización, puede existir sin titular.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `cliente_id` | INT UNSIGNED | Sí | NULL | FK `cliente(id)`, UNIQUE. NULL = sin asignar. |
| `numero_tarjeta` | VARCHAR(40) | No | - | UNIQUE. Referencia de negocio. |
| `fecha_emision` | DATE | No | - |  |
| `fecha_asignacion` | DATE | Sí | NULL | Obligatoria si hay cliente; NULL si no hay cliente. |

**FK**: `cliente_id` -> `cliente(id)` ON DELETE RESTRICT ON UPDATE CASCADE.

**Restricciones**: CHECK `(cliente_id IS NULL AND fecha_asignacion IS NULL) OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL)`.

### 2.9 `producto`

**Finalidad**: producto del catálogo, con modalidad estable.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `referencia_comercial` | VARCHAR(40) | No | - | UNIQUE. |
| `descripcion` | VARCHAR(255) | No | - |  |
| `precio_venta_vigente` | DECIMAL(12,2) | No | - | > 0. |
| `estado_comercializacion` | VARCHAR(20) | No | `ACTIVO` | `ACTIVO`, `RETIRADO`. |
| `tipo_modalidad` | VARCHAR(20) | No | - | `ENVASADO` o `GRANEL`. Estable. |

**Restricciones**: CHECK `precio_venta_vigente > 0`. CHECK `tipo_modalidad IN ('ENVASADO','GRANEL')`.

**Reglas**: cambio real de precio dispara trigger historial (§3). No modificar/borrar historial por operaciones ordinarias (app/permisos). Modalidad estable (app/trigger).

### 2.10 `producto_envasado`

| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `producto_id` | INT UNSIGNED | No | FK UNIQUE -> `producto(id)` |
| `formato_envase` | VARCHAR(80) | No | Ej. botella 1L, lata 330ml. |

### 2.11 `producto_granel`

| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `producto_id` | INT UNSIGNED | No | FK UNIQUE -> `producto(id)` |
| `precision_pesada` | DECIMAL(12,3) | No | > 0; ej. 0.001 kg, 0.100 kg. |

**Regla**: coherencia `producto.tipo_modalidad` con existencia de fila en subtipo (aplicación/transacción).

### 2.12 `proveedor`

**Finalidad**: proveedor con acuerdo de suministro vigente/registrado.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `codigo_interno` | VARCHAR(30) | No | - | UNIQUE. |
| `identificacion_fiscal` | VARCHAR(30) | No | - | UNIQUE. |
| `razon_social` | VARCHAR(150) | No | - |  |
| `datos_contacto` | VARCHAR(255) | No | - | Obligatorio por utilidad operativa; ajustar si se decide. |

**Reglas**: todo proveedor registrado debe suministrar al menos un producto (transacción/aplicación). No eliminar último acuerdo dejando proveedor aislado.

### 2.13 `acuerdo_suministro`

**Finalidad**: relación proveedor-producto con condiciones de suministro.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `proveedor_id` | INT UNSIGNED | No | - | FK `proveedor(id)`. |
| `producto_id` | INT UNSIGNED | No | - | FK `producto(id)`. |
| `referencia_proveedor` | VARCHAR(60) | No | - | Referencia usada por el proveedor. |
| `precio_compra_acordado` | DECIMAL(12,2) | No | - | > 0. |
| `plazo_entrega_habitual_dias` | INT UNSIGNED | No | - | Días naturales/hábiles a definir; entero >= 0. |

**FKs**: RESTRICT en borrado/actualización protegida.

**Restricciones**: `UNIQUE(proveedor_id, producto_id)` para evitar duplicar el mismo acuerdo vigente. Opcional `UNIQUE(proveedor_id, referencia_proveedor)` si se decide.

**Reglas**: todo producto debe tener al menos un proveedor; no eliminar último acuerdo dejando producto aislado. Alta conjunta o transaccional.

### 2.14 `campana_promocional`

| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `codigo_campana` | VARCHAR(30) | No | UNIQUE |
| `nombre` | VARCHAR(120) | No |  |
| `descripcion` | VARCHAR(500) | Sí | NULL permitido si se desea; revisar. |
| `fecha_inicio` | DATE | No |  |
| `fecha_fin` | DATE | No | CHECK >= fecha_inicio |

### 2.15 `inscripcion_campana`

**Finalidad**: inscripción de cliente registrado en campaña.

| Columna | Tipo | Nulo | Restricciones |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `cliente_id` | INT UNSIGNED | No | FK `cliente(id)` |
| `campana_id` | INT UNSIGNED | No | FK `campana_promocional(id)` |
| `fecha_inscripcion` | DATE | No |  |

**Restricciones**: `UNIQUE(cliente_id, campana_id)`. FKs RESTRICT.

### 2.16 `venta`

**Finalidad**: venta de tienda registrada en una estación.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `gasolinera_id` | INT UNSIGNED | No | - | FK estación donde se realiza. |
| `empleado_id` | INT UNSIGNED | No | - | FK empleado que la registra. |
| `cliente_id` | INT UNSIGNED | Sí | NULL | NULL = venta anónima. |
| `referencia_ticket` | VARCHAR(40) | No | - | UNIQUE global. |
| `fecha_hora` | DATETIME(2) | No | - |  |
| `estado_pago` | VARCHAR(20) | No | `PENDIENTE_PAGO` | `PENDIENTE_PAGO`, `PAGADA`, u otro estado justificado. |
| `importe_total` | DECIMAL(12,2) | No | - | Total calculado de líneas; > 0. |

**FKs**: todas RESTRICT. No se borra venta con trazabilidad.

**Reglas**: al menos una línea al confirmar registro (transacción). Venta pagada => suma pagos = importe_total (transacción/aplicación). Líneas no modificables tras cierre/pago (control futuro; trigger opcional propuesto en enunciado).

### 2.17 `linea_venta`

**Finalidad**: línea de ticket de una venta.

| Columna | Tipo | Nulo | Restricciones / notas |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `venta_id` | INT UNSIGNED | No | FK `venta(id)` |
| `producto_id` | INT UNSIGNED | No | FK `producto(id)` |
| `numero_linea` | INT UNSIGNED | No | Orden en ticket, no se repite dentro de venta. |
| `cantidad` | DECIMAL(12,3) | No | > 0. La validez por modalidad se valida en Java/negocio. |
| `precio_unitario_aplicado` | DECIMAL(12,2) | No | > 0. Precio realmente cobrado. |
| `importe_linea` | DECIMAL(12,2) | No | > 0. Cantidad x precio, redondeado. |

**Restricciones**: `UNIQUE(venta_id, numero_linea)`. CHECKs básicos de positividad.

**Reglas**: precio aplicado no se recalcula ante cambios de catálogo. No borrar/modificar en ventas cerradas.

### 2.18 `pago`

**Finalidad**: cobros registrados. Integra el legacy de repostaje y los cobros de venta de tienda.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `tipo_pago` | VARCHAR(20) | No | - | `REPOSTAJE_LEGACY`, `COBRO_VENTA`. |
| `venta_id` | INT UNSIGNED | Sí | NULL | FK `venta(id)`. Obligatorio si `COBRO_VENTA`. |
| `cliente_id` | INT UNSIGNED | Sí | NULL | FK `cliente(id)`. Usado por legacy; en venta puede inferirse, pero se mantiene por compatibilidad/trazabilidad. |
| `fecha_hora` | DATETIME(2) | No | - | Legacy tenía `DATE`; al migrar se puede usar hora 00:00:00.00. |
| `importe` | DECIMAL(12,2) | No | - | > 0. |
| `medio_pago` | VARCHAR(30) | Sí | NULL | Obligatorio en cobro venta; en legacy puede ser NULL/desconocido. |
| `litros` | DECIMAL(12,3) | Sí | NULL | Solo legacy repostaje. |
| `combustible` | VARCHAR(40) | Sí | NULL | Solo legacy repostaje. |

**FKs**: `venta_id` -> `venta(id)` RESTRICT; `cliente_id` -> `cliente(id)` RESTRICT.

**Restricciones**: CHECK coherencia por tipo (p.ej. `COBRO_VENTA` requiere `venta_id` y `medio_pago`; `REPOSTAJE_LEGACY` no requiere `venta_id`).

**Compatibilidad legacy**: el `Pago` Java actual tiene `idCliente String`, `fecha LocalDate`, `importe double`, `litros double`, `combustible String`. La migración/importación debe conservar estos valores. No se reinterpretan como cobros de venta. Los CSV/JSON antiguos siguen siendo de repostaje.

### 2.19 `devolucion`

**Finalidad**: devolución de productos de una línea de venta pagada.

| Columna | Tipo | Nulo | Restricciones / notas |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK |
| `linea_venta_id` | INT UNSIGNED | No | FK `linea_venta(id)`. |
| `empleado_id` | INT UNSIGNED | No | FK `empleado(id)` que acepta. |
| `cantidad` | DECIMAL(12,3) | No | > 0. |
| `motivo` | VARCHAR(255) | No |  |
| `fecha_hora` | DATETIME(2) | No |  |
| `importe_reintegrado` | DECIMAL(12,2) | No | >= 0, calculado desde precio aplicado. |
| `apta_para_venta` | TINYINT(1) | No | 0/1. |

**FKs**: RESTRICT.

**Reglas**: no superar cantidad comprada ni importe de línea considerando devoluciones acumuladas (transacción/aplicación; ver §4). No borrar/modificar línea original. Reintegro separado de pagos.

### 2.20 `incidencia`

**Finalidad**: incidencia operativa de una estación.

| Columna | Tipo | Nulo | Default | Restricciones / notas |
|---|---|---|---|---|
| `id` | INT UNSIGNED AI | No | - | PK. |
| `gasolinera_id` | INT UNSIGNED | No | - | FK `gasolinera(id)`. |
| `empleado_responsable_id` | INT UNSIGNED | Sí | NULL | FK `empleado(id)`. Responsable actual. |
| `referencia_incidencia` | VARCHAR(40) | No | - | UNIQUE. |
| `descripcion` | VARCHAR(500) | No | - |  |
| `fecha_hora_apertura` | DATETIME(2) | No | - |  |
| `estado` | VARCHAR(20) | No | `ABIERTA` | Ej. ABIERTA, EN_PROCESO, CERRADA. |

**Reglas**: responsable actual es único por el modelo (una FK). Puede ser NULL. No confundir con supervisor ni función.

### 2.21 `historial_precio_producto`

**Finalidad**: registro automático de cambios reales de precio.

| Columna | Tipo | Nulo | Restricciones / notas |
|---|---|---|---|
| `id` | INT UNSIGNED AI | No | PK. |
| `producto_id` | INT UNSIGNED | No | FK `producto(id)`. |
| `precio_anterior` | DECIMAL(12,2) | No | > 0. |
| `precio_nuevo` | DECIMAL(12,2) | No | > 0. |
| `fecha_hora_cambio` | DATETIME(2) | No | Momento del cambio. |

**FK**: `producto_id` -> `producto(id)` RESTRICT.

**Reglas**: poblado solo por trigger; sin edición/borrado ordinario por aplicación.

## 3. Trigger obligatorio

**Trigger**: `trg_producto_historial_precio_au` (nombre orientativo), `AFTER UPDATE ON producto`, `FOR EACH ROW`.

**Condición**: solo si `NOT (OLD.precio_venta_vigente <=> NEW.precio_venta_vigente)` es **verdadero**, es decir, si el precio realmente cambia. En DECIMAL, `OLD.precio_venta_vigente <> NEW.precio_venta_vigente` es suficiente.

**Acción**: insertar en `historial_precio_producto(producto_id, precio_anterior, precio_nuevo, fecha_hora_cambio)` valores `OLD.id`, `OLD.precio_venta_vigente`, `NEW.precio_venta_vigente`, `NOW(2)`/`CURRENT_TIMESTAMP(2)`.

**No se dispara**: alta inicial (`INSERT`), actualización con mismo precio, cambios en descripción u otros campos.

**Transacciones**: al ser trigger sobre tabla InnoDB en la misma transacción, si se hace `ROLLBACK`, el cambio de precio y la fila de historial se deshacen.

## 4. Reglas no cubiertas solo por BD

| Regla | Por qué no basta BD | Tratamiento propuesto |
|---|---|---|
| Alta atómica gasolinera + configuración | FK 1:1 en configuración impide config huérfana, pero no impide gasolinera sin config si se confirma por separado; MySQL no tiene FKs diferidas. | Transacción única de alta en servicio Java/JDBC. Alternativa: procedimiento almacenado transaccional. |
| Gasolinera debe tener >=1 surtidor; no retirar último | Restricción de agregación mínima. | Transacción de alta/baja; verificar conteo antes de confirmar. Trigger BEFORE DELETE en surtidor podría comprobar, con cuidado de bloqueo. |
| Proveedor/producto no aislados por último acuerdo | Agregación mínima bidireccional en M:N. | Transacción de alta y de eliminación de acuerdo; comprobar que proveedor y producto quedan con >=1 acuerdo. |
| No solapamiento de misma función para misma persona | UNIQUE no cubre rangos temporales. | Validación transaccional con `SELECT ... FOR UPDATE` sobre asignaciones del empleado/tipo. Trigger posible pero delicado. |
| Ciclos de supervisión | Requiere cierre transitivo. | Validación en aplicación al asignar supervisor; recorrer cadena hasta NULL detectando repetición. |
| Coherencia tipo_funcion / subtipo | Herencia no nativa en MySQL. | Servicio de aplicación; opcional trigger de consistencia. |
| Modalidad estable de producto | No hay CHECK que impida cambio de tipo con datos históricos. | Prohibir UPDATE de `tipo_modalidad` en aplicación; opcional trigger. |
| Venta tiene >=1 línea al registrarse | Conteo mínimo al confirmar. | Crear venta + líneas en transacción; confirmar estado solo si hay líneas. |
| Venta pagada = suma pagos | Agregación dinámica. | Transacción de cobro; validar suma antes de marcar `PAGADA`. |
| Devoluciones acumuladas no superan línea | Suma histórica por línea. | Transacción con `SELECT ... FOR UPDATE` sobre línea y suma de devoluciones. |
| No editar/borrar historial de precios | Permiso/operación. | No exponer operaciones; revocar permisos de UPDATE/DELETE en tabla de historial al usuario de aplicación. |
| Líneas de ventas cerradas no modificables | Regla de negocio. | Rechazo en aplicación; trigger opcional futuro, como indica el enunciado. |

## 5. Compatibilidad con el modelo legacy

- `Cliente` legacy se mapea a `cliente` (añadiendo `codigo_cliente` y contactos opcionales; se mantendrá compatibilidad de importación CSV/JSON).
- `Pago` legacy de repostaje se mapea a `pago` con `tipo_pago='REPOSTAJE_LEGACY'`, sin `venta_id`, con `litros` y `combustible`.
- Los ficheros CSV/JSON actuales no se reinterpretan como cobros de venta.
- La interfaz `GestorArchivos` y sus implementaciones deberán evolucionar con cuidado; se documentará en Paso 5.