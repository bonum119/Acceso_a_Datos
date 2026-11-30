-- ============================================================
-- 03_datos.sql
-- Fase 1 - Datos de ejemplo
-- Ejecutar después de 02_triggers.sql sobre la misma BD.
-- No desactiva claves foráneas. Respeta el orden de dependencias.
-- ============================================================

USE gasolinera_ampliacion;

-- ------------------------------------------------------------
-- GASOLINERAS Y CONFIGURACIONES (varias estaciones, 1 con varios surtidores)
-- ------------------------------------------------------------

INSERT INTO gasolinera (id, codigo_interno, nombre_comercial, direccion, telefono, fecha_apertura) VALUES
(1, 'G-001', 'Gasolinera Centro',      'Av. Constitución 10, Madrid',     '910000001', '2018-03-15'),
(2, 'G-002', 'Gasolinera Norte',       'C/ Industria 22, Alcobendas',     '910000002', '2020-06-01'),
(3, 'G-003', 'Gasolinera Sur',         'Polígono Sur 5, Getafe',          '910000003', '2019-11-20'),
(4, 'G-004', 'Gasolinera Este',        'Carretera de Valencia km 7',      '910000004', '2021-01-10'),
(5, 'G-005', 'Gasolinera Oeste',       'Av. de la Coruña 88, Pozuelo',    '910000005', '2022-09-05');

INSERT INTO configuracion_facturacion (id, gasolinera_id, codigo_configuracion, serie_tickets, siguiente_numero_ticket, texto_pie) VALUES
(1, 1, 'CFG-G001', 'A', 1001, 'Gracias por su visita - Gasolinera Centro'),
(2, 2, 'CFG-G002', 'B', 2001, 'Gracias por su visita - Gasolinera Norte'),
(3, 3, 'CFG-G003', 'C', 3001, 'Gracias por su visita - Gasolinera Sur'),
(4, 4, 'CFG-G004', 'D', 4001, 'Gracias por su visita - Gasolinera Este'),
(5, 5, 'CFG-G005', 'E', 5001, 'Gracias por su visita - Gasolinera Oeste');

-- ------------------------------------------------------------
-- SURTIDORES (G-001 tiene varios equipos)
-- ------------------------------------------------------------

INSERT INTO surtidor (id, gasolinera_id, codigo_equipo, numero_visible, tipo_combustible, estado_servicio) VALUES
(1, 1, 'EQ-0001', 1, 'Gasolina 95',  'ACTIVO'),
(2, 1, 'EQ-0002', 2, 'Diésel',       'ACTIVO'),
(3, 1, 'EQ-0003', 3, 'Gasolina 98',  'AVERIADO'),
(4, 2, 'EQ-0004', 1, 'Diésel',       'ACTIVO'),
(5, 3, 'EQ-0005', 1, 'Gasolina 95',  'ACTIVO'),
(6, 4, 'EQ-0006', 1, 'Diésel',       'FUERA_SERVICIO'),
(7, 5, 'EQ-0007', 1, 'Gasolina 95',  'ACTIVO');

-- ------------------------------------------------------------
-- EMPLEADOS
-- 1: sin supervisor, supervisa a varios (2,3)
-- 2: supervisado por 1
-- 3: supervisado por 1
-- 4: sin supervisor, sin funciones (temporal)
-- 5: supervisado por 2
-- 6: empleado adicional
-- ------------------------------------------------------------

INSERT INTO empleado (id, gasolinera_id, supervisor_id, numero_interno, documento_identidad, nombre, datos_contacto, fecha_incorporacion) VALUES
(1, 1, NULL, 'EMP-001', '11111111A', 'Ana López',     'ana@gasolinera.local | 600111001', '2018-03-15'),
(2, 1, 1,    'EMP-002', '22222222B', 'Bruno Martín',  'bruno@gasolinera.local | 600111002', '2019-05-10'),
(3, 1, 1,    'EMP-003', '33333333C', 'Carla Pérez',   'carla@gasolinera.local | 600111003', '2020-01-20'),
(4, 2, NULL, 'EMP-004', '44444444D', 'David Ruiz',    'david@gasolinera.local | 600111004', '2021-07-01'),
(5, 2, 2,    'EMP-005', '55555555E', 'Elena Gómez',   'elena@gasolinera.local | 600111005', '2022-02-14'),
(6, 3, NULL, 'EMP-006', '66666666F', 'Fran Torres',   'fran@gasolinera.local | 600111006', '2023-04-03');

