--
-- CEA Emisoras - Script DML (datos de prueba) para PostgreSQL
-- Examen final Unidad 4 - Desarrollo de Software
--
-- Ejecutar despues de 01_ddl_cea_emisoras.sql.
-- Todos los datos son ficticios; no incluyen contrasenas ni informacion personal real.
--

SET client_encoding = 'UTF8';

INSERT INTO radio (id, nombre, frecuencia, tipo_transmision) VALUES
    (1, 'Radio Cartagena',  101.5, 'FM'),
    (2, 'Emisora Caribe',   1010,  'AM'),
    (3, 'Tropicana Stereo', 98.3,  'FM'),
    (4, 'Voz del Rio',      1240,  'AM');

INSERT INTO compania_productora (rfc, nombre) VALUES
    ('PCA120315AB1', 'Producciones Caribe'),
    ('MVT980720XY9', 'Medios Visuales del Tropico'),
    ('CRS051101KL4', 'Contenidos Rio Sinu');

INSERT INTO telefono_productora (rfc, telefono) VALUES
    ('PCA120315AB1', '6055550101'),
    ('PCA120315AB1', '3005550102'),
    ('MVT980720XY9', '6055550201'),
    ('CRS051101KL4', '3105550301');

INSERT INTO persona (cedula, nombre, rol, productora_rfc) VALUES
    ('1047123456', 'Ana Martinez',   'CONDUCTOR', 'PCA120315AB1'),
    ('1047456789', 'Carlos Ruiz',    'CONDUCTOR', 'PCA120315AB1'),
    ('1047234567', 'Luis Perez',     'OPERADOR',  'PCA120315AB1'),
    ('1047567890', 'Diego Torres',   'OPERADOR',  'PCA120315AB1'),
    ('1047345678', 'Marta Gomez',    'PRODUCTOR', 'PCA120315AB1'),
    ('1129123456', 'Sofia Herrera',  'CONDUCTOR', 'MVT980720XY9'),
    ('1129456789', 'Andres Silva',   'CONDUCTOR', 'MVT980720XY9'),
    ('1129234567', 'Julian Castro',  'OPERADOR',  'MVT980720XY9'),
    ('1129345678', 'Laura Mendoza',  'PRODUCTOR', 'MVT980720XY9'),
    ('1143123456', 'Paola Rios',     'CONDUCTOR', 'CRS051101KL4'),
    ('1143234567', 'Mateo Vargas',   'OPERADOR',  'CRS051101KL4'),
    ('1143345678', 'Elena Suarez',   'PRODUCTOR', 'CRS051101KL4');

INSERT INTO preferencia_operador (conductor_cedula, operador_cedula) VALUES
    ('1047123456', '1047234567'),
    ('1047456789', '1047567890'),
    ('1129123456', '1129234567');

INSERT INTO programa (id, nombre, genero, consorcio_radio_id, consorcio_productora_rfc) VALUES
    (1, 'Buenos Dias Cartagena',     'PERIODISTICO', 1, 'PCA120315AB1'),
    (2, 'El Gol del Caribe',         'DEPORTIVO',    2, 'PCA120315AB1'),
    (3, 'Ritmo Tropical',            'MUSICAL',      3, 'MVT980720XY9'),
    (4, 'Cultura Viva',              'CULTURAL',     1, 'MVT980720XY9'),
    (5, 'Mesa de Variedades',        'VARIEDADES',   3, 'CRS051101KL4'),
    (6, 'Noticias del Medio Dia',    'PERIODISTICO', 2, 'CRS051101KL4'),
    (7, 'Resumen Deportivo',         'DEPORTIVO',    2, 'PCA120315AB1'),
    (8, 'Lo Mejor de Ritmo Tropical','MUSICAL',      3, 'MVT980720XY9');

INSERT INTO programa_radio_emisora (programa_id, radio_id) VALUES
    (1, 1), (1, 2),
    (2, 2), (2, 4),
    (3, 3), (3, 1),
    (4, 1),
    (5, 3),
    (6, 2), (6, 1),
    (7, 2),
    (8, 3), (8, 4);

-- Programas de resumen: el 7 toma notas del 2 y el 8 toma notas del 3
INSERT INTO programa_fuente (programa_resumen_id, programa_fuente_id) VALUES
    (7, 2),
    (8, 3);

INSERT INTO participacion (programa_id, persona_cedula, tipo_produccion) VALUES
    (1, '1047123456', NULL),           (1, '1047234567', NULL),           (1, '1047345678', 'PERIODISTICA'),
    (2, '1047456789', NULL),           (2, '1047234567', NULL),           (2, '1047345678', 'COMERCIAL'),
    (7, '1047456789', NULL),           (7, '1047567890', NULL),           (7, '1047345678', 'COMERCIAL'),
    (3, '1129123456', NULL),           (3, '1129234567', NULL),           (3, '1129345678', 'COMERCIAL'),
    (4, '1129456789', NULL),           (4, '1129234567', NULL),           (4, '1129345678', 'PERIODISTICA'),
    (8, '1129123456', NULL),           (8, '1129234567', NULL),           (8, '1129345678', 'COMERCIAL'),
    (5, '1143123456', NULL),           (5, '1143234567', NULL),           (5, '1143345678', 'COMERCIAL'),
    (6, '1143123456', NULL),           (6, '1143234567', NULL),           (6, '1143345678', 'PERIODISTICA');

INSERT INTO emision (id, programa_id, radio_id, fecha, hora_inicio, duracion_minutos, es_repeticion) VALUES
    (1,  1, 1, '2026-11-18', '06:00', 120, FALSE),
    (2,  1, 2, '2026-11-19', '06:00', 120, FALSE),
    (3,  1, 1, '2026-11-19', '14:00', 60,  TRUE),
    (4,  2, 2, '2026-11-20', '18:00', 90,  FALSE),
    (5,  2, 4, '2026-11-22', '18:00', 90,  FALSE),
    (6,  3, 3, '2026-11-21', '20:00', 60,  FALSE),
    (7,  3, 1, '2026-11-23', '20:00', 60,  FALSE),
    (8,  4, 1, '2026-11-17', '10:00', 45,  FALSE),
    (9,  5, 3, '2026-11-24', '15:00', 75,  FALSE),
    (10, 6, 2, '2026-11-25', '12:00', 60,  FALSE),
    (11, 6, 1, '2026-10-14', '12:00', 60,  FALSE),
    (12, 7, 2, '2026-11-24', '19:00', 30,  FALSE),
    (13, 8, 3, '2026-11-25', '21:00', 50,  FALSE),
    (14, 8, 4, '2026-09-12', '21:00', 50,  TRUE);

INSERT INTO encuesta (id, emision_id, total_encuestados, aprobaciones, rechazos, indiferencias) VALUES
    (1,  1,  200, 140, 40, 20),
    (2,  2,  150, 90,  40, 20),
    (3,  4,  180, 100, 50, 30),
    (4,  5,  140, 70,  40, 30),
    (5,  6,  120, 100, 10, 10),
    (6,  7,  90,  60,  20, 10),
    (7,  8,  80,  60,  10, 10),
    (8,  9,  100, 55,  25, 20),
    (9,  10, 160, 120, 25, 15),
    (10, 12, 70,  40,  20, 10),
    (11, 13, 110, 80,  20, 10);
