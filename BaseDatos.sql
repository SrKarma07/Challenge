-- ======================
-- BaseDatos.sql (idempotente)
-- ======================

-- Habilitar extensión para UUID (Postgres)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ======================
-- PERSON
-- ======================
DROP TABLE IF EXISTS person CASCADE;

CREATE TABLE IF NOT EXISTS person (
                                      person_id      BIGSERIAL PRIMARY KEY,
                                      nombre         VARCHAR(100) NOT NULL,
    genero         VARCHAR(1)   NOT NULL,
    edad           INT          NOT NULL,
    identificacion VARCHAR(50)  NOT NULL UNIQUE,
    direccion      VARCHAR(200) NOT NULL,
    telefono       VARCHAR(50)  NOT NULL
    );

CREATE UNIQUE INDEX IF NOT EXISTS ux_person_identificacion ON person(identificacion);

-- ======================
-- CUSTOMER
-- ======================
DROP TABLE IF EXISTS customer CASCADE;

CREATE TABLE IF NOT EXISTS customer (
                                        id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    person_id  BIGINT NOT NULL REFERENCES person(person_id),
    contrasena VARCHAR(255) NOT NULL,
    estado     BOOLEAN      NOT NULL
    );

CREATE INDEX IF NOT EXISTS ix_customer_person_id ON customer(person_id);

-- ======================
-- ACCOUNT
-- ======================
-- PK = numero (texto). Mapea con dominio Account.numero
DROP TABLE IF EXISTS account CASCADE;

CREATE TABLE IF NOT EXISTS account (
                                       numero       VARCHAR(64) PRIMARY KEY,
    tipo         VARCHAR(20)  NOT NULL,             -- 'Ahorro' | 'Corriente'
    saldo        NUMERIC(19,2) NOT NULL DEFAULT 0,
    estado       BOOLEAN       NOT NULL,
    customer_id  UUID          NOT NULL REFERENCES customer(id)
    );

CREATE INDEX IF NOT EXISTS ix_account_customer_id ON account(customer_id);

-- ======================
-- MOVEMENT
-- ======================
DROP TABLE IF EXISTS movement CASCADE;

CREATE TABLE IF NOT EXISTS movement (
                                        id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_number   VARCHAR(64) NOT NULL REFERENCES account(numero),
    fecha            DATE        NOT NULL,
    tipo             VARCHAR(20) NOT NULL,          -- 'Deposito' | 'Retiro'
    valor            NUMERIC(19,2) NOT NULL,        -- monto positivo
    saldo            NUMERIC(19,2) NOT NULL,        -- saldo resultante
    detalle          VARCHAR(255),
    idempotency_key  VARCHAR(128) UNIQUE
    );

CREATE INDEX IF NOT EXISTS ix_movement_account_number ON movement(account_number);
CREATE INDEX IF NOT EXISTS ix_movement_fecha ON movement(fecha);
