# Compatibilidad CSV/JSON y modelo legacy

Este documento describe el comportamiento y formatos del proyecto activo
`Ejercicio_Gasolinera_IA/EjercicioGasolineraIA/` (heredero de
`Ejercicio_Gasolinera_Rehecho/`). Sirve como contrato de compatibilidad: la
ampliación MySQL no debe romper estos comportamientos sin justificarlo y
documentar el impacto.

## 1. Alcance actual

- **Dominio legacy**: `Cliente` y `Pago` (pago de **repostaje**, no cobro de tienda).
- **Persistencia**: CSV y JSON mediante `GestorArchivos`; además, `GestorMySQL` ya
  guarda `Cliente`/`Pago` legacy usando `sql/schema_legacy.sql` (base `gasolinera_ia`).
- **Selección**: propiedad de sistema `gasolinera.persistencia=csv|json|mysql` (por defecto `json`).
- **UI actual**: consola (`ConsolaUI`) con alta/listado/búsqueda de clientes y
  alta/listado de pagos, más opciones 6-10 de demostración del modelo nuevo.
- **Migración**: `Migrador` copia datos de CSV a JSON solo en la primera ejecución si no existen ficheros JSON.
- **Modelo nuevo ya presente**: `Gasolinera`, `Producto`, `LineaVenta`, `Venta`,
  `Incidencia` (demo en memoria, sin persistencia aún).

Todavía no hay CRUD JDBC sobre el esquema ampliado `gasolinera_ampliacion`, ni
ventas de tienda/devoluciones persistentes.

## 2. Modelo Java actual

### 2.1 `Cliente` (`src/Cliente.java`)

| Campo | Tipo Java | Obligatorio en UI | Observaciones |
|---|---|---|---|
| `id` | `int` | Sí, generado | Se calcula como `max(id)+1` en memoria. |
| `nombre` | `String` | Sí | Texto libre, no se normaliza salvo lectura. |
| `telefono` | `String` | Sí | Texto libre. |
| `matricula` | `String` | Sí | Se convierte a mayúsculas en UI; se usa para evitar duplicados por matrícula (case-insensitive). |

- `toString()`: `ID: {id} Nombre: {nombre} teléfono: {telefono} matricula: {matricula}`
- Ampliación opcional (no serializada en CSV/JSON): `codigoCliente`, `email`,
  `direccion` y referencia a `TarjetaFidelizacion`. El constructor de 4
  argumentos sigue siendo el que usan los gestores de archivos y la UI.

### 2.2 `Pago` (`src/Pago.java`)

Representa un **pago de repostaje** del ejercicio antiguo, no el cobro de venta de tienda del nuevo enunciado.

| Campo | Tipo Java | Obligatorio en UI | Observaciones |
|---|---|---|---|
| `id` | `int` | Sí, generado | `max(id)+1` en memoria. |
| `idCliente` | `String` | Sí | Se introduce como texto; UI valida que exista un cliente con ese ID numérico. Persistencia lo guarda como String. |
| `fecha` | `LocalDate` | Sí (vacío = hoy) | Formato ISO `YYYY-MM-DD`. Si parse falla, UI usa fecha actual. |
| `importe` | `double` | Sí | Sin validación de negativo/cero. |
| `litros` | `double` | Sí | Sin validación de negativo/cero. |
| `combustible` | `String` | Sí | Texto libre. |

- `toString()`: `ID: {id} ID Cliente: {idCliente} Fecha: {fecha} Importe: {importe} Litros: {litros} Combustible: {combustible}`
- `getTipoPago()`: nuevo método derivado que devuelve la constante `REPOSTAJE_LEGACY`.
  **No añade campo**, por lo que CSV y JSON no cambian; sirve para que la futura
  migración JDBC escriba `pago.tipo_pago` sin reinterpretar estos registros.

**Riesgo de compatibilidad principal**: el enunciado nuevo pide integrar información de cobro con `Pagos` y conservar campos/comportamientos anteriores. Cualquier ampliación debe evitar reinterpretar silenciosamente estos registros de repostaje.

## 3. Interfaz de persistencia actual