-- ------------------------------------------------------------
-- ASIGNACIONES DE FUNCIÓN
-- Requisitos cubiertos:
-- - Empleado 1: CAJERO y EXPENDEDOR simultáneos (funciones distintas).
-- - Empleado 2: JEFE_ESTACION vigente.
-- - Empleado 3: CAJERO vigente y tuvo RESPONSABLE_TIENDA antes (recuperada después no; 
--   para "recuperó una función después de periodo anterior finalizado" usamos empleado 5).
-- - Empleado 4: sin funciones.
-- - Empleado 5: CAJERO anterior finalizado, luego recupera CAJERO con otras condiciones.
-- - Empleado 6: RESPONSABLE_TIENDA.
-- ------------------------------------------------------------

INSERT INTO asignacion_funcion (id, empleado_id, tipo_funcion, fecha_inicio, fecha_fin) VALUES
(1,  1, 'CAJERO',             '2018-03-15', NULL),
(2,  1, 'EXPENDEDOR',         '2019-01-01', NULL),
(3,  2, 'JEFE_ESTACION',      '2020-01-01', NULL),
(4,  3, 'CAJERO',             '2020-01-20', NULL),
(5,  5, 'CAJERO',             '2022-02-14', '2023-12-31'),
(6,  5, 'CAJERO',             '2024-06-01', NULL),
(7,  5, 'EXPENDEDOR',         '2024-06-01', NULL),
(8,  6, 'RESPONSABLE_TIENDA', '2023-04-03', NULL),
(9,  3, 'RESPONSABLE_TIENDA', '2021-01-01', '2022-12-31'),
(10, 2, 'CAJERO',             '2019-05-10', '2019-12-31');

INSERT INTO asignacion_cajero (id, asignacion_funcion_id, limite_devoluciones) VALUES
(1, 1,  200.00),
(2, 4,  150.00),
(3, 5,  100.00),
(4, 6,  250.00),
(5, 10, 120.00);

INSERT INTO asignacion_expendedor (id, asignacion_funcion_id, numero_acreditacion, caducidad_acreditacion) VALUES
(1, 2, 'ACR-EXP-001', '2027-12-31'),
(2, 7, 'ACR-EXP-005', '2028-06-30');

INSERT INTO asignacion_responsable_tienda (id, asignacion_funcion_id, presupuesto_compras) VALUES
(1, 8, 5000.00),
(2, 9, 3000.00);

INSERT INTO asignacion_jefe_estacion (id, asignacion_funcion_id, nivel_autorizacion) VALUES
(1, 3, 'NIVEL_2');

-- ------------------------------------------------------------
-- CLIENTES Y TARJETAS
-- Clientes con y sin tarjeta; tarjetas sin asignar.
-- ------------------------------------------------------------

INSERT INTO cliente (id, codigo_cliente, nombre, email, telefono, direccion, matricula) VALUES
(1, 'CLI-001', 'Laura Sánchez',  'laura@example.com', '611000001', 'C/ Sol 1, Madrid', '1111AAA'),
(2, 'CLI-002', 'Miguel Ortega',  NULL,                '611000002', NULL,               '2222BBB'),
(3, 'CLI-003', 'Nuria Vidal',    'nuria@example.com', NULL,        'Av. Luna 3, Getafe', '3333CCC'),
(4, 'CLI-004', 'Óscar Pérez',    'oscar@example.com', '611000004', 'C/ Mar 4, Madrid', '4444DDD'),
(5, 'CLI-005', 'Paula Romero',   NULL,                '611000005', NULL,               '5555EEE');

