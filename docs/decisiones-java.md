# Decisiones del modelo Java y su correspondencia con MySQL

Este documento justifica el modelo de dominio ampliado y explica por qué **no**
hay JDBC en las clases de negocio. Es la respuesta Java ↔ MySQL de la fase 1.

## 1. Resumen

- El proyecto tiene **41 ficheros `.java`**, de los que **32 son clases/enums de
  dominio** (sin contar `Main`, `ConsolaUI`, `Migrador`, `GasolineraGestor`,
  los gestores de archivos, `GestorMySQL` ni la demo). Cumple la referencia de
  más de 15 clases.
- El dominio **no importa `java.sql.*`**. La única clase con JDBC es
  `GestorMySQL.java`, que pertenece a la capa de persistencia legacy.
- Los importes y cantidades nuevos usan `BigDecimal` con redondeo
  `HALF_UP` a 2 decimales. `double` solo permanece en `Pago` por compatibilidad
  con CSV/JSON antiguos.
- La demo `DemoModalidadesProducto` ejercita las reglas en memoria. No guarda
  nada en MySQL; el historial de precios lo genera MySQL con el trigger.

## 2. Estrategia de modalidad: composición, no herencia de `Producto`

`Producto` tiene un campo `ModalidadVenta` (estrategia). Hay dos
implementaciones:

| Modalidad | Cantidad válida | Importe |
|---|---|---|
| `ModalidadEnvasado` | unidades completas positivas | `unidades × precio`, `HALF_UP(2)` |
| `ModalidadGranel` | kilogramos positivos múltiplos de la precisión de pesada | `kg × precio`, `HALF_UP(2)` |

**¿Por qué no `ProductoEnvasado extends Producto` y `ProductoGranel extends Producto`?**
Porque la diferencia está en el *comportamiento de venta*, no en la identidad
del producto. Con herencia, cada línea de ticket tendría que hacer `instanceof`
para calcular; con estrategia, `LineaVenta` llama a `producto.calcularImporte(...)`
y desconoce el subtipo. Además, MySQL ya guarda la modalidad en una columna
CHECK (`ENVASADO`/`GRANEL`) y los atributos específicos en tablas 1:1
(`producto_envasado`, `producto_granel`): un único `Producto` se mapea limpiamente
a `producto` + la tabla de detalle correspondiente.

La modalidad es **inmutable**: `Producto` no expone `setModalidad`. El precio sí
puede cambiar con `setPrecioVenta`, pero las líneas guardan
`precioUnitarioAplicado`, por lo que los tickets antiguos no se recalculan.

## 3. Funciones laborales: herencia solo en el detalle

`Empleado` conserva la identidad laboral aunque cambie de estación
(`cambiarAdscripcion`). Cada periodo de trabajo es una `AsignacionFuncion` con
`fechaInicio`, `fechaFin` (nulo = vigente) y un `DetalleFuncion`:

- `DetalleCajero` — límite de devoluciones.
- `DetalleExpendedor` — acreditación y caducidad.
- `DetalleResponsableTienda` — presupuesto de compras.
- `DetalleJefeEstacion` — nivel de autorización.

`AsignacionFuncion` valida que el detalle coincida con el `TipoFuncion`.
`Empleado.asignarFuncion` permite funciones distintas simultáneas pero rechaza
solapes del mismo tipo, y `setSupervisor` rechaza el propio empleado y los
ciclos directos/indirectos. El historial se conserva cerrando el periodo, nunca
borrándolo. En MySQL esto corresponde a `empleado`, `asignacion_funcion` y las
cuatro tablas de detalle con FK `UNIQUE(asignacion_funcion_id)`.

## 4. Asociaciones: objetos donde hay regla, IDs solo en legacy

