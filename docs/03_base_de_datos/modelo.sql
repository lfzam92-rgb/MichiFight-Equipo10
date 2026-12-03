-- =====================================================================
-- Michi Fight - Modelo de base de datos (SQLite)
-- Archivo de base de datos: michifight.db  |  Versión del esquema: 2
-- ISW211 Programación de Dispositivos Móviles - Equipo 10
-- Integrantes:
--   - Leonardo Fabricio Zamora Medina
--   - Angel Carrillo Gaby
--
-- Este script equivale a lo que ejecuta MichiDBHelper.onCreate()
-- en una instalación nueva de la aplicación.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Tabla GATO: el michi del jugador (solo existe un registro por partida)
-- ---------------------------------------------------------------------
CREATE TABLE gato (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre      TEXT    NOT NULL,
    clase       TEXT    NOT NULL,              -- CALLEJERO, GORDO o SIAMES
    nivel       INTEGER NOT NULL DEFAULT 1,
    experiencia INTEGER NOT NULL DEFAULT 0,
    vida_max    INTEGER NOT NULL,
    ataque      INTEGER NOT NULL,
    defensa     INTEGER NOT NULL,
    monedas     INTEGER NOT NULL DEFAULT 0,
    foto        TEXT                           -- ruta del archivo PNG en el almacenamiento interno
);

-- ---------------------------------------------------------------------
-- Tabla OBJETO: catálogo de pociones y armas con el inventario del jugador
-- ---------------------------------------------------------------------
CREATE TABLE objeto (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre   TEXT    NOT NULL,
    tipo     TEXT    NOT NULL,                 -- POCION o ARMA
    efecto   TEXT    NOT NULL,                 -- CURAR, FUERZA, ESCUDO o ATAQUE
    valor    INTEGER NOT NULL,                 -- HP que cura o puntos que aumenta
    cantidad INTEGER NOT NULL DEFAULT 0,       -- unidades que tiene el jugador
    equipado INTEGER NOT NULL DEFAULT 0,       -- 1 = arma equipada (solo una a la vez)
    precio   INTEGER NOT NULL DEFAULT 0        -- agregado en la versión 2
);

-- ---------------------------------------------------------------------
-- Tabla BATALLA: historial de peleas
-- ---------------------------------------------------------------------
CREATE TABLE batalla (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    rival           TEXT    NOT NULL,
    resultado       TEXT    NOT NULL,          -- VICTORIA, DERROTA o HUIDA
    turnos          INTEGER NOT NULL,
    monedas_ganadas INTEGER NOT NULL DEFAULT 0,
    fecha           TEXT    NOT NULL           -- formato dd/MM/yyyy HH:mm
);

-- ---------------------------------------------------------------------
-- Datos iniciales: catálogo fijo de objetos
-- ---------------------------------------------------------------------
INSERT INTO objeto (nombre, tipo, efecto, valor, cantidad, precio) VALUES
    ('Leche tibia',     'POCION', 'CURAR',  15, 0, 10),
    ('Atún energético', 'POCION', 'FUERZA',  3, 0, 15),
    ('Caja de cartón',  'POCION', 'ESCUDO',  3, 0, 12),
    ('Garras afiladas', 'ARMA',   'ATAQUE',  2, 0, 30),
    ('Cascabel trueno', 'ARMA',   'ATAQUE',  4, 0, 60);

-- =====================================================================
-- Migración de la versión 1 a la 2 (MichiDBHelper.onUpgrade)
-- Se ejecuta solo en dispositivos que ya tenían la versión 1 instalada.
-- Agrega la columna precio sin borrar los datos del jugador.
-- =====================================================================
-- ALTER TABLE objeto ADD COLUMN precio INTEGER NOT NULL DEFAULT 0;
-- UPDATE objeto SET precio = 10 WHERE nombre = 'Leche tibia';
-- UPDATE objeto SET precio = 15 WHERE nombre = 'Atún energético';
-- UPDATE objeto SET precio = 12 WHERE nombre = 'Caja de cartón';
-- UPDATE objeto SET precio = 30 WHERE nombre = 'Garras afiladas';
-- UPDATE objeto SET precio = 60 WHERE nombre = 'Cascabel trueno';

-- =====================================================================
-- Consultas principales que usa la aplicación (ejemplos)
-- =====================================================================
-- Obtener el gato del jugador:
--   SELECT * FROM gato LIMIT 1;
-- Catálogo de la tienda (pociones primero, luego armas):
--   SELECT * FROM objeto ORDER BY tipo DESC, precio ASC;
-- Pociones disponibles en batalla:
--   SELECT * FROM objeto WHERE tipo = 'POCION' AND cantidad > 0 ORDER BY precio ASC;
-- Arma equipada:
--   SELECT * FROM objeto WHERE tipo = 'ARMA' AND equipado = 1 LIMIT 1;
-- Comprar o usar un objeto:
--   UPDATE objeto SET cantidad = cantidad + 1 WHERE id = ?;
--   UPDATE objeto SET cantidad = cantidad - 1 WHERE id = ? AND cantidad > 0;
-- Historial y estadísticas:
--   SELECT * FROM batalla ORDER BY id DESC;
--   SELECT COUNT(*) FROM batalla WHERE resultado = 'VICTORIA';
--   SELECT IFNULL(SUM(monedas_ganadas), 0) FROM batalla;
-- Borrar historial:
--   DELETE FROM batalla;
