-- ============================================================
-- 04_comprobaciones.sql
-- Fase 1 - Comprobaciones del diseño y trigger
-- Ejecutar después de 03_datos.sql.
--
-- IMPORTANTE:
-- - Este script solo contiene comprobaciones que DEBEN FUNCIONAR.
-- - Las comprobaciones que DEBEN FALLAR están en 05_errores_esperados.sql
--   y se ejecutan aparte, una a una, para no interrumpir la preparación.
-- - No se desactivan claves foráneas.
-- ============================================================

USE gasolinera_ampliacion;

-- ============================================================
-- A. CONSULTAS DE VERIFICACIÓN DE DATOS
-- ============================================================

-- A1. Varias estaciones con su configuración y surtidores.
-- Esperado: 5 estaciones, cada una con exactamente 1 configuración.
SELECT g.codigo_interno, g.nombre_comercial, cf.codigo_configuracion,
       cf.serie_tickets, cf.siguiente_numero_ticket
FROM gasolinera g
JOIN configuracion_facturacion cf ON cf.gasolinera_id = g.id
ORDER BY g.codigo_interno;

-- Esperado: G-001 tiene 3 surtidores; las demás al menos 1.
SELECT g.codigo_interno, COUNT(s.id) AS num_surtidores
FROM gasolinera g
JOIN surtidor s ON s.gasolinera_id = g.id
GROUP BY g.id, g.codigo_interno
ORDER BY g.codigo_interno;

-- A2. Clientes con y sin tarjeta; tarjetas sin asignar.
-- Esperado: clientes 1,3,5 con tarjeta; 2,4 sin tarjeta.
SELECT c.codigo_cliente, c.nombre, c.matricula, t.numero_tarjeta, t.fecha_asignacion
FROM cliente c
LEFT JOIN tarjeta_fidelizacion t ON t.cliente_id = c.id
ORDER BY c.codigo_cliente;

-- Esperado: TARJ-0003 y TARJ-0004 sin cliente.
SELECT numero_tarjeta, cliente_id, fecha_emision, fecha_asignacion
FROM tarjeta_fidelizacion
WHERE cliente_id IS NULL;

-- A3. Personal sin supervisor, con supervisor y alguien que supervisa a varios.
-- Esperado: EMP-001 y EMP-004 y EMP-006 sin supervisor; EMP-001 supervisa a EMP-002 y EMP-003.
SELECT e.numero_interno, e.nombre, s.numero_interno AS supervisor
FROM empleado e
LEFT JOIN empleado s ON e.supervisor_id = s.id
ORDER BY e.numero_interno;

SELECT s.numero_interno AS supervisor, COUNT(e.id) AS num_supervisados
FROM empleado s
JOIN empleado e ON e.supervisor_id = s.id
GROUP BY s.id, s.numero_interno;

-- A4. Funciones simultáneas, empleado sin funciones y función recuperada.
-- Esperado: EMP-001 tiene CAJERO y EXPENDEDOR vigentes simultáneamente.
SELECT e.numero_interno, af.tipo_funcion, af.fecha_inicio, af.fecha_fin
FROM empleado e
JOIN asignacion_funcion af ON af.empleado_id = e.id
WHERE e.numero_interno = 'EMP-001'
ORDER BY af.fecha_inicio;

-- Esperado: EMP-004 sin filas en asignacion_funcion.
SELECT e.numero_interno, af.id AS asignacion_id
FROM empleado e
LEFT JOIN asignacion_funcion af ON af.empleado_id = e.id
WHERE e.numero_interno = 'EMP-004';

-- Esperado: EMP-005 tiene CAJERO finalizado (2023-12-31) y CAJERO vigente desde 2024-06-01.
SELECT e.numero_interno, af.tipo_funcion, af.fecha_inicio, af.fecha_fin
FROM empleado e
JOIN asignacion_funcion af ON af.empleado_id = e.id
WHERE e.numero_interno = 'EMP-005' AND af.tipo_funcion = 'CAJERO'
ORDER BY af.fecha_inicio;

-- A5. Productos de dos modalidades.
SELECT p.referencia_comercial, p.tipo_modalidad, p.precio_venta_vigente,
       pe.formato_envase, pg.precision_pesada
FROM producto p
LEFT JOIN producto_envasado pe ON pe.producto_id = p.id
LEFT JOIN producto_granel pg ON pg.producto_id = p.id
ORDER BY p.referencia_comercial;

