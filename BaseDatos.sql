CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- ======================
-- PERSON
-- ======================
DROP TABLE IF EXISTS person CASCADE;

CREATE TABLE IF NOT EXISTS person (
                                      person_id      BIGSERIAL PRIMARY KEY,
                                      "name"         VARCHAR(100) NOT NULL,
    gender         VARCHAR(1)   NOT NULL,
    age           INT          NOT NULL,
    identification VARCHAR(50)  NOT NULL UNIQUE,
    address      VARCHAR(200) NOT NULL,
    phone_number       VARCHAR(50)  NOT NULL
    );

CREATE UNIQUE INDEX IF NOT EXISTS ux_person_identification ON person(identification);

-- ======================
-- CUSTOMER
-- ======================
DROP TABLE IF EXISTS customer CASCADE;

CREATE TABLE IF NOT EXISTS customer (
                                        id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    person_id  BIGINT NOT NULL REFERENCES person(person_id),
    password VARCHAR(255) NOT NULL,
    "state"     BOOLEAN      NOT NULL
    );

CREATE INDEX IF NOT EXISTS ix_customer_person_id ON customer(person_id);

-- ======================
-- ACCOUNT
-- ======================
DROP TABLE IF EXISTS account CASCADE;

CREATE TABLE IF NOT EXISTS account (
                                       "number"       VARCHAR(64) PRIMARY KEY,
    "type"         VARCHAR(20)  NOT NULL,
    balance        NUMERIC(19,2) NOT NULL DEFAULT 0,
    "state"       BOOLEAN       NOT NULL,
    customer_id  UUID          NOT NULL REFERENCES customer(id)
    );

CREATE INDEX IF NOT EXISTS ix_account_customer_id ON account(customer_id);

-- ======================
-- MOVEMENT
-- ======================
DROP TABLE IF EXISTS movement CASCADE;

CREATE TABLE IF NOT EXISTS movement (
                                        id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_number   VARCHAR(64) NOT NULL REFERENCES account(number),
    "date"           DATE        NOT NULL,
    "type"             VARCHAR(20) NOT NULL,
    "value"            NUMERIC(19,2) NOT NULL,
    balance            NUMERIC(19,2) NOT NULL,
    detail          VARCHAR(255),
    idempotency_key  VARCHAR(128) UNIQUE
    );

CREATE INDEX IF NOT EXISTS ix_movement_account_number ON movement(account_number);
CREATE INDEX IF NOT EXISTS ix_movement_date ON movement(date);
