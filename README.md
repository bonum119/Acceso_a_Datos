# Acceso a Datos - Ampliación Gasolinera (Fase 1)

Repositorio de la ampliación MySQL de la práctica de gasolinera (2.º DAM, Acceso a Datos).

## Base de trabajo

- **Proyecto base**: `Ejercicio_Gasolinera_Rehecho/`
  - Código fuente Java: `Ejercicio_Gasolinera_Rehecho/src/`
  - Persistencia actual: CSV (`datos/`) y JSON (`datosjson/`, generado en ejecución).
- **Otras carpetas**: ejercicios previos/material del repositorio; no son la base de la ampliación.

## Estructura prevista

- `sql/` — scripts SQL de la fase 1 (`01_esquema.sql`, `02_triggers.sql`, `03_datos.sql`, `04_comprobaciones.sql`).
- `docs/` — documentación de diseño, compatibilidad, reglas de negocio y evidencias.
- `Ejercicio_Gasolinera_Rehecho/` — proyecto Java que se irá ampliando.

## Estado actual (Paso 0)

- Rama de trabajo: `feat/ampliacion-mysql-fase1`.
- Se ha verificado que el proyecto base compila con `javac` (Java 25 en el entorno local).
- CSV y JSON existentes se mantienen como alternativas de persistencia; MySQL se incorporará como alternativa adicional.

## Próximos pasos

1. Documentar compatibilidad del modelo actual (`Cliente`, `Pago`, CSV/JSON).
2. Diseñar el modelo relacional y reglas de negocio.
3. Crear scripts SQL y trigger de historial de precios.
4. Adaptar el modelo Java manteniendo la separación dominio/persistencia.