-- A6. Proveedor suministra varios productos; producto con varios proveedores.
-- Esperado: PROV-001 suministra 3 productos.
SELECT pr.codigo_interno, COUNT(a.producto_id) AS productos_suministrados
FROM proveedor pr
JOIN acuerdo_suministro a ON a.proveedor_id = pr.id
GROUP BY pr.id, pr.codigo_interno
ORDER BY pr.codigo_interno;

-- Esperado: REF-AGUA-05 y REF-ACEITE-1 tienen 2 proveedores.
SELECT p.referencia_comercial, COUNT(a.proveedor_id) AS num_proveedores
FROM producto p
JOIN acuerdo_suministro a ON a.producto_id = p.id
GROUP BY p.id, p.referencia_comercial
HAVING COUNT(a.proveedor_id) > 1;

-- A7. Campañas: sin inscritos, cliente sin campañas, participaciones múltiples.
-- Esperado: CMP-005 sin inscripciones.
SELECT c.codigo_campana, COUNT(i.id) AS inscritos
FROM campana_promocional c
LEFT JOIN inscripcion_campana i ON i.campana_id = c.id
GROUP BY c.id, c.codigo_campana
ORDER BY c.codigo_campana;

-- Esperado: CLI-002 sin inscripciones.
SELECT c.codigo_cliente, COUNT(i.id) AS inscripciones
FROM cliente c
LEFT JOIN inscripcion_campana i ON i.cliente_id = c.id
WHERE c.codigo_cliente = 'CLI-002'
GROUP BY c.id, c.codigo_cliente;

-- A8. Incidencias: sin asignar, empleado sin incidencias, empleado con varias.
SELECT referencia_incidencia, empleado_responsable_id FROM incidencia WHERE empleado_responsable_id IS NULL;
SELECT e.numero_interno, COUNT(i.id) AS incidencias
FROM empleado e
LEFT JOIN incidencia i ON i.empleado_responsable_id = e.id
GROUP BY e.id, e.numero_interno
ORDER BY incidencias DESC, e.numero_interno;

-- A9. Ventas anónimas e identificadas, tickets con varias líneas, venta con varios pagos.
SELECT referencia_ticket, cliente_id, importe_total, estado_pago FROM venta ORDER BY referencia_ticket;
SELECT v.referencia_ticket, COUNT(lv.id) AS lineas
FROM venta v JOIN linea_venta lv ON lv.venta_id = v.id
GROUP BY v.id, v.referencia_ticket;
SELECT v.referencia_ticket, COUNT(p.id) AS num_pagos, SUM(p.importe) AS total_pagado
FROM venta v JOIN pago p ON p.venta_id = v.id
GROUP BY v.id, v.referencia_ticket
HAVING COUNT(p.id) > 1;

-- A10. Devoluciones parciales sucesivas de la misma línea.
-- Esperado: línea 1 tiene dos devoluciones de 1.000, cantidad comprada 2.000.
SELECT lv.id AS linea_venta_id, lv.cantidad AS cantidad_comprada,
       d.id AS devolucion_id, d.cantidad AS cantidad_devuelta, d.importe_reintegrado,
       d.fecha_hora
FROM linea_venta lv
JOIN devolucion d ON d.linea_venta_id = lv.id
WHERE lv.id = 1
ORDER BY d.fecha_hora;
SELECT lv.id, lv.cantidad AS comprada, SUM(d.cantidad) AS devuelta_total,
       lv.importe_linea, SUM(d.importe_reintegrado) AS reintegrado_total
FROM linea_venta lv
JOIN devolucion d ON d.linea_venta_id = lv.id
WHERE lv.id = 1
GROUP BY lv.id, lv.cantidad, lv.importe_linea;

-- ============================================================
-- B. TRIGGER DE HISTORIAL DE PRECIOS
-- ============================================================

-- B1. Cambio real de precio: debe generar una entrada en historial.
-- Estado antes:
SELECT id, referencia_comercial, precio_venta_vigente FROM producto WHERE referencia_comercial = 'REF-AGUA-05';
SELECT COUNT(*) AS historial_antes FROM historial_precio_producto WHERE producto_id = 1;

UPDATE producto
SET precio_venta_vigente = 1.35
WHERE referencia_comercial = 'REF-AGUA-05';

-- Esperado: precio_venta_vigente = 1.35 y una fila en historial con anterior 1.20, nuevo 1.35.
SELECT id, referencia_comercial, precio_venta_vigente FROM producto WHERE referencia_comercial = 'REF-AGUA-05';
SELECT producto_id, precio_anterior, precio_nuevo, fecha_hora_cambio
FROM historial_precio_producto
WHERE producto_id = 1
ORDER BY fecha_hora_cambio DESC;

