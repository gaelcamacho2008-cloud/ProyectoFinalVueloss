-- =====================================================================
--  DATOS DE PRUEBA: 1 vuelo Bogota -> Medellin con 46 asientos
--  (Primera 4, Segunda 12, Economica 30), todos Disponibles.
--  Ejecutar en MySQL sobre la base gestion_vuelos.
--  (Antes debes haber corrido schema.sql y arreglar_equipaje.sql)
-- =====================================================================
USE gestion_vuelos;

-- Tabla reserva (solo se crea si todavia no existe)
CREATE TABLE IF NOT EXISTS reserva (
    idreserva           INT AUTO_INCREMENT PRIMARY KEY,
    fecha_reserva       DATE NOT NULL,
    estado_reserva      VARCHAR(30) NOT NULL,
    fkid_pasajero       INT NOT NULL,
    fkid_tiquete        INT NOT NULL,
    fkid_equipaje       INT NOT NULL,
    fkid_asiento_vuelo  INT NULL,
    FOREIGN KEY (fkid_pasajero) REFERENCES pasajero(idpasajero),
    FOREIGN KEY (fkid_tiquete)  REFERENCES tiquete(idtiquete),
    FOREIGN KEY (fkid_equipaje) REFERENCES equipaje(idequipaje),
    FOREIGN KEY (fkid_asiento_vuelo) REFERENCES asiento_vuelo(idasiento_vuelo)
);

-- Aerolinea
INSERT INTO aerolinea (nombre_aerolinea, pais_origen)
SELECT 'Avianca', 'Colombia'
WHERE NOT EXISTS (SELECT 1 FROM aerolinea WHERE nombre_aerolinea = 'Avianca');
SET @idaerolinea = (SELECT idaerolinea FROM aerolinea WHERE nombre_aerolinea = 'Avianca' LIMIT 1);

-- Aeropuerto y ruta
INSERT INTO aeropuerto (iata, nombre)
SELECT 'BOG', 'El Dorado'
WHERE NOT EXISTS (SELECT 1 FROM aeropuerto WHERE iata = 'BOG');
SET @idaeropuerto = (SELECT idaeropuerto FROM aeropuerto WHERE iata = 'BOG' LIMIT 1);

INSERT INTO ruta (origen, destino, duracion, fkid_aeropuerto_ruta)
SELECT 'Bogota', 'Medellin', '1h 00m', @idaeropuerto
WHERE NOT EXISTS (SELECT 1 FROM ruta WHERE origen = 'Bogota' AND destino = 'Medellin');
SET @idruta = (SELECT idruta FROM ruta WHERE origen = 'Bogota' AND destino = 'Medellin' LIMIT 1);

-- Avion
INSERT INTO avion (modelo, capacidad_total, estado, fkid_aerolinea_avion)
VALUES ('Airbus A320 (PRUEBA)', 46, 'Disponible', @idaerolinea);
SET @idavion = LAST_INSERT_ID();

-- Distribucion de asientos (fila, columna, letra, clase). La columna vacia es el pasillo.
DROP TEMPORARY TABLE IF EXISTS tmp_asientos;
CREATE TEMPORARY TABLE tmp_asientos (fila INT, columna INT, letra CHAR(1), clase VARCHAR(30));

-- Primera: filas 1-2, "A-B"
INSERT INTO tmp_asientos
SELECT f.n, c.col, c.l, 'Primera'
FROM (SELECT 1 n UNION SELECT 2) f
CROSS JOIN (SELECT 1 col, 'A' l UNION SELECT 3, 'B') c;

-- Segunda: filas 3-5, "AB-CD"
INSERT INTO tmp_asientos
SELECT f.n, c.col, c.l, 'Segunda'
FROM (SELECT 3 n UNION SELECT 4 UNION SELECT 5) f
CROSS JOIN (SELECT 1 col, 'A' l UNION SELECT 2, 'B' UNION SELECT 4, 'C' UNION SELECT 5, 'D') c;

-- Economica: filas 6-10, "ABC-DEF"
INSERT INTO tmp_asientos
SELECT f.n, c.col, c.l, 'Economica'
FROM (SELECT 6 n UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) f
CROSS JOIN (SELECT 1 col, 'A' l UNION SELECT 2, 'B' UNION SELECT 3, 'C'
            UNION SELECT 5, 'D' UNION SELECT 6, 'E' UNION SELECT 7, 'F') c;

INSERT INTO asiento (numero_asiento, clase_asiento, estado_asiento, fkid_avion_asiento)
SELECT CONCAT(fila, letra), clase, 'Disponible', @idavion
FROM tmp_asientos ORDER BY fila, columna;

INSERT INTO configuracion_asiento (fila, columna, pasillo, fkid_asiento_conf)
SELECT t.fila, t.columna, FALSE, a.idasiento
FROM tmp_asientos t
JOIN asiento a ON a.fkid_avion_asiento = @idavion
              AND a.numero_asiento = CONCAT(t.fila, t.letra);

-- Vuelo (dentro de 7 dias) y sus asientos por vuelo
INSERT INTO vuelo (numero_vuelo, tipo_vuelo, fecha_salida, hora_salida,
                   fecha_llegada, hora_llegada, estado, fkid_ruta, fkid_avion)
VALUES ('AV101', 'Nacional', CURDATE() + INTERVAL 7 DAY, '08:30',
        CURDATE() + INTERVAL 7 DAY, '09:30', 'Programado', @idruta, @idavion);
SET @idvuelo = LAST_INSERT_ID();

INSERT INTO asiento_vuelo (fkid_vuelo, fkid_asiento, estado)
SELECT @idvuelo, idasiento, 'Disponible'
FROM asiento WHERE fkid_avion_asiento = @idavion;

DROP TEMPORARY TABLE tmp_asientos;

-- Resumen: busca este vuelo en la app con esta fecha
SELECT v.numero_vuelo, r.origen, r.destino, v.fecha_salida, v.hora_salida,
       (SELECT COUNT(*) FROM asiento_vuelo WHERE fkid_vuelo = v.idvuelo) AS asientos
FROM vuelo v JOIN ruta r ON r.idruta = v.fkid_ruta
WHERE v.idvuelo = @idvuelo;
