-- ============================================================
-- 02_triggers.sql
-- Fase 1 - Trigger obligatorio de historial de precios
-- Ejecutar después de 01_esquema.sql sobre la misma BD.
-- ============================================================

USE gasolinera_ampliacion;

DROP TRIGGER IF EXISTS trg_producto_historial_precio_au;

DELIMITER $$

CREATE TRIGGER trg_producto_historial_precio_au
AFTER UPDATE ON producto
FOR EACH ROW
BEGIN
  -- Solo registrar cuando el precio de venta vigente cambia realmente.
  -- No se dispara en INSERT, no se dispara por cambios en descripción u
  -- otros campos, y no se dispara si se guarda el mismo precio.
  -- En InnoDB, si la transacción que modifica el precio hace ROLLBACK,
  -- también se deshace esta inserción en el historial.
  IF NOT (OLD.precio_venta_vigente <=> NEW.precio_venta_vigente) THEN
    INSERT INTO historial_precio_producto (
      producto_id,
      precio_anterior,
      precio_nuevo,
      fecha_hora_cambio
    ) VALUES (
      OLD.id,
      OLD.precio_venta_vigente,
      NEW.precio_venta_vigente,
      CURRENT_TIMESTAMP(2)
    );
  END IF;
END$$

DELIMITER ;