| Java | MySQL | Decisión |
|---|---|---|
| `Gasolinera` | `gasolinera`, `configuracion_facturacion`, `surtidor` | La ficha es 1:1 y el surtidor obligatorio; se guarda como objeto y se valida el número visible repetido en `addSurtidor`. |
| `Cliente` | `cliente`, `tarjeta_fidelizacion` | Los 4 campos legacy siguen iguales; `codigoCliente`, `email`, `direccion` y `tarjeta` son ampliaciones opcionales. |
| `Pago` | `pago` con `tipo_pago='REPOSTAJE_LEGACY'` | Clase legacy intacta en CSV/JSON. Se añadió solo el método derivado `getTipoPago()`, sin nuevo campo serializado. |
| `CobroVenta` | `pago` con `tipo_pago='COBRO_VENTA'` | Clase nueva, separada de `Pago`. Exige venta, importe positivo y medio de pago. |
| `Venta` / `LineaVenta` | `venta`, `linea_venta` | `Venta.confirmarPago()` exige al menos una línea y que la suma de cobros iguale el total. |
| `Devolucion` | `devolucion` | Usa siempre el precio de la línea original; cantidad validada por la modalidad del producto. |
| `Empleado` / `AsignacionFuncion` | `empleado`, `asignacion_funcion`, detalles | Ver §3. |
| `Proveedor` / `AcuerdoSuministro` | `proveedor`, `acuerdo_suministro` | Acuerdo único por proveedor-producto; se valida en `addAcuerdo`. |
| `CampanaPromocional` / `InscripcionCampana` | `campana`, `inscripcion_campana` | Inscripción única por cliente-campaña; se valida en `inscribir`. |
| `Incidencia` | `incidencia` | Constructor legacy conservado; versión ampliada añade estación, responsable y cierre. |
| `HistorialPrecioProducto` | `historial_precio_producto` | Clase `final` y solo lectura: MySQL la crea con trigger; Java no ofrece `INSERT`. |

`Venta` mantiene `clienteId` (legacy) y `cliente` (dominio) para que el menú
siga funcionando igual. En una fase JDBC se persistirá el objeto y se derivará
el ID técnico autoincremental de MySQL.

## 5. Frontera de persistencia

- `GestorArchivosCSV`, `GestorArchivosJSON` y `GestorMySQL` son los únicos que
  leen/escriben. `GasolineraGestor` elige uno con
  `-Dgasolinera.persistencia=csv|json|mysql` (por defecto `json`).
- `GestorMySQL` ataca **solo** el esquema legacy `gasolinera_ia` con
  `Cliente`/`Pago`. El esquema ampliado `gasolinera_ampliacion` se prepara en
  `sql/01_esquema.sql`; todavía no tiene CRUD desde Java.
- Las credenciales se leen de `db.properties`, ignorado por Git; la plantilla es
  `db.properties.example`.
- En esta fase no se implementa CRUD JDBC completo, según el encargo: se entregan
  diseño, scripts, trigger y modelo de dominio con demo en memoria. Las tres
  operaciones previstas se detallan en `operaciones-jdbc-futuras.md`.

## 6. Qué garantiza cada capa

- **MySQL/trigger**: PK autoincremental, UNIQUE, FK, CHECK y el historial de
  cambios reales de precio (`AFTER UPDATE` con `OLD <> NEW`).
- **Java dominio**: validación de Cantidad por modalidad, solapes de funciones,
  ciclos de supervisión, unicidad de número visible/acuerdo/inscripción en
  memoria, coincidencia de pagos y límites de devolución sobre una línea.
- **Fase 2 (transacciones JDBC)**: altas conjuntas atómicas, baja del último
  surtidor/acuerdo, devoluciones acumuladas con bloqueo y coherencia final
  `PAGADA ⇔ SUM(pagos)`. Ver `reglas-negocio.md`.

## 7. Verificación realizada

- `javac -encoding UTF-8` compila los 41 fuentes con Java 21.
- `java DemoModalidadesProducto` muestra validaciones aceptadas y rechazadas
  para ambas modalidades, cambio de precio, funciones, venta, cobro y devolución.
- `GestorArchivosCSV` lee 4 clientes/4 pagos y `GestorArchivosJSON` escribe y
  vuelve a leer los mismos registros sin pérdida de campos.
- `grep` confirma que `java.sql.*` aparece solo en `GestorMySQL.java` (y en un
  texto explicativo de la demo).