INSERT INTO tarjeta_fidelizacion (id, cliente_id, numero_tarjeta, fecha_emision, fecha_asignacion) VALUES
(1, 1,    'TARJ-0001', '2024-01-10', '2024-01-15'),
(2, 3,    'TARJ-0002', '2024-02-01', '2024-02-05'),
(3, NULL, 'TARJ-0003', '2024-03-01', NULL),
(4, NULL, 'TARJ-0004', '2024-03-01', NULL),
(5, 5,    'TARJ-0005', '2024-04-01', '2024-04-02');

-- ------------------------------------------------------------
-- PRODUCTOS (envasados y granel) y subtipos
-- ------------------------------------------------------------

INSERT INTO producto (id, referencia_comercial, descripcion, precio_venta_vigente, estado_comercializacion, tipo_modalidad) VALUES
(1, 'REF-AGUA-05',  'Agua mineral 0.5L',        1.20, 'ACTIVO',   'ENVASADO'),
(2, 'REF-ACEITE-1', 'Aceite oliva 1L',         7.50, 'ACTIVO',   'ENVASADO'),
(3, 'REF-CHUCHES',  'Chucherías surtidas bolsa', 2.00, 'ACTIVO',   'ENVASADO'),
(4, 'REF-FRUTOS',   'Frutos secos mezcla',      12.00, 'ACTIVO',  'GRANEL'),
(5, 'REF-CAFE',     'Café en grano',            18.50, 'ACTIVO',  'GRANEL'),
(6, 'REF-RET-01',   'Bebida isotónica retirada', 1.80, 'RETIRADO', 'ENVASADO');

INSERT INTO producto_envasado (id, producto_id, formato_envase) VALUES
(1, 1, 'Botella 0.5L'),
(2, 2, 'Botella 1L'),
(3, 3, 'Bolsa 250g'),
(4, 6, 'Botella 0.75L');

INSERT INTO producto_granel (id, producto_id, precision_pesada) VALUES
(1, 4, 0.100),
(2, 5, 0.001);

-- ------------------------------------------------------------
-- PROVEEDORES Y ACUERDOS
-- Prov 1 suministra varios productos; producto 1 tiene varios proveedores.
-- Todos los productos tienen proveedor; proveedores tienen al menos un producto.
-- ------------------------------------------------------------

INSERT INTO proveedor (id, codigo_interno, identificacion_fiscal, razon_social, datos_contacto) VALUES
(1, 'PROV-001', 'B11111111', 'Distribuciones Centro SL', 'compras@dcentro.example | 910100001'),
(2, 'PROV-002', 'B22222222', 'Alimentos Norte SA',       'ventas@anorte.example | 910100002'),
(3, 'PROV-003', 'B33333333', 'Bebidas y Snacks SL',      'pedidos@bys.example | 910100003'),
(4, 'PROV-004', 'B44444444', 'Graneles Ibéricos SL',     'info@graneles.example | 910100004'),
(5, 'PROV-005', 'B55555555', 'Suministros Retirados SL', 'contacto@sret.example | 910100005');

INSERT INTO acuerdo_suministro (id, proveedor_id, producto_id, referencia_proveedor, precio_compra_acordado, plazo_entrega_habitual_dias) VALUES
(1,  1, 1, 'DC-AGUA-05', 0.60, 2),
(2,  3, 1, 'BYS-AGUA-05', 0.62, 3),
(3,  1, 2, 'DC-ACEITE-1', 5.20, 5),
(4,  1, 3, 'DC-CHUCHES', 1.10, 2),
(5,  4, 4, 'GI-FRUTOS', 8.00, 4),
(6,  4, 5, 'GI-CAFE', 12.50, 4),
(7,  2, 2, 'AN-ACEITE-1', 5.30, 6),
(8,  5, 6, 'SR-RET-01', 0.90, 7);

-- ------------------------------------------------------------
-- CAMPAÑAS E INSCRIPCIONES
-- Campaña 5 sin inscritos; cliente 2 sin campañas; múltiples en ambos sentidos.
-- ------------------------------------------------------------