-- B2. Actualización al mismo precio: NO debe generar entrada.
SELECT COUNT(*) AS historial_antes_mismo_precio FROM historial_precio_producto WHERE producto_id = 1;
UPDATE producto SET precio_venta_vigente = 1.35 WHERE referencia_comercial = 'REF-AGUA-05';
-- Esperado: el contador no cambia.
SELECT COUNT(*) AS historial_despues_mismo_precio FROM historial_precio_producto WHERE producto_id = 1;

-- B3. Actualización solo de descripción: NO debe generar entrada.
SELECT COUNT(*) AS historial_antes_descripcion FROM historial_precio_producto WHERE producto_id = 1;
UPDATE producto SET descripcion = 'Agua mineral 0.5L (envase PET)' WHERE referencia_comercial = 'REF-AGUA-05';
-- Esperado: el contador no cambia.
SELECT COUNT(*) AS historial_despues_descripcion FROM historial_precio_producto WHERE producto_id = 1;

-- B4. Venta anterior conserva su precio aplicado aunque cambie el catálogo.
-- Esperado: linea_venta 1 sigue con precio_unitario_aplicado 1.20.
SELECT lv.id, p.referencia_comercial, p.precio_venta_vigente AS precio_actual_catalogo,
       lv.precio_unitario_aplicado AS precio_cobrado
FROM linea_venta lv
JOIN producto p ON p.id = lv.producto_id
WHERE lv.id = 1;

-- B5. Cambio de precio dentro de transacción con ROLLBACK.
-- Esperado: ni el precio ni el historial quedan modificados tras el rollback.
SELECT precio_venta_vigente FROM producto WHERE id = 2; -- 7.50
SELECT COUNT(*) AS historial_antes_rollback FROM historial_precio_producto WHERE producto_id = 2;

START TRANSACTION;
UPDATE producto SET precio_venta_vigente = 7.99 WHERE id = 2;
-- Dentro de la transacción se ve el cambio (lectura en la misma sesión).
SELECT precio_venta_vigente AS precio_dentro_transaccion FROM producto WHERE id = 2;
SELECT COUNT(*) AS historial_dentro_transaccion FROM historial_precio_producto WHERE producto_id = 2;
ROLLBACK;

-- Tras ROLLBACK: precio vuelve a 7.50 y el historial no conserva la entrada.
SELECT precio_venta_vigente AS precio_tras_rollback FROM producto WHERE id = 2;
SELECT COUNT(*) AS historial_tras_rollback FROM historial_precio_producto WHERE producto_id = 2;

-- ============================================================
-- C. RESTRICCIONES QUE DEBEN RECHAZAR OPERACIONES
-- Las comprobaciones deliberadamente fallidas se han separado en
-- 05_errores_esperados.sql para que no interrumpan este script.
-- ============================================================

-- ============================================================
-- D. CASOS PENDIENTES DE GARANTÍA AUTOMÁTICA (FASE 2)
-- No se presentan como rechazo automático en esta fase.
-- ============================================================

-- D1. Alta atómica gasolinera + configuración.
-- Riesgo: se puede insertar gasolinera sin configuración si no se usa transacción.
-- Tratamiento propuesto: servicio JDBC transaccional que inserte ambas y haga COMMIT único.

-- D2. No retirar el último surtidor de una estación.
-- Riesgo: DELETE de surtidor permitido si hay más de 0 antes; la BD no calcula "último".
-- Tratamiento propuesto: transacción con SELECT COUNT(*) ... FOR UPDATE / validación previa.

-- D3. No eliminar el último acuerdo dejando aislado proveedor o producto.
-- Tratamiento propuesto: transacción de baja con comprobación de agregados mínimos.

-- D4. No solapamiento de misma función para la misma persona.
-- Riesgo: dos CAJERO vigentes solapados podrían insertarse.
-- Tratamiento propuesto: validación transaccional con bloqueo y comprobación de rangos.

-- D5. Ciclos de supervisión.
-- Riesgo: A supervisa B, B supervisa A; CHECK simple no lo detecta.
-- Tratamiento propuesto: recorrido de cadena de supervisores en aplicación antes de UPDATE.

-- D6. Devoluciones acumuladas superiores a cantidad/importe de línea.
-- Riesgo: dos transacciones concurrentes podrían pasar la validación.
-- Tratamiento propuesto: SELECT ... FOR UPDATE sobre linea_venta y suma de devoluciones.

-- D7. Venta PAGADA con suma de pagos distinta al importe_total.
-- Tratamiento propuesto: transacción de confirmación de cobro que verifique SUM(pago.importe).
