-- =====================================================================
--  ACTUALIZACION AUTOMATICA DEL ESTADO DE LOS VUELOS (opcional)
--  Ejecutar en MySQL sobre la base gestion_vuelos.
--
--  La aplicacion ya actualiza los estados sola cada vez que se listan o
--  buscan vuelos, se crea/edita uno o se vende un tiquete. Este evento
--  hace lo mismo DENTRO de MySQL cada minuto, aunque la aplicacion este
--  cerrada, para que el avion quede libre justo a la hora de llegada.
--
--  Reglas (hora de Colombia = UTC-5, sin horario de verano):
--    llegada ya paso            -> 'Finalizado'  (el avion queda libre)
--    salida paso, llegada no    -> 'En vuelo'
--    'Cancelado' nunca se toca.
-- =====================================================================
USE gestion_vuelos;

-- Activa el programador de eventos (necesita permisos de administrador).
-- Para que quede activo siempre, agrega  event_scheduler=ON  en my.ini / my.cnf.
SET GLOBAL event_scheduler = ON;

DROP EVENT IF EXISTS ev_actualizar_estado_vuelos;

DELIMITER $$
CREATE EVENT ev_actualizar_estado_vuelos
ON SCHEDULE EVERY 1 MINUTE
DO
BEGIN
    DECLARE ahora DATETIME DEFAULT (UTC_TIMESTAMP() - INTERVAL 5 HOUR);

    UPDATE vuelo
       SET estado = 'Finalizado'
     WHERE estado NOT IN ('Finalizado', 'Cancelado')
       AND TIMESTAMP(fecha_llegada, hora_llegada) <= ahora;

    UPDATE vuelo
       SET estado = 'En vuelo'
     WHERE estado = 'Programado'
       AND TIMESTAMP(fecha_salida, hora_salida) <= ahora;
END$$
DELIMITER ;

-- Comprobar que el evento existe y esta activo:
-- SHOW EVENTS FROM gestion_vuelos;