INSERT INTO campana_promocional (id, codigo_campana, nombre, descripcion, fecha_inicio, fecha_fin) VALUES
(1, 'CMP-001', 'Verano 2026',      'Promoción de verano',      '2026-06-01', '2026-08-31'),
(2, 'CMP-002', 'Café Fidelidad',   'Descuento en café granel', '2026-01-01', '2026-12-31'),
(3, 'CMP-003', 'Snacks',           'Promoción snacks',         '2026-03-01', '2026-05-31'),
(4, 'CMP-004', 'Navidad',          'Campaña navideña',         '2026-12-01', '2026-12-31'),
(5, 'CMP-005', 'Sin inscritos',    'Campaña preparada',        '2027-01-01', '2027-03-31');

INSERT INTO inscripcion_campana (id, cliente_id, campana_id, fecha_inscripcion) VALUES
(1, 1, 1, '2026-06-02'),
(2, 1, 2, '2026-06-02'),
(3, 3, 1, '2026-06-03'),
(4, 4, 2, '2026-02-01'),
(5, 4, 3, '2026-03-05'),
(6, 5, 4, '2026-12-02');

-- ------------------------------------------------------------
-- INCIDENCIAS
-- Incidencia 1 sin asignar; empleado 2 responsable de varias (2,3); empleado 6 sin incidencias.
-- ------------------------------------------------------------

INSERT INTO incidencia (id, gasolinera_id, empleado_responsable_id, referencia_incidencia, descripcion, fecha_hora_apertura, estado) VALUES
(1, 1, NULL, 'INC-001', 'Fuga leve en surtidor 3',          '2026-05-10 08:30:00.00', 'ABIERTA'),
(2, 1, 2,    'INC-002', 'Terminal TPV reinicia',            '2026-05-11 09:00:00.00', 'EN_PROCESO'),
(3, 2, 2,    'INC-003', 'Luz de marquesina fundida',        '2026-05-12 10:15:00.00', 'ABIERTA'),
(4, 3, 3,    'INC-004', 'Stock de bolsas agotado',          '2026-05-13 11:00:00.00', 'CERRADA'),
(5, 4, 5,    'INC-005', 'Puerta cámara frigorífica no cierra','2026-05-14 12:00:00.00', 'ABIERTA');

-- ------------------------------------------------------------
-- VENTAS Y LÍNEAS
-- Ventas anónimas e identificadas, tickets con varias líneas,
-- >=10 líneas repartidas entre varios tickets.
-- Venta 4 pagada con más de un pago.
-- ------------------------------------------------------------

INSERT INTO venta (id, gasolinera_id, empleado_id, cliente_id, referencia_ticket, fecha_hora, estado_pago, importe_total) VALUES
(1, 1, 1, 1,    'TCK-2026-0001', '2026-05-01 10:00:00.00', 'PAGADA',         13.10),
(2, 1, 1, NULL, 'TCK-2026-0002', '2026-05-01 11:00:00.00', 'PAGADA',          7.50),
(3, 2, 5, 3,    'TCK-2026-0003', '2026-05-02 09:30:00.00', 'PAGADA',         24.00),
(4, 1, 3, 4,    'TCK-2026-0004', '2026-05-03 16:45:00.00', 'PAGADA',         22.70),
(5, 3, 6, NULL, 'TCK-2026-0005', '2026-05-04 12:15:00.00', 'PENDIENTE_PAGO',  3.60);

