-- PaymentPlatform: table structure for all services (MySQL 8.0)
-- Reference file, based on the JPA entities. Spring does not run it:
-- Hibernate creates the tables on startup (spring.jpa.hibernate.ddl-auto=update).
-- Update this file whenever an entity changes.

-- ============================================================
-- payment-service (port 8081)
-- ============================================================
CREATE DATABASE IF NOT EXISTS payment_db;
USE payment_db;

-- Entity: Merchant
CREATE TABLE IF NOT EXISTS merchant (
    id         VARCHAR(255)  NOT NULL,
    name       VARCHAR(255),
    active     BIT(1)        NOT NULL,
    txn_limit  DECIMAL(38,2),               -- payments above this are FAILED
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- Entity: Payment
CREATE TABLE IF NOT EXISTS payment (
    id               VARCHAR(255)  NOT NULL, -- UUID
    merchant_id      VARCHAR(255),           -- merchant.id (no foreign key in the entity)
    amount           DECIMAL(38,2),
    currency         VARCHAR(255),
    status           VARCHAR(255),           -- SUCCESS / FAILED
    idempotency_key  VARCHAR(255),           -- prevents duplicate payments
    created_at       DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_payment_idempotency_key (idempotency_key)
) ENGINE=InnoDB;

-- ============================================================
-- transaction-history-service (port 8082)
-- ============================================================
CREATE DATABASE IF NOT EXISTS history_db;
USE history_db;

-- Entity: TransactionRecord (filled from Kafka topic payment-events)
CREATE TABLE IF NOT EXISTS transaction_record (
    payment_id   VARCHAR(255)  NOT NULL,     -- payment_db.payment.id
    merchant_id  VARCHAR(255),
    amount       DECIMAL(38,2),
    currency     VARCHAR(255),
    status       VARCHAR(255),
    event_time   DATETIME(6),
    PRIMARY KEY (payment_id)
) ENGINE=InnoDB;

-- ============================================================
-- notification-service (port 8083)
-- ============================================================
CREATE DATABASE IF NOT EXISTS notification_db;
USE notification_db;

-- Entity: Notification (filled from Kafka topic payment-events)
CREATE TABLE IF NOT EXISTS notification (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    payment_id   VARCHAR(255),               -- payment_db.payment.id
    merchant_id  VARCHAR(255),
    message      VARCHAR(255),
    created_at   DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_notification_payment_id (payment_id)
) ENGINE=InnoDB;
