# Acceso a Datos — Ampliación de la gasolinera con MySQL (Fase 1)

Práctica de 2.º DAM. Parte de una aplicación de gasolinera que ya guardaba
clientes y pagos de repostaje en **CSV** y **JSON**. Esta fase añade el diseño
relacional MySQL, los scripts de creación/carga/comprobación, el modelo de
dominio ampliado y el trigger automático de historial de precios.

## 1. Requisitos

- JDK 17 o superior (verificado con **Java 21**; el código usa `switch` con `->`).
- MySQL 8.x con motor InnoDB para ejecutar los scripts (no hace falta para compilar).
- Driver JDBC de MySQL (por ejemplo `mysql-connector-j-8.x.jar`) solo si se usa
  la opción `mysql`. No está incluido en el repositorio.
- IntelliJ IDEA opcional; también se puede compilar con `javac`.
- No hay Maven ni Gradle.

## 2. Estructura

```text
.
├── Ejercicio_Gasolinera_IA/
│   └── EjercicioGasolineraIA/
│       ├── src/                    # dominio + persistencia + UI de consola
│       ├── sql/schema_legacy.sql   # esquema mínimo de Cliente/Pago legacy
│       ├── db.properties.example   # plantilla de conexión (sin credenciales reales)
│       └── .gitignore              # ignora db.properties, datos generados y out/
├── sql/
│   ├── 01_esquema.sql
│   ├── 02_triggers.sql
│   ├── 03_datos.sql
│   ├── 04_comprobaciones.sql       # comprobaciones correctas
│   ├── 05_errores_esperados.sql    # errores deliberados, aparte
│   └── README.md
├── docs/
│   ├── compatibilidad.md
│   ├── decisiones-java.md
│   ├── modelo-relacional.md
│   ├── operaciones-jdbc-futuras.md
│   ├── reglas-negocio.md
│   └── README.md
├── AGENTS.md
├── AUDITORIA_IA.odt
└── README.md
```

El proyecto anterior `Ejercicio_Gasolinera_Rehecho/` se conserva como referencia
del trabajo legacy, pero el proyecto activo es `Ejercicio_Gasolinera_IA`.

## 3. Configuración de la conexión (sin credenciales personales)

Copiar la plantilla y rellenar los valores **en local** (el fichero está ignorado por Git):

```powershell
Copy-Item Ejercicio_Gasolinera_IA\EjercicioGasolineraIA\db.properties.example `
          Ejercicio_Gasolinera_IA\EjercicioGasolineraIA\db.properties
```

Contenido de `db.properties.example`:

```properties
db.url=jdbc:mysql://localhost:3306/gasolinera_ia?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=TU_USUARIO
db.password=TU_PASSWORD
```

> **Importante**: el esquema ampliado de esta fase usa la base
> `gasolinera_ampliacion`; `schema_legacy.sql` usa `gasolinera_ia`. En esta fase
> no se implementan todavía consultas JDBC sobre el esquema ampliado, solo se
> prepara. Para probar la persistencia legacy existente, usa `gasolinera_ia`.

## 4. Preparación de la base de datos

Desde la raíz del repositorio, en este orden:

```powershell
mysql -u TU_USUARIO -p < sql\01_esquema.sql
mysql -u TU_USUARIO -p < sql\02_triggers.sql
mysql -u TU_USUARIO -p < sql\03_datos.sql
mysql -u TU_USUARIO -p < sql\04_comprobaciones.sql
```

Opcional, para verificar las restricciones (una sentencia cada vez):

```powershell
mysql -u TU_USUARIO -p < sql\05_errores_esperados.sql
```

`01_esquema.sql` empieza con `DROP DATABASE IF EXISTS gasolinera_ampliacion`.
No lo ejecutes sobre una base que quieras conservar. Ningún script desactiva
claves foráneas.

## 5. Compilación y ejecución de la demo Java

Compilar:

```powershell
$build = Join-Path $env:TEMP 'opencode-gasolinera-build'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $build | Out-Null
javac -encoding UTF-8 -d $build Ejercicio_Gasolinera_IA\EjercicioGasolineraIA\src\*.java
```

Ejecutar desde la carpeta del proyecto (los ficheros son relativos al cwd):

```powershell
Push-Location 'Ejercicio_Gasolinera_IA\EjercicioGasolineraIA'
try { java -cp $build Main } finally { Pop-Location }
```

Selección de persistencia de las funcionalidades antiguas:

```powershell
java "-Dgasolinera.persistencia=csv"  -cp $build Main
java "-Dgasolinera.persistencia=json" -cp $build Main   # valor por defecto
java "-Dgasolinera.persistencia=mysql" -cp $build Main  # requiere driver + db.properties
```

La demo del menú (opciones 6-10) crea productos, incidencias y una venta en
memoria; todavía **no** persiste esos objetos nuevos en MySQL/CSV/JSON. La
demostración completa de cantidades, importes, funciones, cobros y devoluciones
se ejecuta con:

```powershell
java -cp $build DemoModalidadesProducto
```

## 6. Estado de la entrega

- [x] Modelo relacional y diccionario de datos (sin diagrama ER).
- [x] Scripts `01`–`05` y trigger obligatorio de historial de precios.
- [x] Compatibilidad CSV/JSON conservada y persistencia legacy MySQL disponible.
- [x] Reglas de negocio documentadas: garantizadas vs. pendientes.
- [x] Modelo Java completo (32 clases/enums de dominio) y validación de modalidades.
- [x] Demo `DemoModalidadesProducto` y verificación CSV/JSON tras los cambios.
- [x] Justificación Java ↔ MySQL y tres operaciones JDBC futuras.
- [x] `AUDITORIA_IA.odt` con tres intervenciones de IA.
- [ ] Ejecución real de los scripts contra MySQL (sin servidor en este entorno).

## 7. Enlaces internos

- Decisiones de diseño y reglas: [`docs/modelo-relacional.md`](docs/modelo-relacional.md),
  [`docs/decisiones-java.md`](docs/decisiones-java.md) y
  [`docs/reglas-negocio.md`](docs/reglas-negocio.md).
- Operaciones JDBC previstas: [`docs/operaciones-jdbc-futuras.md`](docs/operaciones-jdbc-futuras.md).
- Compatibilidad legacy: [`docs/compatibilidad.md`](docs/compatibilidad.md).
- Auditoría de IA: [`AUDITORIA_IA.odt`](AUDITORIA_IA.odt).
- Instrucciones SQL: [`sql/README.md`](sql/README.md).
