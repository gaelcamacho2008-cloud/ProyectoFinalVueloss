-- =====================================================================
--  UN PASAJERO = UN ASIENTO POR VUELO  (y un asiento = un pasajero)
--  Ejecutar en MySQL sobre la base gestion_vuelos. Es OPCIONAL: la
--  aplicacion ya aplica la regla, esto la refuerza dentro de la base
--  de datos (por si alguien inserta reservas directamente en MySQL).
--
--  Una reserva "activa" es la que NO esta Cancelada ni Anulada.
-- =====================================================================
USE gestion_vuelos;

-- ---------------------------------------------------------------------
-- 1) DIAGNOSTICO: pasajeros que YA tienen mas de un asiento en un vuelo.
--    Si devuelve filas, hay que cancelar/eliminar las sobrantes antes de
--    que la regla se pueda cumplir.
-- ---------------------------------------------------------------------
SELECT p.numero_documento, p.nombre_completo, v.numero_vuelo,
       COUNT(*) AS reservas_activas, GROUP_CONCAT(r.idreserva) AS reservas
FROM reserva r
JOIN pasajero p ON p.idpasajero = r.fkid_pasajero
JOIN tiquete  t ON t.idtiquete  = r.fkid_tiquete
JOIN vuelo    v ON v.idvuelo    = t.fkid_vuelo
WHERE LOWER(r.estado_reserva) NOT LIKE 'cancel%'
  AND LOWER(r.estado_reserva) NOT LIKE 'anul%'
GROUP BY p.idpasajero, v.idvuelo
HAVING COUNT(*) > 1;

-- Asientos que tienen mas de una reserva activa:
SELECT r.fkid_asiento_vuelo, COUNT(*) AS reservas_activas, GROUP_CONCAT(r.idreserva) AS reservas
FROM reserva r
WHERE r.fkid_asiento_vuelo IS NOT NULL
  AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
  AND LOWER(r.estado_reserva) NOT LIKE 'anul%'
GROUP BY r.fkid_asiento_vuelo
HAVING COUNT(*) > 1;

-- ---------------------------------------------------------------------
-- 2) REGLA EN LA BASE DE DATOS (triggers)
-- ---------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_reserva_un_asiento_ins;
DROP TRIGGER IF EXISTS trg_reserva_un_asiento_upd;

DELIMITER $$

CREATE TRIGGER trg_reserva_un_asiento_ins
BEFORE INSERT ON reserva
FOR EACH ROW
BEGIN
    DECLARE v_vuelo INT;

    IF LOWER(NEW.estado_reserva) NOT LIKE 'cancel%'
       AND LOWER(NEW.estado_reserva) NOT LIKE 'anul%' THEN

        SELECT fkid_vuelo INTO v_vuelo FROM tiquete WHERE idtiquete = NEW.fkid_tiquete;

        IF EXISTS (SELECT 1
                     FROM reserva r
                     JOIN tiquete t ON t.idtiquete = r.fkid_tiquete
                    WHERE r.fkid_pasajero = NEW.fkid_pasajero
                      AND t.fkid_vuelo = v_vuelo
                      AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
                      AND LOWER(r.estado_reserva) NOT LIKE 'anul%') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El pasajero ya tiene un asiento en este vuelo';
        END IF;

        IF NEW.fkid_asiento_vuelo IS NOT NULL
           AND EXISTS (SELECT 1
                         FROM reserva r
                        WHERE r.fkid_asiento_vuelo = NEW.fkid_asiento_vuelo
                          AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
                          AND LOWER(r.estado_reserva) NOT LIKE 'anul%') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El asiento ya esta asignado a otro pasajero';
        END IF;
    END IF;
END$$

CREATE TRIGGER trg_reserva_un_asiento_upd
BEFORE UPDATE ON reserva
FOR EACH ROW
BEGIN
    DECLARE v_vuelo INT;

    IF LOWER(NEW.estado_reserva) NOT LIKE 'cancel%'
       AND LOWER(NEW.estado_reserva) NOT LIKE 'anul%' THEN

        SELECT fkid_vuelo INTO v_vuelo FROM tiquete WHERE idtiquete = NEW.fkid_tiquete;

        IF EXISTS (SELECT 1
                     FROM reserva r
                     JOIN tiquete t ON t.idtiquete = r.fkid_tiquete
                    WHERE r.idreserva <> OLD.idreserva
                      AND r.fkid_pasajero = NEW.fkid_pasajero
                      AND t.fkid_vuelo = v_vuelo
                      AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
                      AND LOWER(r.estado_reserva) NOT LIKE 'anul%') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El pasajero ya tiene un asiento en este vuelo';
        END IF;

        IF NEW.fkid_asiento_vuelo IS NOT NULL
           AND EXISTS (SELECT 1
                         FROM reserva r
                        WHERE r.idreserva <> OLD.idreserva
                          AND r.fkid_asiento_vuelo = NEW.fkid_asiento_vuelo
                          AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
                          AND LOWER(r.estado_reserva) NOT LIKE 'anul%') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El asiento ya esta asignado a otro pasajero';
        END IF;
    END IF;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 3) ASIENTOS "FANTASMA": marcados Ocupado pero sin ninguna reserva activa
--    (quedaron asi cuando alguien eligio asiento y abandono la compra en
--    versiones anteriores). La aplicacion nueva ya los libera sola.
--    Ejecuta primero el SELECT; el UPDATE esta comentado a proposito:
--    hazlo solo cuando NADIE este comprando un tiquete en ese momento.
-- ---------------------------------------------------------------------
SELECT av.idasiento_vuelo, v.numero_vuelo, a.numero_asiento
FROM asiento_vuelo av
JOIN vuelo   v ON v.idvuelo   = av.fkid_vuelo
JOIN asiento a ON a.idasiento = av.fkid_asiento
WHERE av.estado = 'Ocupado'
  AND NOT EXISTS (SELECT 1 FROM reserva r
                   WHERE r.fkid_asiento_vuelo = av.idasiento_vuelo
                     AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
                     AND LOWER(r.estado_reserva) NOT LIKE 'anul%');

-- UPDATE asiento_vuelo av
--    SET av.estado = 'Disponible'
--  WHERE av.estado = 'Ocupado'
--    AND NOT EXISTS (SELECT 1 FROM reserva r
--                     WHERE r.fkid_asiento_vuelo = av.idasiento_vuelo
--                       AND LOWER(r.estado_reserva) NOT LIKE 'cancel%'
--                       AND LOWER(r.estado_reserva) NOT LIKE 'anul%');