`GestorArchivos` (`src/GestorArchivos.java`):

```java
List<Cliente> leerClientes();
void guardarClientes(List<Cliente> clientes);
List<Pago> leerPagos();
void guardarPagos(List<Pago> pagos);
```

Observaciones:
- Usa tipos raw (`List`, no `List<Cliente>`/`List<Pago>` en la interfaz). Las implementaciones y consumidores lo usan de forma efectiva, pero es deuda técnica.
- El contrato es de **carga/guardado completo en memoria** (no CRUD fino).
- Cambiar esta interfaz afecta a CSV, JSON, `Migrador` y `GasolineraGestor`.

## 4. Implementaciones actuales

### 4.1 CSV (`GestorArchivosCSV`)

- **Directorio**: `datos/`
- **Ficheros**: `datos/clientes.csv`, `datos/pagos.csv`
- **Creación**: si no existen directorio/ficheros, los crea. Imprime ruta absoluta.
- **Formato clientes**: `id,nombre,telefono,matricula`
- **Formato pagos**: `id,idCliente,fecha,importe,litros,combustible`
- **Codificación/escape**: no hay escaping CSV; una coma en un campo rompería la lectura. El parser hace `split(",")` y espera número exacto de campos.
- **Errores**:
  - Lectura clientes: líneas en blanco se ignoran; campo mal formado se loguea; formato numérico inválido se loguea. En algunos casos continúa.
  - Lectura pagos: si número de campos != 6 o parse falla, imprime error y hace `System.exit(1)`.
  - Escritura: captura `IOException` e imprime error.

Ejemplo real actual (`datos/clientes.csv`):

```csv
1,Nicolás,697893916,8187GPY
2,Marcock,676424423,9966FWR
3,Peter,123456789,6767XDD
4,y089��p,f6757647��,65736547256
```

Ejemplo real actual (`datos/pagos.csv`):

```csv
1,1,2026-09-29,50.0,26.0,Diesel
2,2,2026-09-28,40.0,21.0,Gasoil
3,3,2027-03-12,60.0,10.0,Diesel
4,1,2026-09-30,20.0,11.0,Diesel
```

Nota: la línea 4 de clientes muestra caracteres corruptos en el fichero actual; debe tratarse como dato legacy real, no como formato objetivo.

### 4.2 JSON (`GestorArchivosJSON`)

- **Directorio**: `datosjson/`
- **Ficheros**: `datosjson/clientes.json`, `datosjson/pagos.json`
- **Formato**: JSON escrito manualmente con `BufferedWriter`; el lector no usa una librería JSON, sino parsing textual frágil.
- **Estructura clientes**:

```json
{
"Clientes":
	[
	  {"id": 1, "nombre": "...", "telefono": "...", "matricula": "..."},
	  {"id": 2, "nombre": "...", "telefono": "...", "matricula": "..."}
	]
}
```

- **Estructura pagos**:

```json
{
"Pagos":
	[
	  {"id": 1, "idCliente": "1", "fecha": "2026-09-29", "importe": "50.0", "litros": "26.0", "combustible": "Diesel"}
	]
}
```

Observaciones importantes:
- `importe` y `litros` se **escriben como strings** en JSON (`"importe": "50.0"`), aunque internamente son `double`. El lector hace `Double.parseDouble`, por lo que acepta el valor.
- El lector ignora líneas concretas como `{`, `}`, `"Clientes":`, `"Pagos":`, `	[`, `	]`.
- El parser elimina `{`, `}`, `"`, separa por comas y luego por `:`; es sensible a comas/dos puntos dentro de valores y a cambios de formato.
- Cambiar el formato JSON puede romper la lectura de ficheros ya existentes.

## 5. Comportamiento de la aplicación

### 5.1 Arranque

`Main` ejecuta:

1. `Migrador.migrar()`
2. `new ConsolaUI().iniciar()`

### 5.2 Migración CSV -> JSON

`Migrador`:
- Si existe `datosjson/clientes.json` o `datosjson/pagos.json`, no migra.
- Si no existen, pregunta por consola: `¿Hay ficheros CSV que migrar? (s/n): `
- Si respuesta es `s`, lee CSV y guarda JSON.
- No borra CSV.

