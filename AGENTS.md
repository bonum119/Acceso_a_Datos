# AGENTS.md

## Propósito

Repositorio de la práctica de Acceso a Datos (2.º DAM): aplicación de gasolinera
que conserva persistencia CSV y JSON y añade MySQL/JDBC en la fase 1.

## Estado y base de trabajo

- Proyecto activo: `Ejercicio_Gasolinera_IA/EjercicioGasolineraIA/`.
- Proyecto anterior de referencia: `Ejercicio_Gasolinera_Rehecho/` (solo legacy;
  no es la base de la ampliación actual).
- Entregables de la fase 1 en la raíz: `sql/`, `docs/`, `README.md`.
- No hay Maven/Gradle: se compila con `javac` o desde IntelliJ IDEA.

## Reglas de trabajo

- No romper CSV/JSON ni el comportamiento previo de `Cliente` y `Pago` (repostaje).
- Mantener la separación: el dominio Java no importa `java.sql.*` ni abre conexiones;
  la persistencia vive en `GestorArchivos*` / servicios JDBC futuros.
- En esta fase **no** implementar CRUD JDBC completo desde Java; sí diseño,
  scripts SQL, trigger obligatorio y modelo de dominio con demo en memoria.
- Todas las tablas MySQL: PK técnica única autoincremental; referencias de negocio
  con unicidad cuando aplique.
- No desactivar claves foráneas para cargar datos ni para ocultar errores de diseño.
- Documentar qué reglas garantiza la BD/trigger y cuáles quedan pendientes de
  validación transaccional en Java.
- Dinero y cantidades nuevas con `BigDecimal`; legacy `double` solo por compatibilidad.
- Credenciales fuera del repositorio: `db.properties` está ignorado por Git;
  usar `db.properties.example` como plantilla.

## Estructura relevante

- `Ejercicio_Gasolinera_IA/EjercicioGasolineraIA/src/` — código Java.
- `Ejercicio_Gasolinera_IA/EjercicioGasolineraIA/sql/schema_legacy.sql` — esquema mínimo legacy.
- `sql/` — scripts 01-05 de la ampliación.
- `docs/` — modelo relacional, compatibilidad, reglas de negocio, decisiones Java
  y operaciones JDBC futuras.
- `AUDITORIA_IA.odt` — tres intervenciones de IA en la raíz del repositorio.

## Comandos útiles (Windows / PowerShell)

Compilar desde la raíz del repositorio:

```powershell
$build = Join-Path $env:TEMP 'opencode-gasolinera-build'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $build | Out-Null
javac -encoding UTF-8 -d $build Ejercicio_Gasolinera_IA\EjercicioGasolineraIA\src\*.java
```

Ejecutar SIEMPRE desde la carpeta del proyecto (los ficheros `datos/`, `datosjson/`
y `db.properties` son relativos al directorio de trabajo):

```powershell
$project = 'Ejercicio_Gasolinera_IA\EjercicioGasolineraIA'
Push-Location $project
try { java -cp $build Main } finally { Pop-Location }
```

Selección de persistencia (por defecto `json`):

```powershell
java "-Dgasolinera.persistencia=csv"  -cp $build Main
java "-Dgasolinera.persistencia=json" -cp $build Main
java "-Dgasolinera.persistencia=mysql" -cp $build Main
```

Para MySQL hace falta el driver JDBC en el classpath y un `db.properties` local.

## Convenciones

- Commits pequeños y progresivos, con mensaje claro.
- Antes de cambiar `Pago`, `Cliente` o `GestorArchivos`, documentar el impacto en CSV/JSON.
- Los scripts SQL se numeran y ejecutan en orden; los errores esperados van aparte.
