-- =====================================================================
--  Práctica 4 de Java: bases de datos
--  BD "club_running": corredores (A) y sus carreras (B). Relación 1 -> N.
--  Autor: Jesús López Franco · 2.º DAM · IES El Majuelo
--
--  Formato de nombres: 3 primeras letras de la tabla + nombre del campo
--    corredor -> cor...   carrera -> car...
--  La FK de carrera se llama corNumero (prefijo de la tabla donde es PK).
--
--  Contraseñas: se guardan con hash "salt:sha256(salt + contraseña)".
--  Todos los usuarios de prueba tienen la contraseña 1234.
-- =====================================================================

DROP TABLE IF EXISTS carrera;
DROP TABLE IF EXISTS corredor;

-- ---------------------------------------------------------------------
-- Tabla A: corredor (sirve para validar el login)
-- ---------------------------------------------------------------------
CREATE TABLE corredor (
    corNumero      INTEGER      PRIMARY KEY,
    corUsuario     VARCHAR(20)  NOT NULL UNIQUE,
    corContrasena  VARCHAR(100) NOT NULL,          -- salt:hash (SHA-256)
    corNombre      VARCHAR(50)  NOT NULL,
    corFoto        VARCHAR(50)  DEFAULT 'default.jpg', -- fichero en la carpeta fotos/
    corKmTotales   REAL         DEFAULT 0          -- CAMPO CALCULADO = SUM(carrera.carDistancia)
);

-- ---------------------------------------------------------------------
-- Tabla B: carrera (las carreras en las que ha participado cada corredor)
-- Tipos: int (carNumero, carTiempo), float (carDistancia),
--        String (carNombre) y LocalDate (carFecha, columna DATE)
-- ---------------------------------------------------------------------
CREATE TABLE carrera (
    carNumero      INTEGER      PRIMARY KEY,
    carNombre      VARCHAR(60)  NOT NULL,
    carDistancia   REAL         NOT NULL CHECK (carDistancia > 0),  -- km
    carFecha       DATE         NOT NULL,
    carTiempo      INTEGER      NOT NULL CHECK (carTiempo > 0),     -- minutos
    corNumero      INTEGER      NOT NULL
                   REFERENCES corredor (corNumero) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Datos de prueba
-- ---------------------------------------------------------------------
INSERT INTO corredor (corNumero, corUsuario, corContrasena, corNombre, corFoto) VALUES
(1001, 'luis',  '6677c50814d3e87e182c989291e33e81:2129143490704f552b0f28b37eb1c62d2d3f197fcdbef594b13d632b9711ec7a', 'Luis Romero Gil',     '1001.jpg'),
(1005, 'ana',   'c952f15bb9795c6726ddf03c1900fe06:4f04324cac75b2b72916de91ddf9f5722f288e5095040de9109fd5f6331b477e', 'Ana Morales Vega',    '1005.jpg'),
(1007, 'marta', '25880a9a922abe39ae77901bf2a7789b:a5ae50c6d954c0bf50bae486240caf29fee33eed5bc63a376a18a03635809f4b', 'Marta Sánchez Ruiz',  '1007.jpg'),
(1008, 'pablo', 'dece7f0865262e94a5a2e861cc804ea6:601ae0cfa8b1d1aa62d1ec1c256a4dc87206e25f21f4f19dfd2e48f15af7b2a1', 'Pablo Ortega León',   'default.jpg');

INSERT INTO carrera (carNumero, carNombre, carDistancia, carFecha, carTiempo, corNumero) VALUES
( 1, 'Carrera Nocturna del Guadalquivir', 10.0,  '2026-09-19',  52, 1001),
( 2, 'Medio Maratón de Sevilla',          21.1,  '2026-01-25', 108, 1001),
( 3, 'Zurich Maratón de Sevilla',         42.2,  '2026-02-22', 236, 1001),
( 4, 'Carrera Popular de Dos Hermanas',    8.5,  '2026-10-11',  41, 1001),
( 5, 'San Silvestre de Sevilla',           5.0,  '2025-12-31',  24, 1005),
( 6, 'Carrera de la Mujer',                6.5,  '2026-03-08',  33, 1005),
( 7, 'Medio Maratón de Sevilla',          21.1,  '2026-01-25', 121, 1005),
( 8, 'Carrera Nocturna del Guadalquivir', 10.0,  '2026-09-19',  58, 1007),
( 9, 'Trail Sierra Norte',                15.3,  '2026-05-17',  97, 1007),
(10, 'Carrera Popular de Utrera',          7.0,  '2026-06-07',  36, 1008);

-- Primer cálculo del campo calculado (después la app lo recalcula con "Calcular")
UPDATE corredor c
   SET corKmTotales = (SELECT COALESCE(SUM(carDistancia), 0)
                         FROM carrera r
                        WHERE r.corNumero = c.corNumero);

SELECT corNumero, corUsuario, corNombre, corKmTotales FROM corredor ORDER BY corNumero;