-- Línea: (venta, producto, nº, cantidad, precio aplicado, importe)
-- Venta 1: 3 líneas
INSERT INTO linea_venta (id, venta_id, producto_id, numero_linea, cantidad, precio_unitario_aplicado, importe_linea) VALUES
(1, 1, 1, 1, 2.000, 1.20,  2.40),
(2, 1, 2, 2, 1.000, 7.50,  7.50),
(3, 1, 3, 3, 1.000, 2.00,  2.00),
-- Venta 2: 1 línea
(4, 2, 2, 1, 1.000, 7.50,  7.50),
-- Venta 3: 2 líneas (granel + envasado)
(5, 3, 4, 1, 1.500, 12.00, 18.00),
(6, 3, 3, 2, 3.000, 2.00,  6.00),
-- Venta 4: 3 líneas (pagada con 2 pagos)
(7, 4, 1, 1, 1.000, 1.20,  1.20),
(8, 4, 5, 2, 0.500, 18.50, 9.25),
(9, 4, 4, 3, 1.000, 12.00, 12.00),
-- Venta 5: 2 líneas, pendiente pago
(10, 5, 1, 1, 3.000, 1.20, 3.60),
(11, 5, 3, 2, 1.000, 2.00, 2.00); -- no incluida en importe_total a propósito? No: importe_total debe ser coherente; ajustamos

-- Ajuste: venta 5 tiene dos líneas por 5.60 pero importe_total puesto 3.60 arriba.
-- Corregimos con UPDATE dentro de la carga para mantener coherencia de datos.
UPDATE venta SET importe_total = 5.60 WHERE id = 5;

-- ------------------------------------------------------------
-- PAGOS
-- Venta 4 pagada con más de un pago (efectivo + tarjeta).
-- También incluimos pagos legacy de repostaje para compatibilidad.
-- ------------------------------------------------------------

INSERT INTO pago (id, tipo_pago, venta_id, cliente_id, fecha_hora, importe, medio_pago, litros, combustible) VALUES
(1, 'COBRO_VENTA',      1, 1,    '2026-05-01 10:01:00.00', 13.10, 'TARJETA',  NULL, NULL),
(2, 'COBRO_VENTA',      2, NULL, '2026-05-01 11:01:00.00',  7.50, 'EFECTIVO', NULL, NULL),
(3, 'COBRO_VENTA',      3, 3,    '2026-05-02 09:31:00.00', 24.00, 'TARJETA',  NULL, NULL),
(4, 'COBRO_VENTA',      4, 4,    '2026-05-03 16:46:00.00', 10.00, 'EFECTIVO', NULL, NULL),
(5, 'COBRO_VENTA',      4, 4,    '2026-05-03 16:46:30.00', 12.70, 'TARJETA',  NULL, NULL),
(6, 'REPOSTAJE_LEGACY',  NULL, 1, '2026-09-29 00:00:00.00', 50.00, NULL,       26.000, 'Diesel'),
(7, 'REPOSTAJE_LEGACY',  NULL, 2, '2026-09-28 00:00:00.00', 40.00, NULL,       21.000, 'Gasoil'),
(8, 'REPOSTAJE_LEGACY',  NULL, 3, '2027-03-12 00:00:00.00', 60.00, NULL,       10.000, 'Diesel');

-- ------------------------------------------------------------
-- DEVOLUCIONES
-- Devoluciones parciales sucesivas de una misma línea (línea 1, venta 1, producto 1, cantidad 2).
-- La línea original no se modifica.
-- ------------------------------------------------------------

INSERT INTO devolucion (id, linea_venta_id, empleado_id, cantidad, motivo, fecha_hora, importe_reintegrado, apta_para_venta) VALUES
(1, 1, 1, 1.000, 'Cliente cambió de opinión', '2026-05-02 10:00:00.00', 1.20, 1),
(2, 1, 1, 1.000, 'Segundo envase defectuoso', '2026-05-03 10:00:00.00', 1.20, 0),
(3, 5, 5, 0.500, 'Peso incorrecto en envase', '2026-05-03 09:00:00.00', 6.00, 0),
(4, 7, 3, 1.000, 'Producto dañado',           '2026-05-04 17:00:00.00', 1.20, 0),
(5, 9, 3, 0.500, 'Cantidad devuelta parcial', '2026-05-05 17:00:00.00', 6.00, 0);

-- ------------------------------------------------------------
-- HISTORIAL DE PRECIOS: no se inserta manualmente aquí.
-- Se demostrará en 04_comprobaciones.sql con un UPDATE real.
-- ------------------------------------------------------------