### 5.3 Gestor

`GasolineraGestor`:
- Selecciona la implementación con `System.getProperty("gasolinera.persistencia", "json")`:
  `csv` → `GestorArchivosCSV`, `json` → `GestorArchivosJSON`, `mysql` → `GestorMySQL`.
- Carga clientes y pagos al construir (los objetos nuevos se crean en memoria).
- IDs: `max + 1` para clientes y pagos.
- `altaCliente`: rechaza matrícula duplicada case-insensitive; guarda toda la lista.
- `buscarCliente`: busca por id exacto string, nombre contiene case-insensitive, teléfono igual tras trim, matrícula igual case-insensitive.
- `altaPago`: no valida importe/litros positivos, no valida fecha futura/pasada, no valida combustible; guarda toda la lista.
- `mostrarPagos`: ordena por fecha descendente y muestra nombre de cliente; si no lo encuentra, `Desconocido`.

### 5.4 UI consola

Menú:

1. Dar de alta un cliente
2. Listar clientes
3. Buscar clientes
4. Procesar un pago de repostaje
5. Consultar pagos
6. Alta producto (demo)
7. Listar productos
8. Alta incidencia (demo)
9. Listar incidencias
10. Crear venta demo
0. Salir

Reglas visibles:
- Alta cliente pide nombre/teléfono/matrícula; matrícula se pasa a mayúsculas.
- Procesar pago pide ID cliente y lo valida con `buscarId`; luego fecha, importe, litros, combustible.
- Fecha vacía = hoy; fecha inválida = hoy con mensaje de error.

## 6. Decisiones de compatibilidad para la ampliación

1. **No cambiar el significado de `Pago` antiguo** sin estrategia explícita. Si se introduce cobro de venta, diferenciar claramente “pago de repostaje” legacy vs “pago/cobro de venta”.
2. **Conservar CSV/JSON funcionales**. Las clases actuales deben seguir leyendo/escribiendo los formatos existentes.
3. **No romper `GestorArchivos` bruscamente**. Si se necesita evolucionar, usar adaptador, nueva interfaz, o métodos adicionales compatibles, y documentarlo.
4. **Evitar acoplar dominio a JDBC**. Las nuevas clases de dominio no deben importar SQL/JDBC.
5. **IDs**: el modelo nuevo deberá convivir con IDs generados en memoria (legacy) y autoincrementales MySQL (nuevo).
6. **Tipos monetarios/cantidades nuevas**: usar `BigDecimal`/tipos adecuados en el nuevo dominio; no propagar `double` al modelo nuevo salvo compatibilidad legacy justificada.
7. **Configuración MySQL**: externa al repositorio, sin credenciales personales.

## 7. Punto de control del Paso 1 (resultado)

- **Integración de `Pago`**: se mantiene como repostaje legacy. En MySQL se
  distingue con `tipo_pago = 'REPOSTAJE_LEGACY'` frente a `COBRO_VENTA`; los
  CSV/JSON antiguos no se reinterpretan. Ver §2.18 del modelo relacional.
- **Selección de persistencia**: ya implementada por propiedad de sistema en
  `GasolineraGestor`; MySQL legacy usa `schema_legacy.sql` y `db.properties`.
- **Formatos CSV/JSON**: sin cambios; se conservan las estructuras y la
  migración CSV → JSON. Verificado en esta sesión: `javac` compila el proyecto,
  la opción `csv` lee los 4 clientes/4 pagos de ejemplo y `GestorArchivosJSON`
  escribe y vuelve a leer los mismos 4 clientes/4 pagos sin pérdida de campos.
- **Validaciones nuevas**: se aplican solo al modelo nuevo (`BigDecimal`,
  modalidades), sin alterar registros legacy válidos.
- **Ya completado en fase 1**: demostración Java de cantidades/importes por
  modalidad (`DemoModalidadesProducto`) sin tocar los formatos legacy.
- **Pendiente para la fase 2**: CRUD JDBC del esquema ampliado y ejecución real
  de los scripts en MySQL. Ver `operaciones-jdbc-futuras.md`.