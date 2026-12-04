--
-- CEA Emisoras - Script DDL (definicion de datos) para PostgreSQL
-- Examen final Unidad 4 - Desarrollo de Software
--
-- Crea las 11 tablas del modelo relacional (ver DER y modelo relacional en docs/).
-- La tabla radio es la misma de la unidad 3.
--
-- ADVERTENCIA: borra las tablas del CEA si ya existen y las vuelve a crear.
--
-- Uso (psql o la consola SQL del proveedor):
--   psql "<cadena de conexion>" -f database/01_ddl_cea_emisoras.sql
--   psql "<cadena de conexion>" -f database/02_dml_datos_prueba.sql
--

SET client_encoding = 'UTF8';

DROP TABLE IF EXISTS encuesta CASCADE;
DROP TABLE IF EXISTS emision CASCADE;
DROP TABLE IF EXISTS participacion CASCADE;
DROP TABLE IF EXISTS preferencia_operador CASCADE;
DROP TABLE IF EXISTS programa_fuente CASCADE;
DROP TABLE IF EXISTS programa_radio_emisora CASCADE;
DROP TABLE IF EXISTS programa CASCADE;
DROP TABLE IF EXISTS persona CASCADE;
DROP TABLE IF EXISTS telefono_productora CASCADE;
DROP TABLE IF EXISTS compania_productora CASCADE;
DROP TABLE IF EXISTS radio CASCADE;

CREATE TABLE radio (
    id               INTEGER       NOT NULL,
    nombre           VARCHAR(100)  NOT NULL,
    frecuencia       NUMERIC       NOT NULL,
    tipo_transmision VARCHAR(2)    NOT NULL,
    CONSTRAINT pk_radio PRIMARY KEY (id),
    CONSTRAINT ck_radio_nombre CHECK (char_length(nombre) >= 3),
    CONSTRAINT ck_radio_frecuencia CHECK (frecuencia > 0),
    CONSTRAINT ck_radio_tipo CHECK (tipo_transmision IN ('AM', 'FM'))
);

CREATE TABLE compania_productora (
    rfc    VARCHAR(13)  NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    CONSTRAINT pk_compania_productora PRIMARY KEY (rfc),
    CONSTRAINT uq_compania_productora_nombre UNIQUE (nombre),
    CONSTRAINT ck_compania_productora_rfc CHECK (rfc ~ '^[A-ZÑ&]{3,4}[0-9]{6}[A-Z0-9]{3}$'),
    CONSTRAINT ck_compania_productora_nombre CHECK (char_length(nombre) >= 3)
);

CREATE TABLE telefono_productora (
    rfc      VARCHAR(13) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    CONSTRAINT pk_telefono_productora PRIMARY KEY (rfc, telefono),
    CONSTRAINT fk_telefono_productora_compania FOREIGN KEY (rfc)
        REFERENCES compania_productora (rfc) ON DELETE CASCADE
);

CREATE TABLE persona (
    cedula        VARCHAR(12)  NOT NULL,
    nombre        VARCHAR(100) NOT NULL,
    rol           VARCHAR(10)  NOT NULL,
    productora_rfc VARCHAR(13) NOT NULL,
    CONSTRAINT pk_persona PRIMARY KEY (cedula),
    CONSTRAINT ck_persona_cedula CHECK (cedula ~ '^[0-9]{6,12}$'),
    CONSTRAINT ck_persona_nombre CHECK (char_length(nombre) >= 3),
    CONSTRAINT ck_persona_rol CHECK (rol IN ('CONDUCTOR', 'OPERADOR', 'PRODUCTOR')),
    CONSTRAINT fk_persona_productora FOREIGN KEY (productora_rfc)
        REFERENCES compania_productora (rfc)
);

CREATE TABLE preferencia_operador (
    conductor_cedula VARCHAR(12) NOT NULL,
    operador_cedula  VARCHAR(12) NOT NULL,
    CONSTRAINT pk_preferencia_operador PRIMARY KEY (conductor_cedula, operador_cedula),
    CONSTRAINT ck_preferencia_distintos CHECK (conductor_cedula <> operador_cedula),
    CONSTRAINT fk_preferencia_conductor FOREIGN KEY (conductor_cedula)
        REFERENCES persona (cedula) ON DELETE CASCADE,
    CONSTRAINT fk_preferencia_operador FOREIGN KEY (operador_cedula)
        REFERENCES persona (cedula) ON DELETE CASCADE
);

CREATE TABLE programa (
    id                       INTEGER      NOT NULL,
    nombre                   VARCHAR(100) NOT NULL,
    genero                   VARCHAR(12)  NOT NULL,
    consorcio_radio_id       INTEGER      NOT NULL,
    consorcio_productora_rfc VARCHAR(13)  NOT NULL,
    CONSTRAINT pk_programa PRIMARY KEY (id),
    CONSTRAINT ck_programa_nombre CHECK (char_length(nombre) >= 3),
    CONSTRAINT ck_programa_genero CHECK (genero IN
        ('PERIODISTICO', 'DEPORTIVO', 'MUSICAL', 'CULTURAL', 'VARIEDADES')),
    CONSTRAINT fk_programa_radio FOREIGN KEY (consorcio_radio_id)
        REFERENCES radio (id),
    CONSTRAINT fk_programa_productora FOREIGN KEY (consorcio_productora_rfc)
        REFERENCES compania_productora (rfc)
);

