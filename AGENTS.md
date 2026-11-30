# AGENTS.md

## Propósito

Este repositorio contiene la ampliación de la práctica de gasolinera para Acceso a Datos. El objetivo es añadir persistencia MySQL mediante JDBC y ampliar el modelo de dominio, conservando CSV y JSON.

## Reglas de trabajo

- Trabajar sobre `Ejercicio_Gasolinera_Rehecho/` como base, salvo indicación contraria.
- No romper CSV/JSON ni el comportamiento previo de `Cliente` y `Pago`.
- Mantener separación: dominio Java sin SQL/JDBC; persistencia en clases/servicios específicos.
- En esta fase no implementar CRUD JDBC completo desde Java; sí preparar diseño, scripts SQL y trigger obligatorio.
- Todas las tablas MySQL: PK técnica única autoincremental; referencias de negocio con unicidad cuando aplique.
- No desactivar claves foráneas para cargar datos o tapar errores de diseño.
- Documentar reglas garantizadas por BD/trigger y las pendientes de control Java/transaccional.

## Estructura relevante

- `Ejercicio_Gasolinera_Rehecho/src/` — código Java.
- `sql/` — scripts SQL de la fase 1.
- `docs/` — decisiones, compatibilidad, reglas y evidencias.

## Comandos útiles (Windows / PowerShell)

Compilar proyecto base:

```powershell
$build = Join-Path $env:TEMP 'opencode-gasolinera-build'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $build | Out-Null
javac -encoding UTF-8 -d $build Ejercicio_Gasolinera_Rehecho\src\*.java
```

Ejecutar (desde la raíz del proyecto base, tras compilar):

```powershell
java -cp $build Main
```

## Convenciones

- Commits pequeños y progresivos, con mensaje claro.
- Antes de cambiar `Pago` o `GestorArchivos`, documentar impacto en CSV/JSON.
- Tipos nuevos de dominio: preferir `BigDecimal` para dinero/importes y tipos adecuados para cantidades.
