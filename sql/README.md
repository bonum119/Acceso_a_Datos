# SQL - Fase 1

Scripts MySQL 8.x / InnoDB para la ampliación de la gasolinera.

## Orden de ejecución sobre un entorno vacío

1. `01_esquema.sql` — crea la base de datos `gasolinera_ampliacion`, las 24 tablas,
   claves primarias técnicas autoincrementales, claves de negocio, FKs y CHECKs.
   **Aviso**: empieza con `DROP DATABASE IF EXISTS`; no lo ejecutes sobre una base
   de datos que quieras conservar.
2. `02_triggers.sql` — crea `trg_producto_historial_precio_au`, que registra en
   `historial_precio_producto` solo los cambios reales de `precio_venta_vigente`.
3. `03_datos.sql` — carga los datos de ejemplo respetando el orden de dependencias.
   No desactiva claves foráneas.
4. `04_comprobaciones.sql` — consultas de verificación y pruebas del trigger
   (cambio real, mismo precio, descripción, precio en línea antigua y `ROLLBACK`).
   Solo contiene operaciones que deben funcionar.
5. `05_errores_esperados.sql` — **opcional y aparte**. Diez sentencias que deben
   fallar (UNIQUE, FK, CHECK). Ejecutar una a una para ver cada error esperado.

Los tres primeros scripts son la preparación; el cuarto y el quinto son comprobaciones.

## Convenciones

- `utf8mb4` / `utf8mb4_spanish_ci`, motor InnoDB en todas las tablas.
- PK de todas las tablas: `id INT UNSIGNED NOT NULL AUTO_INCREMENT`.
- Referencias de negocio (`codigo_interno`, `referencia_comercial`, etc.) con `UNIQUE`, sin ser PK.
- Dinero: `DECIMAL(12,2)`, redondeo HALF_UP a 2 decimales.
- Cantidades a granel: `DECIMAL(12,3)`; unidades envasadas: valores enteros.
- No se usa `SET FOREIGN_KEY_CHECKS = 0` en ningún script.
- El esquema legacy de la aplicación anterior está en el proyecto Java:
  `Ejercicio_Gasolinera_IA/EjercicioGasolineraIA/sql/schema_legacy.sql`.
  Es independiente de esta base ampliada.
