-- =====================================================================
-- Esquema de base de datos para ProyectoFinal_Vuelos
-- Base de datos: gestion_vuelos (ver Conexion.java)
-- Ejecutar completo la primera vez. Usa IF NOT EXISTS para no romper
-- nada si algunas tablas (usuario, avion, aerolinea, asiento,
-- configuracion_asiento) ya existen en tu base de datos.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS gestion_vuelos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gestion_vuelos;

-- ============================
-- USUARIOS (Loginn / GestionUsuarios)
-- ============================
CREATE TABLE IF NOT EXISTS usuario (
    idusuario       INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario  VARCHAR(50)  NOT NULL UNIQUE,
    contraseña      VARCHAR(100) NOT NULL,
    rol             VARCHAR(30)  NOT NULL,
    estado          VARCHAR(20)  NOT NULL DEFAULT 'Activo'
);

-- Usuario administrador de ejemplo para poder iniciar sesión.
-- Cambia la contraseña después del primer ingreso.
-- 'admin123' queda en texto plano solo como semilla: la aplicación la convierte
-- automáticamente a hash BCrypt en el primer inicio de sesión exitoso.
INSERT INTO usuario (nombre_usuario, contraseña, rol, estado)
SELECT 'admin', 'admin123', 'Administrador', 'Activo'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE nombre_usuario = 'admin');

-- ============================
-- AEROLINEAS y AVIONES (GestionAviones, ya funcional)
-- ============================
CREATE TABLE IF NOT EXISTS aerolinea (
    idaerolinea      INT AUTO_INCREMENT PRIMARY KEY,
    nombre_aerolinea VARCHAR(100) NOT NULL,
    pais_origen      VARCHAR(100) NOT NULL DEFAULT ''
);

-- Si la tabla aerolinea ya existia sin la columna pais_origen (proyectos
-- creados antes de la pantalla CrearAerolinea), agregala manualmente:
-- ALTER TABLE aerolinea ADD COLUMN pais_origen VARCHAR(100) NOT NULL DEFAULT '';

CREATE TABLE IF NOT EXISTS avion (
    idavion               INT AUTO_INCREMENT PRIMARY KEY,
    modelo                VARCHAR(50)  NOT NULL,
    capacidad_total       INT          NOT NULL,
    estado                VARCHAR(30)  NOT NULL,
    fkid_aerolinea_avion  INT          NOT NULL,
    FOREIGN KEY (fkid_aerolinea_avion) REFERENCES aerolinea(idaerolinea)
);

CREATE TABLE IF NOT EXISTS asiento (
    idasiento           INT AUTO_INCREMENT PRIMARY KEY,
    numero_asiento      VARCHAR(10) NOT NULL,
    clase_asiento       VARCHAR(30) NOT NULL,
    estado_asiento      VARCHAR(30) NOT NULL,
    fkid_avion_asiento  INT NOT NULL,
    FOREIGN KEY (fkid_avion_asiento) REFERENCES avion(idavion)
);

CREATE TABLE IF NOT EXISTS configuracion_asiento (
    idconfiguracion    INT AUTO_INCREMENT PRIMARY KEY,
    fila               INT NOT NULL,
    columna            INT NOT NULL,
    pasillo            BOOLEAN NOT NULL DEFAULT FALSE,
    fkid_asiento_conf  INT NOT NULL,
    FOREIGN KEY (fkid_asiento_conf) REFERENCES asiento(idasiento)
);

