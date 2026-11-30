-- Esquema mínimo para guardar las clases actuales (Cliente y Pago legacy)
-- en MySQL. No requiere tener MySQL instalado para leerlo; ejecútalo cuando tengas servidor.

CREATE DATABASE IF NOT EXISTS gasolinera_ia
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;
USE gasolinera_ia;

CREATE TABLE IF NOT EXISTS clientes (
  id        INT NOT NULL,
  nombre    VARCHAR(120) NOT NULL,
  telefono  VARCHAR(30)  NOT NULL,
  matricula VARCHAR(20)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_clientes_matricula (matricula)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
  id          INT NOT NULL,
  id_cliente  VARCHAR(20)  NOT NULL,
  fecha       DATETIME     NOT NULL,
  importe     DOUBLE       NOT NULL,
  litros      DOUBLE       NOT NULL,
  combustible VARCHAR(40)  NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;
