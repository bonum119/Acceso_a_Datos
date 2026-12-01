-- ============================================================
-- 01_esquema.sql
-- Fase 1 - Ampliación Gasolinera (MySQL / InnoDB)
-- Ejecutar sobre entorno vacío. Crea base de datos, tablas,
-- claves primarias, claves de negocio, restricciones y FKs.
-- ============================================================

DROP DATABASE IF EXISTS gasolinera_ampliacion;
CREATE DATABASE gasolinera_ampliacion
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;
USE gasolinera_ampliacion;

-- ------------------------------------------------------------
-- 1. GASOLINERAS Y CONFIGURACIÓN DE FACTURACIÓN
-- ------------------------------------------------------------

CREATE TABLE gasolinera (
  id                  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  codigo_interno      VARCHAR(20)  NOT NULL COMMENT 'Referencia de negocio única en la empresa',
  nombre_comercial    VARCHAR(120) NOT NULL,
  direccion           VARCHAR(255) NOT NULL,
  telefono            VARCHAR(30)  NOT NULL,
  fecha_apertura      DATE         NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_gasolinera_codigo_interno (codigo_interno)
) ENGINE=InnoDB COMMENT='Estaciones de servicio gestionadas por la empresa';

CREATE TABLE configuracion_facturacion (
  id                      INT UNSIGNED NOT NULL AUTO_INCREMENT,
  gasolinera_id           INT UNSIGNED NOT NULL COMMENT 'Estación a la que pertenece la ficha',
  codigo_configuracion    VARCHAR(30)  NOT NULL COMMENT 'Código único usado por soporte',
  serie_tickets           VARCHAR(20)  NOT NULL,
  siguiente_numero_ticket INT UNSIGNED NOT NULL,
  texto_pie               VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_configuracion_codigo (codigo_configuracion),
  UNIQUE KEY uq_configuracion_gasolinera (gasolinera_id), -- Garantiza 1:1 estación-ficha
  CONSTRAINT ck_config_siguiente_numero CHECK (siguiente_numero_ticket > 0),
  CONSTRAINT fk_configuracion_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Ficha de configuración de emisión de tickets por estación';

-- NOTA: BD garantiza 1:1 y no compartir ficha. La alta atómica
-- gasolinera+configuración no puede garantizarse solo con FKs en MySQL
-- (no hay constraints diferidas). Debe realizarse en una única transacción
-- desde la capa de aplicación/servicio en la fase JDBC.

-- ------------------------------------------------------------
-- 2. SURTIDORES
-- ------------------------------------------------------------

CREATE TABLE surtidor (
  id                INT UNSIGNED NOT NULL AUTO_INCREMENT,
  gasolinera_id     INT UNSIGNED NOT NULL,
  codigo_equipo     VARCHAR(30)  NOT NULL COMMENT 'Código único en toda la empresa',
  numero_visible    INT UNSIGNED NOT NULL COMMENT 'Número visible dentro de la estación',
  tipo_combustible  VARCHAR(40)  NOT NULL,
  estado_servicio   VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO',
  PRIMARY KEY (id),
  UNIQUE KEY uq_surtidor_codigo_equipo (codigo_equipo),
  UNIQUE KEY uq_surtidor_gasolinera_numero (gasolinera_id, numero_visible),
  CONSTRAINT ck_surtidor_estado CHECK (estado_servicio IN ('ACTIVO', 'AVERIADO', 'FUERA_SERVICIO')),
  CONSTRAINT fk_surtidor_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Surtidores registrados por estación';

-- NOTA: No se permite retirar el último surtidor de una estación.
-- Esta regla de agregación mínima no se garantiza con FKs/CHECK simples;
-- se controlará en transacción de aplicación. Se recomienda validar
-- COUNT(*) de surtidores de la estación antes de eliminar.

-- ------------------------------------------------------------
-- 3. PERSONAL Y FUNCIONES
-- ------------------------------------------------------------

CREATE TABLE empleado (
  id                  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  gasolinera_id       INT UNSIGNED NOT NULL COMMENT 'Adscripción actual',
  supervisor_id       INT UNSIGNED NULL COMMENT 'Supervisor actual; otro empleado o NULL',
  numero_interno      VARCHAR(20)  NOT NULL COMMENT 'Referencia de negocio única',
  documento_identidad VARCHAR(20)  NOT NULL COMMENT 'Documento de identidad único',
  nombre              VARCHAR(120) NOT NULL,
  datos_contacto      VARCHAR(255) NULL,
  fecha_incorporacion DATE         NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_empleado_numero_interno (numero_interno),
  UNIQUE KEY uq_empleado_documento (documento_identidad),
  KEY ix_empleado_gasolinera (gasolinera_id),
  KEY ix_empleado_supervisor (supervisor_id),
  CONSTRAINT ck_empleado_no_autosupervision CHECK (supervisor_id IS NULL OR supervisor_id <> id),
  CONSTRAINT fk_empleado_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_empleado_supervisor
    FOREIGN KEY (supervisor_id) REFERENCES empleado(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Empleados de la empresa';

-- NOTA: La prohibición de ciclos de supervisión (directos/indirectos)
-- no es expresable con FK/CHECK estándar. Se validará en aplicación
-- recorriendo la cadena de supervisores antes de confirmar el cambio.

CREATE TABLE asignacion_funcion (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT,
  empleado_id   INT UNSIGNED NOT NULL,
  tipo_funcion  VARCHAR(30)  NOT NULL,
  fecha_inicio  DATE         NOT NULL,
  fecha_fin     DATE         NULL COMMENT 'NULL indica asignación vigente',
  PRIMARY KEY (id),
  KEY ix_asignacion_empleado_tipo (empleado_id, tipo_funcion, fecha_inicio),
  KEY ix_asignacion_empleado (empleado_id),
  CONSTRAINT ck_asignacion_tipo CHECK (
    tipo_funcion IN ('CAJERO', 'EXPENDEDOR', 'RESPONSABLE_TIENDA', 'JEFE_ESTACION')
  ),
  CONSTRAINT ck_asignacion_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
  CONSTRAINT fk_asignacion_empleado
    FOREIGN KEY (empleado_id) REFERENCES empleado(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Periodos de asignación de funciones a empleados';

-- NOTA: No se permiten periodos solapados de la misma función para la
-- misma persona. Se controlará en aplicación/transacción con bloqueo de
-- filas del empleado/tipo. Funciones diferentes sí pueden solaparse.
-- La coherencia tipo_funcion <-> tabla detalle se controlará en aplicación.

CREATE TABLE asignacion_cajero (
  id                    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  asignacion_funcion_id INT UNSIGNED  NOT NULL,
  limite_devoluciones   DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_asignacion_cajero_funcion (asignacion_funcion_id),
  CONSTRAINT ck_cajero_limite CHECK (limite_devoluciones >= 0),
  CONSTRAINT fk_asignacion_cajero_funcion
    FOREIGN KEY (asignacion_funcion_id) REFERENCES asignacion_funcion(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de asignaciones de función CAJERO';

CREATE TABLE asignacion_expendedor (
  id                     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  asignacion_funcion_id  INT UNSIGNED NOT NULL,
  numero_acreditacion    VARCHAR(40)  NOT NULL,
  caducidad_acreditacion DATE         NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_asignacion_expendedor_funcion (asignacion_funcion_id),
  CONSTRAINT fk_asignacion_expendedor_funcion
    FOREIGN KEY (asignacion_funcion_id) REFERENCES asignacion_funcion(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de asignaciones de función EXPENDEDOR';

CREATE TABLE asignacion_responsable_tienda (
  id                    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  asignacion_funcion_id INT UNSIGNED  NOT NULL,
  presupuesto_compras   DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_asignacion_responsable_funcion (asignacion_funcion_id),
  CONSTRAINT ck_responsable_presupuesto CHECK (presupuesto_compras >= 0),
  CONSTRAINT fk_asignacion_responsable_funcion
    FOREIGN KEY (asignacion_funcion_id) REFERENCES asignacion_funcion(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de asignaciones de función RESPONSABLE_TIENDA';

CREATE TABLE asignacion_jefe_estacion (
  id                    INT UNSIGNED NOT NULL AUTO_INCREMENT,
  asignacion_funcion_id INT UNSIGNED NOT NULL,
  nivel_autorizacion    VARCHAR(30)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_asignacion_jefe_funcion (asignacion_funcion_id),
  CONSTRAINT fk_asignacion_jefe_funcion
    FOREIGN KEY (asignacion_funcion_id) REFERENCES asignacion_funcion(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de asignaciones de función JEFE_ESTACION';

-- ------------------------------------------------------------
-- 4. CLIENTES Y TARJETAS DE FIDELIZACIÓN
-- ------------------------------------------------------------

CREATE TABLE cliente (
  id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
  codigo_cliente VARCHAR(30)  NOT NULL COMMENT 'Referencia de negocio única',
  nombre         VARCHAR(120) NOT NULL,
  email          VARCHAR(120) NULL,
  telefono       VARCHAR(30)  NULL,
  direccion      VARCHAR(255) NULL,
  matricula      VARCHAR(15)  NULL COMMENT 'Compatibilidad legacy: matrícula del ejercicio anterior',
  PRIMARY KEY (id),
  UNIQUE KEY uq_cliente_codigo (codigo_cliente),
  UNIQUE KEY uq_cliente_matricula (matricula)
) ENGINE=InnoDB COMMENT='Clientes registrados; compras anónimas no generan fila';

-- Criterio de contacto: nombre y código obligatorios. email/teléfono/dirección
-- opcionales porque el enunciado permite no facilitar todos los medios.
-- Se recomienda en aplicación exigir al menos un medio de contacto.

CREATE TABLE tarjeta_fidelizacion (
  id               INT UNSIGNED NOT NULL AUTO_INCREMENT,
  cliente_id       INT UNSIGNED NULL COMMENT 'NULL = tarjeta sin asignar',
  numero_tarjeta   VARCHAR(40)  NOT NULL COMMENT 'Referencia de negocio única',
  fecha_emision    DATE         NOT NULL,
  fecha_asignacion DATE         NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_tarjeta_numero (numero_tarjeta),
  UNIQUE KEY uq_tarjeta_cliente (cliente_id), -- un cliente como máximo una tarjeta
  CONSTRAINT ck_tarjeta_asignacion CHECK (
    (cliente_id IS NULL AND fecha_asignacion IS NULL)
    OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL)
  ),
  CONSTRAINT fk_tarjeta_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Tarjetas de fidelización; pueden existir sin titular';

-- ------------------------------------------------------------
-- 5. CATÁLOGO DE PRODUCTOS
-- ------------------------------------------------------------

CREATE TABLE producto (
  id                    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  referencia_comercial  VARCHAR(40)   NOT NULL COMMENT 'Referencia de negocio única',
  descripcion           VARCHAR(255)  NOT NULL,
  precio_venta_vigente  DECIMAL(12,2) NOT NULL,
  estado_comercializacion VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
  tipo_modalidad        VARCHAR(20)   NOT NULL COMMENT 'Modalidad estable: ENVASADO o GRANEL',
  PRIMARY KEY (id),
  UNIQUE KEY uq_producto_referencia (referencia_comercial),
  CONSTRAINT ck_producto_precio_positivo CHECK (precio_venta_vigente > 0),
  CONSTRAINT ck_producto_estado CHECK (estado_comercializacion IN ('ACTIVO', 'RETIRADO')),
  CONSTRAINT ck_producto_modalidad CHECK (tipo_modalidad IN ('ENVASADO', 'GRANEL'))
) ENGINE=InnoDB COMMENT='Productos del catálogo de tienda';

-- NOTA: La modalidad es estable durante toda la comercialización. Se
-- prohibirá su cambio en aplicación; opcionalmente se puede reforzar con
-- trigger BEFORE UPDATE. La coherencia con subtipo se controla en aplicación.

CREATE TABLE producto_envasado (
  id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
  producto_id    INT UNSIGNED NOT NULL,
  formato_envase VARCHAR(80)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_producto_envasado_producto (producto_id),
  CONSTRAINT fk_producto_envasado_producto
    FOREIGN KEY (producto_id) REFERENCES producto(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de productos vendidos por unidades completas';

CREATE TABLE producto_granel (
  id               INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  producto_id      INT UNSIGNED  NOT NULL,
  precision_pesada DECIMAL(12,3) NOT NULL COMMENT 'Precisión admitida, ej. 0.001',
  PRIMARY KEY (id),
  UNIQUE KEY uq_producto_granel_producto (producto_id),
  CONSTRAINT ck_granel_precision CHECK (precision_pesada > 0),
  CONSTRAINT fk_producto_granel_producto
    FOREIGN KEY (producto_id) REFERENCES producto(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Detalle de productos vendidos a granel por peso';

CREATE TABLE historial_precio_producto (
  id                INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  producto_id       INT UNSIGNED  NOT NULL,
  precio_anterior   DECIMAL(12,2) NOT NULL,
  precio_nuevo      DECIMAL(12,2) NOT NULL,
  fecha_hora_cambio DATETIME(2)   NOT NULL,
  PRIMARY KEY (id),
  KEY ix_historial_precio_producto (producto_id, fecha_hora_cambio),
  CONSTRAINT ck_historial_precio_anterior CHECK (precio_anterior > 0),
  CONSTRAINT ck_historial_precio_nuevo CHECK (precio_nuevo > 0),
  CONSTRAINT fk_historial_precio_producto
    FOREIGN KEY (producto_id) REFERENCES producto(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Historial automático de cambios reales de precio; poblado por trigger';

-- ------------------------------------------------------------
-- 6. PROVEEDORES Y ACUERDOS DE SUMINISTRO
-- ------------------------------------------------------------

CREATE TABLE proveedor (
  id                   INT UNSIGNED NOT NULL AUTO_INCREMENT,
  codigo_interno       VARCHAR(30)  NOT NULL COMMENT 'Referencia de negocio única',
  identificacion_fiscal VARCHAR(30) NOT NULL,
  razon_social         VARCHAR(150) NOT NULL,
  datos_contacto       VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_proveedor_codigo (codigo_interno),
  UNIQUE KEY uq_proveedor_fiscal (identificacion_fiscal)
) ENGINE=InnoDB COMMENT='Proveedores con acuerdo de suministro registrado';

CREATE TABLE acuerdo_suministro (
  id                         INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  proveedor_id               INT UNSIGNED  NOT NULL,
  producto_id                INT UNSIGNED  NOT NULL,
  referencia_proveedor       VARCHAR(60)   NOT NULL,
  precio_compra_acordado     DECIMAL(12,2) NOT NULL,
  plazo_entrega_habitual_dias INT UNSIGNED NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_acuerdo_proveedor_producto (proveedor_id, producto_id),
  KEY ix_acuerdo_producto (producto_id),
  CONSTRAINT ck_acuerdo_precio_compra CHECK (precio_compra_acordado > 0),
  CONSTRAINT fk_acuerdo_proveedor
    FOREIGN KEY (proveedor_id) REFERENCES proveedor(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_acuerdo_producto
    FOREIGN KEY (producto_id) REFERENCES producto(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Acuerdos proveedor-producto; no duplicar acuerdo vigente';

-- NOTA: Todo proveedor debe suministrar >=1 producto y todo producto debe
-- tener >=1 proveedor, incluso retirados. No se puede eliminar el último
-- acuerdo dejando aislado a proveedor o producto. Estas reglas de agregación
-- mínima bidireccional se controlarán en transacciones de aplicación.

-- ------------------------------------------------------------
-- 7. CAMPAÑAS PROMOCIONALES E INSCRIPCIONES
-- ------------------------------------------------------------

CREATE TABLE campana_promocional (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
  codigo_campana VARCHAR(30) NOT NULL COMMENT 'Referencia de negocio única',
  nombre      VARCHAR(120) NOT NULL,
  descripcion VARCHAR(500) NULL,
  fecha_inicio DATE        NOT NULL,
  fecha_fin    DATE        NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_campana_codigo (codigo_campana),
  CONSTRAINT ck_campana_fechas CHECK (fecha_fin >= fecha_inicio)
) ENGINE=InnoDB COMMENT='Campañas promocionales';

CREATE TABLE inscripcion_campana (
  id                INT UNSIGNED NOT NULL AUTO_INCREMENT,
  cliente_id        INT UNSIGNED NOT NULL,
  campana_id        INT UNSIGNED NOT NULL,
  fecha_inscripcion DATE         NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_inscripcion_cliente_campana (cliente_id, campana_id),
  KEY ix_inscripcion_campana (campana_id),
  CONSTRAINT fk_inscripcion_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_inscripcion_campana
    FOREIGN KEY (campana_id) REFERENCES campana_promocional(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Inscripciones de clientes registrados en campañas';

-- ------------------------------------------------------------
-- 8. VENTAS, LÍNEAS Y PAGOS
-- ------------------------------------------------------------

CREATE TABLE venta (
  id                INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  gasolinera_id     INT UNSIGNED  NOT NULL,
  empleado_id       INT UNSIGNED  NOT NULL,
  cliente_id        INT UNSIGNED  NULL COMMENT 'NULL = venta anónima',
  referencia_ticket VARCHAR(40)   NOT NULL COMMENT 'Referencia única en la empresa',
  fecha_hora        DATETIME(2)   NOT NULL,
  estado_pago       VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE_PAGO',
  importe_total     DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_venta_referencia_ticket (referencia_ticket),
  KEY ix_venta_gasolinera (gasolinera_id),
  KEY ix_venta_empleado (empleado_id),
  KEY ix_venta_cliente (cliente_id),
  CONSTRAINT ck_venta_estado_pago CHECK (estado_pago IN ('PENDIENTE_PAGO', 'PAGADA')),
  CONSTRAINT ck_venta_importe_total CHECK (importe_total > 0),
  CONSTRAINT fk_venta_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_venta_empleado
    FOREIGN KEY (empleado_id) REFERENCES empleado(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_venta_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Ventas de tienda registradas';

-- NOTA: Una venta registrada debe contener >=1 línea. El estado PAGADA
-- requiere que la suma de pagos asociados coincida con importe_total.
-- Ambas reglas se validan en transacción de aplicación.

CREATE TABLE linea_venta (
  id                      INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  venta_id                INT UNSIGNED  NOT NULL,
  producto_id             INT UNSIGNED  NOT NULL,
  numero_linea            INT UNSIGNED  NOT NULL COMMENT 'Orden dentro del ticket; no se repite en la venta',
  cantidad                DECIMAL(12,3) NOT NULL,
  precio_unitario_aplicado DECIMAL(12,2) NOT NULL COMMENT 'Precio realmente cobrado; no se recalcula',
  importe_linea           DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_linea_venta_numero (venta_id, numero_linea),
  KEY ix_linea_venta_producto (producto_id),
  CONSTRAINT ck_linea_cantidad CHECK (cantidad > 0),
  CONSTRAINT ck_linea_precio CHECK (precio_unitario_aplicado > 0),
  CONSTRAINT ck_linea_importe CHECK (importe_linea > 0),
  CONSTRAINT fk_linea_venta_venta
    FOREIGN KEY (venta_id) REFERENCES venta(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_linea_venta_producto
    FOREIGN KEY (producto_id) REFERENCES producto(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Líneas de venta; conservan precio aplicado para trazabilidad';

-- NOTA: La validez de cantidad según modalidad (entero para ENVASADO,
-- precisión para GRANEL) y el redondeo HALF_UP a 2 decimales se controlan
-- en Java. No se modifica precio/cantidad en ventas cerradas.

CREATE TABLE pago (
  id          INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  tipo_pago   VARCHAR(20)   NOT NULL COMMENT 'REPOSTAJE_LEGACY o COBRO_VENTA',
  venta_id    INT UNSIGNED  NULL COMMENT 'Obligatorio para COBRO_VENTA',
  cliente_id  INT UNSIGNED  NULL COMMENT 'Cliente asociado; usado en legacy y trazabilidad',
  fecha_hora  DATETIME(2)   NOT NULL,
  importe     DECIMAL(12,2) NOT NULL,
  medio_pago  VARCHAR(30)   NULL COMMENT 'Obligatorio para COBRO_VENTA',
  litros      DECIMAL(12,3) NULL COMMENT 'Campo legacy de repostaje',
  combustible VARCHAR(40)   NULL COMMENT 'Campo legacy de repostaje',
  PRIMARY KEY (id),
  KEY ix_pago_venta (venta_id),
  KEY ix_pago_cliente (cliente_id),
  CONSTRAINT ck_pago_tipo CHECK (tipo_pago IN ('REPOSTAJE_LEGACY', 'COBRO_VENTA')),
  CONSTRAINT ck_pago_importe CHECK (importe > 0),
  CONSTRAINT ck_pago_coherencia_tipo CHECK (
    (tipo_pago = 'COBRO_VENTA' AND venta_id IS NOT NULL AND medio_pago IS NOT NULL)
    OR
    (tipo_pago = 'REPOSTAJE_LEGACY' AND venta_id IS NULL)
  ),
  CONSTRAINT fk_pago_venta
    FOREIGN KEY (venta_id) REFERENCES venta(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_pago_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Pagos/cobros: integra repostajes legacy y cobros de ventas de tienda';

-- NOTA: Esta tabla integra el Pago legacy (CSV/JSON) sin reinterpretar
-- sus registros. Los pagos legacy conservan litros/combustible/cliente/fecha;
-- al migrar fecha DATE a DATETIME se usa 00:00:00.00. Los cobros de venta
-- usan venta_id y medio_pago. La suma de pagos COBRO_VENTA de una venta
-- debe coincidir con importe_total al marcarla PAGADA (control transaccional).

-- ------------------------------------------------------------
-- 9. DEVOLUCIONES
-- ------------------------------------------------------------

CREATE TABLE devolucion (
  id                  INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  linea_venta_id      INT UNSIGNED  NOT NULL,
  empleado_id         INT UNSIGNED  NOT NULL COMMENT 'Empleado que acepta la devolución',
  cantidad            DECIMAL(12,3) NOT NULL,
  motivo              VARCHAR(255)  NOT NULL,
  fecha_hora          DATETIME(2)   NOT NULL,
  importe_reintegrado DECIMAL(12,2) NOT NULL,
  apta_para_venta     TINYINT(1)    NOT NULL,
  PRIMARY KEY (id),
  KEY ix_devolucion_linea (linea_venta_id),
  KEY ix_devolucion_empleado (empleado_id),
  CONSTRAINT ck_devolucion_cantidad CHECK (cantidad > 0),
  CONSTRAINT ck_devolucion_importe CHECK (importe_reintegrado >= 0),
  CONSTRAINT ck_devolucion_apta CHECK (apta_para_venta IN (0, 1)),
  CONSTRAINT fk_devolucion_linea
    FOREIGN KEY (linea_venta_id) REFERENCES linea_venta(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_devolucion_empleado
    FOREIGN KEY (empleado_id) REFERENCES empleado(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Devoluciones sobre líneas de ventas pagadas';

-- NOTA: No se puede devolver más cantidad/importe del comprado en la línea,
-- considerando devoluciones acumuladas y redondeo. Esta regla requiere
-- control transaccional con bloqueo de la línea y suma de devoluciones previas.
-- La devolución no modifica ni borra la línea original.

-- ------------------------------------------------------------
-- 10. INCIDENCIAS
-- ------------------------------------------------------------

CREATE TABLE incidencia (
  id                      INT UNSIGNED NOT NULL AUTO_INCREMENT,
  gasolinera_id           INT UNSIGNED NOT NULL,
  empleado_responsable_id INT UNSIGNED NULL COMMENT 'Responsable actual; puede ser NULL',
  referencia_incidencia   VARCHAR(40)  NOT NULL COMMENT 'Referencia de negocio única',
  descripcion             VARCHAR(500) NOT NULL,
  fecha_hora_apertura     DATETIME(2)  NOT NULL,
  estado                  VARCHAR(20)  NOT NULL DEFAULT 'ABIERTA',
  PRIMARY KEY (id),
  UNIQUE KEY uq_incidencia_referencia (referencia_incidencia),
  KEY ix_incidencia_gasolinera (gasolinera_id),
  KEY ix_incidencia_responsable (empleado_responsable_id),
  CONSTRAINT ck_incidencia_estado CHECK (estado IN ('ABIERTA', 'EN_PROCESO', 'CERRADA')),
  CONSTRAINT fk_incidencia_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
  CONSTRAINT fk_incidencia_responsable
    FOREIGN KEY (empleado_responsable_id) REFERENCES empleado(id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Incidencias operativas por estación';
