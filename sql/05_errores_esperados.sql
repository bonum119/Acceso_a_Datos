-- ============================================================
-- 05_errores_esperados.sql
-- Fase 1 - Comprobaciones que DEBEN FALLAR
--
-- NO forma parte de la preparación inicial (01 -> 02 -> 03).
-- Ejecutar después de 04_comprobaciones.sql, UNA INSTRUCCIÓN A LA VEZ,
-- para observar cada error esperado sin interrumpir la carga de datos.
-- No se desactivan claves foráneas en ningún momento.
-- ============================================================

USE gasolinera_ampliacion;

-- E1. Referencia de negocio duplicada (gasolinera.codigo_interno UNIQUE).
-- Esperado: ERROR 1062 Duplicate entry.
INSERT INTO gasolinera (codigo_interno, nombre_comercial, direccion, telefono, fecha_apertura)
VALUES ('G-001', 'Duplicada', 'Dir', '900000000', '2026-01-01');

-- E2. Referencia de negocio duplicada (producto.referencia_comercial UNIQUE).
-- Esperado: ERROR 1062 Duplicate entry.
INSERT INTO producto (referencia_comercial, descripcion, precio_venta_vigente, estado_comercializacion, tipo_modalidad)
VALUES ('REF-AGUA-05', 'Duplicado', 1.00, 'ACTIVO', 'ENVASADO');

-- E3. Asociación repetida (misma cliente-campaña UNIQUE).
-- Esperado: ERROR 1062 Duplicate entry.
INSERT INTO inscripcion_campana (cliente_id, campana_id, fecha_inscripcion)
VALUES (1, 1, '2026-06-10');

-- E4. Asociación repetida (mismo proveedor-producto UNIQUE).
-- Esperado: ERROR 1062 Duplicate entry.
INSERT INTO acuerdo_suministro (proveedor_id, producto_id, referencia_proveedor, precio_compra_acordado, plazo_entrega_habitual_dias)
VALUES (1, 1, 'OTRA-REF', 0.70, 2);

-- E5. Referencia a registro inexistente (FK venta.cliente_id).
-- Esperado: ERROR 1452 Cannot add or update a child row: a foreign key constraint fails.
INSERT INTO venta (gasolinera_id, empleado_id, cliente_id, referencia_ticket, fecha_hora, estado_pago, importe_total)
VALUES (1, 1, 9999, 'TCK-ERR-001', '2026-05-10 10:00:00.00', 'PENDIENTE_PAGO', 10.00);

-- E6. Referencia a registro inexistente (FK surtidor.gasolinera_id).
-- Esperado: ERROR 1452 Cannot add or update a child row: a foreign key constraint fails.
INSERT INTO surtidor (gasolinera_id, codigo_equipo, numero_visible, tipo_combustible, estado_servicio)
VALUES (9999, 'EQ-ERR', 1, 'Diésel', 'ACTIVO');

-- E7. Configuración duplicada para la misma estación (1:1).
-- Esperado: ERROR 1062 Duplicate entry por uq_configuracion_gasolinera.
INSERT INTO configuracion_facturacion (gasolinera_id, codigo_configuracion, serie_tickets, siguiente_numero_ticket, texto_pie)
VALUES (1, 'CFG-DUP', 'Z', 1, 'Duplicada');

-- E8. Tarjeta asignada a cliente que ya tiene tarjeta (UNIQUE cliente_id).
-- Esperado: ERROR 1062 Duplicate entry.
UPDATE tarjeta_fidelizacion SET cliente_id = 1, fecha_asignacion = '2026-05-01' WHERE id = 3;

-- E9. Pago COBRO_VENTA sin venta_id/medio_pago (CHECK de coherencia).
-- Esperado: ERROR 3819 Check constraint is violated.
INSERT INTO pago (tipo_pago, venta_id, cliente_id, fecha_hora, importe, medio_pago, litros, combustible)
VALUES ('COBRO_VENTA', NULL, 1, '2026-05-10 10:00:00.00', 5.00, NULL, NULL, NULL);

-- E10. Precio de producto <= 0 (CHECK).
-- Esperado: ERROR 3819 Check constraint is violated.
INSERT INTO producto (referencia_comercial, descripcion, precio_venta_vigente, estado_comercializacion, tipo_modalidad)
VALUES ('REF-ERR', 'Precio inválido', 0.00, 'ACTIVO', 'ENVASADO');