CREATE TABLE programa_radio_emisora (
    programa_id INTEGER NOT NULL,
    radio_id    INTEGER NOT NULL,
    CONSTRAINT pk_programa_radio_emisora PRIMARY KEY (programa_id, radio_id),
    CONSTRAINT fk_pre_programa FOREIGN KEY (programa_id)
        REFERENCES programa (id) ON DELETE CASCADE,
    CONSTRAINT fk_pre_radio FOREIGN KEY (radio_id)
        REFERENCES radio (id)
);

CREATE TABLE programa_fuente (
    programa_resumen_id INTEGER NOT NULL,
    programa_fuente_id  INTEGER NOT NULL,
    CONSTRAINT pk_programa_fuente PRIMARY KEY (programa_resumen_id, programa_fuente_id),
    CONSTRAINT ck_programa_fuente_distintos CHECK (programa_resumen_id <> programa_fuente_id),
    CONSTRAINT fk_pf_resumen FOREIGN KEY (programa_resumen_id)
        REFERENCES programa (id) ON DELETE CASCADE,
    CONSTRAINT fk_pf_fuente FOREIGN KEY (programa_fuente_id)
        REFERENCES programa (id)
);

CREATE TABLE participacion (
    programa_id     INTEGER     NOT NULL,
    persona_cedula  VARCHAR(12) NOT NULL,
    tipo_produccion VARCHAR(12),
    CONSTRAINT pk_participacion PRIMARY KEY (programa_id, persona_cedula),
    CONSTRAINT ck_participacion_tipo CHECK
        (tipo_produccion IS NULL OR tipo_produccion IN ('PERIODISTICA', 'COMERCIAL')),
    CONSTRAINT fk_participacion_programa FOREIGN KEY (programa_id)
        REFERENCES programa (id) ON DELETE CASCADE,
    CONSTRAINT fk_participacion_persona FOREIGN KEY (persona_cedula)
        REFERENCES persona (cedula)
);

CREATE TABLE emision (
    id               INTEGER NOT NULL,
    programa_id      INTEGER NOT NULL,
    radio_id         INTEGER NOT NULL,
    fecha            DATE    NOT NULL,
    hora_inicio      TIME    NOT NULL,
    duracion_minutos INTEGER NOT NULL,
    es_repeticion    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_emision PRIMARY KEY (id),
    CONSTRAINT ck_emision_duracion CHECK (duracion_minutos BETWEEN 1 AND 1440),
    CONSTRAINT fk_emision_programa FOREIGN KEY (programa_id)
        REFERENCES programa (id),
    CONSTRAINT fk_emision_radio FOREIGN KEY (radio_id)
        REFERENCES radio (id)
);

CREATE TABLE encuesta (
    id                INTEGER NOT NULL,
    emision_id        INTEGER NOT NULL,
    total_encuestados INTEGER NOT NULL,
    aprobaciones      INTEGER NOT NULL,
    rechazos          INTEGER NOT NULL,
    indiferencias     INTEGER NOT NULL,
    CONSTRAINT pk_encuesta PRIMARY KEY (id),
    CONSTRAINT ck_encuesta_total CHECK (total_encuestados > 0),
    CONSTRAINT ck_encuesta_positivos CHECK (aprobaciones >= 0 AND rechazos >= 0 AND indiferencias >= 0),
    CONSTRAINT ck_encuesta_suma CHECK (aprobaciones + rechazos + indiferencias = total_encuestados),
    CONSTRAINT fk_encuesta_emision FOREIGN KEY (emision_id)
        REFERENCES emision (id) ON DELETE CASCADE
);

-- Indices sobre las llaves foraneas que usan las consultas del reporte
CREATE INDEX ix_programa_productora ON programa (consorcio_productora_rfc);
CREATE INDEX ix_programa_genero     ON programa (genero);
CREATE INDEX ix_emision_programa    ON emision (programa_id);
CREATE INDEX ix_emision_radio       ON emision (radio_id);
CREATE INDEX ix_encuesta_emision    ON encuesta (emision_id);
CREATE INDEX ix_participacion_persona ON participacion (persona_cedula);
CREATE INDEX ix_persona_productora  ON persona (productora_rfc);

COMMENT ON TABLE radio IS 'Emisoras de radio del CEA (tipo de transmision AM o FM)';
COMMENT ON TABLE programa IS 'Programas de radio; el consorcio es una radio y una compania productora';
COMMENT ON TABLE emision IS 'Cada vez que una radio emite un programa';
COMMENT ON TABLE encuesta IS 'Resultado de una encuesta sobre una emision; aprobaciones + rechazos + indiferencias = total';
COMMENT ON TABLE participacion IS 'Persona (conductor, operador o productor) que trabaja en un programa';
