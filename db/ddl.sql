-- =========================================================
-- Sistema de Renta de Vehiculos - DDL
-- Base de datos: PostgreSQL 17
-- Se usa IF NOT EXISTS para que el script se pueda ejecutar
-- varias veces sin marcar error (Spring lo corre al iniciar)
-- =========================================================

-- Empleados (unico rol: EMPLOYEE)
CREATE TABLE IF NOT EXISTS employee (
    id              BIGSERIAL PRIMARY KEY,
    employee_number VARCHAR(20)  NOT NULL UNIQUE,
    full_name       VARCHAR(150) NOT NULL,
    birth_date      DATE         NOT NULL,
    phone           VARCHAR(15)  NOT NULL,
    password        VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE',
    active          BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Clientes
CREATE TABLE IF NOT EXISTS customer (
    id          BIGSERIAL PRIMARY KEY,
    full_name   VARCHAR(150) NOT NULL,
    address     VARCHAR(250) NOT NULL,
    birth_date  DATE         NOT NULL,
    phone       VARCHAR(15)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Categorias de vehiculos (Economico, Sedan, SUV...)
CREATE TABLE IF NOT EXISTS category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)   NOT NULL UNIQUE,
    description VARCHAR(200),
    base_rate   NUMERIC(10,2) NOT NULL CHECK (base_rate > 0)
);

-- Vehiculos de la flotilla
-- status: DISPONIBLE, RENTADO, EN_MANTENIMIENTO
CREATE TABLE IF NOT EXISTS vehicle (
    id          BIGSERIAL PRIMARY KEY,
    plate       VARCHAR(10)   NOT NULL UNIQUE,
    brand       VARCHAR(50)   NOT NULL,
    model       VARCHAR(50)   NOT NULL,
    year        INTEGER       NOT NULL CHECK (year >= 1990),
    color       VARCHAR(30)   NOT NULL,
    daily_rate  NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0),
    status      VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE'
                CHECK (status IN ('DISPONIBLE', 'RENTADO', 'EN_MANTENIMIENTO')),
    category_id BIGINT        NOT NULL REFERENCES category(id)
);

-- Rentas
-- status: ACTIVA, FINALIZADA
CREATE TABLE IF NOT EXISTS rental (
    id                     BIGSERIAL PRIMARY KEY,
    customer_id            BIGINT        NOT NULL REFERENCES customer(id),
    vehicle_id             BIGINT        NOT NULL REFERENCES vehicle(id),
    employee_id            BIGINT        NOT NULL REFERENCES employee(id),
    start_date             DATE          NOT NULL,
    end_date               DATE          NOT NULL,
    daily_rate             NUMERIC(10,2) NOT NULL,
    estimated_total        NUMERIC(10,2) NOT NULL,
    status                 VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA'
                           CHECK (status IN ('ACTIVA', 'FINALIZADA')),
    vehicle_status_start   VARCHAR(20)   NOT NULL,
    return_date            DATE,
    vehicle_status_end     VARCHAR(20),
    final_total            NUMERIC(10,2),
    return_notes           VARCHAR(300),
    created_at             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rental_dates CHECK (end_date >= start_date)
);

CREATE INDEX IF NOT EXISTS idx_rental_status  ON rental(status);
CREATE INDEX IF NOT EXISTS idx_rental_vehicle ON rental(vehicle_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_status ON vehicle(status);
