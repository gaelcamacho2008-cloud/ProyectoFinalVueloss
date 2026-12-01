-- ============================================================
--  ARREGLO DE LA TABLA `equipaje`  (version segura / re-ejecutable)
--
--  Puedes correr este script las veces que quieras: revisa antes
--  que columna existe y solo hace lo que falta. No da error si la
--  columna ya estaba creada (por eso reemplaza al script anterior,
--  que se rompio a la mitad).
-- ============================================================

USE gestion_vuelos;

-- ------------------------------------------------------------
-- PASO 0 (opcional): mira como esta tu tabla ahora mismo.
--   DESCRIBE equipaje;
-- ------------------------------------------------------------


-- ------------------------------------------------------------
-- PASO 1: columna estado_equipaje
--   Caso A: existe `estado`           -> se renombra a estado_equipaje
--   Caso B: no existe ninguna         -> se crea estado_equipaje
--   Caso C: ya existe estado_equipaje -> no hace nada
-- ------------------------------------------------------------
SET @sql = (
    SELECT CASE
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                     WHERE TABLE_SCHEMA = DATABASE()
                       AND TABLE_NAME = 'equipaje'
                       AND COLUMN_NAME = 'estado_equipaje')
            THEN 'SELECT ''estado_equipaje ya existe'' AS aviso'
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                     WHERE TABLE_SCHEMA = DATABASE()
                       AND TABLE_NAME = 'equipaje'
                       AND COLUMN_NAME = 'estado')
            THEN 'ALTER TABLE equipaje CHANGE COLUMN `estado` `estado_equipaje` VARCHAR(30) NOT NULL DEFAULT ''Registrado'''
        ELSE 'ALTER TABLE equipaje ADD COLUMN `estado_equipaje` VARCHAR(30) NOT NULL DEFAULT ''Registrado'''
    END
);
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;


-- ------------------------------------------------------------
-- PASO 2: columna nombre_pasajero
-- ------------------------------------------------------------
SET @sql = (
    SELECT CASE
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                     WHERE TABLE_SCHEMA = DATABASE()
                       AND TABLE_NAME = 'equipaje'
                       AND COLUMN_NAME = 'nombre_pasajero')
            THEN 'SELECT ''nombre_pasajero ya existe'' AS aviso'
        ELSE 'ALTER TABLE equipaje ADD COLUMN `nombre_pasajero` VARCHAR(100) NOT NULL DEFAULT '''' AFTER `idequipaje`'
    END
);
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;


-- ------------------------------------------------------------
-- PASO 3: columna fkid_pasajero_equipaje
-- ------------------------------------------------------------
SET @sql = (
    SELECT CASE
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                     WHERE TABLE_SCHEMA = DATABASE()
                       AND TABLE_NAME = 'equipaje'
                       AND COLUMN_NAME = 'fkid_pasajero_equipaje')
            THEN 'SELECT ''fkid_pasajero_equipaje ya existe'' AS aviso'
        ELSE 'ALTER TABLE equipaje ADD COLUMN `fkid_pasajero_equipaje` INT NULL'
    END
);
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;


-- ------------------------------------------------------------
-- PASO 4: llave foranea hacia pasajero (solo si no existe)
-- ------------------------------------------------------------
SET @sql = (
    SELECT CASE
        WHEN EXISTS (SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
                     WHERE TABLE_SCHEMA = DATABASE()
                       AND TABLE_NAME = 'equipaje'
                       AND CONSTRAINT_NAME = 'fk_equipaje_pasajero')
            THEN 'SELECT ''la llave foranea ya existe'' AS aviso'
        ELSE 'ALTER TABLE equipaje ADD CONSTRAINT `fk_equipaje_pasajero` FOREIGN KEY (`fkid_pasajero_equipaje`) REFERENCES `pasajero` (`idpasajero`) ON DELETE SET NULL'
    END
);
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;


-- ------------------------------------------------------------
-- PASO 5: verificacion final.
-- Debes ver estas columnas: idequipaje, nombre_pasajero, peso,
-- tipo_equipaje, costo_adicional, estado_equipaje, fkid_pasajero_equipaje
-- ------------------------------------------------------------
DESCRIBE equipaje;