-- ============================
-- AEROPUERTOS y RUTAS (usadas por RutaDAO / Gestion de Vuelos)
-- ============================
CREATE TABLE IF NOT EXISTS aeropuerto (
    idaeropuerto  INT AUTO_INCREMENT PRIMARY KEY,
    iata          VARCHAR(5)   NOT NULL,
    nombre        VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS ruta (
    idruta                INT AUTO_INCREMENT PRIMARY KEY,
    origen                VARCHAR(100) NOT NULL,
    destino               VARCHAR(100) NOT NULL,
    duracion              VARCHAR(20),
    fkid_aeropuerto_ruta  INT NOT NULL,
    FOREIGN KEY (fkid_aeropuerto_ruta) REFERENCES aeropuerto(idaeropuerto)
);

-- ============================
-- VUELOS (GestionVuelos / VueloDAO)
-- ============================
CREATE TABLE IF NOT EXISTS vuelo (
    idvuelo           INT AUTO_INCREMENT PRIMARY KEY,
    numero_vuelo      VARCHAR(20)  NOT NULL,
    tipo_vuelo        VARCHAR(30)  NOT NULL,
    fecha_salida      DATE,
    hora_salida       VARCHAR(10),
    fecha_llegada     DATE,
    hora_llegada      VARCHAR(10),
    estado            VARCHAR(30)  NOT NULL,
    fkid_ruta         INT NOT NULL,
    fkid_avion  INT NOT NULL,
    FOREIGN KEY (fkid_ruta) REFERENCES ruta(idruta),
    FOREIGN KEY (fkid_avion) REFERENCES avion(idavion)
);

-- Si tu tabla "vuelo" ya existia con la columna del avion llamada
-- distinto (por ejemplo "fkid_avion"), renombrala asi en vez de
-- borrar la tabla, para no perder los datos:
-- ALTER TABLE vuelo CHANGE COLUMN fkid_avion fkid_avion INT NOT NULL;

-- ============================
-- ASIENTOS POR VUELO (SeleccionarAsiento / AsientoVueloDAO)
-- Disponibilidad de cada asiento fisico del avion para un vuelo
-- concreto (se genera con AsientoVueloControlador.crearAsientosVuelo).
-- ============================
CREATE TABLE IF NOT EXISTS asiento_vuelo (
    idasiento_vuelo  INT AUTO_INCREMENT PRIMARY KEY,
    fkid_vuelo       INT NOT NULL,
    fkid_asiento     INT NOT NULL,
    estado           VARCHAR(30) NOT NULL DEFAULT 'Disponible',
    UNIQUE KEY uq_vuelo_asiento (fkid_vuelo, fkid_asiento),
    FOREIGN KEY (fkid_vuelo) REFERENCES vuelo(idvuelo),
    FOREIGN KEY (fkid_asiento) REFERENCES asiento(idasiento)
);

-- ============================
-- PASAJEROS (GestionPasajeros)
-- ============================
CREATE TABLE IF NOT EXISTS pasajero (
    idpasajero        INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo   VARCHAR(100) NOT NULL,
    tipo_documento    VARCHAR(5)   NOT NULL,   -- TI, CC
    numero_documento  VARCHAR(20)  NOT NULL UNIQUE,
    fecha_nacimiento  DATE,
    telefono          VARCHAR(20),
    correo            VARCHAR(100)
);

-- ============================
-- TIQUETES (Compra de tiquetes - BuscarVuelo_Pasajero)
-- Columnas segun tu base de datos existente.
-- ============================
CREATE TABLE IF NOT EXISTS tiquete (
    idtiquete       INT AUTO_INCREMENT PRIMARY KEY,
    numero_tiquete  VARCHAR(20) NOT NULL,
    total_pagar     DECIMAL(10,2) NOT NULL DEFAULT 0,
    metodo_pago     VARCHAR(30),
    fkid_vuelo      INT NOT NULL,
    FOREIGN KEY (fkid_vuelo) REFERENCES vuelo(idvuelo)
);

-- Si tu tabla tiquete ya existe con una columna de pasajero, agrega
-- el FK manualmente:
-- ALTER TABLE tiquete ADD COLUMN fkid_pasajero_tiquete INT NULL,
--   ADD FOREIGN KEY (fkid_pasajero_tiquete) REFERENCES pasajero(idpasajero);

-- ============================
-- EQUIPAJE (GestionEquipaje)
-- ============================
CREATE TABLE IF NOT EXISTS equipaje (
    idequipaje              INT AUTO_INCREMENT PRIMARY KEY,
    nombre_pasajero         VARCHAR(100) NOT NULL,
    peso                    DECIMAL(6,2) NOT NULL,
    tipo_equipaje           VARCHAR(30)  NOT NULL,  -- Basic, Classic, Flex
    costo_adicional         DECIMAL(10,2) NOT NULL DEFAULT 0,
    estado_equipaje         VARCHAR(30)  NOT NULL,  -- Registrado, Entregado, Perdido
    fkid_pasajero_equipaje  INT NULL,
    FOREIGN KEY (fkid_pasajero_equipaje) REFERENCES pasajero(idpasajero)
        ON DELETE SET NULL
);

