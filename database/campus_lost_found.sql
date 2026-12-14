CREATE DATABASE IF NOT EXISTS campus_lost_found;
USE campus_lost_found;

-- Schema used by the Java services. Safe to run repeatedly for a fresh database.
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    student_id VARCHAR(50) UNIQUE,
    course VARCHAR(100),
    `year` INT,
    admin_id VARCHAR(50) UNIQUE,
    designation VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS items (
    item_id VARCHAR(50) PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    category VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    place VARCHAR(100) NOT NULL,
    landmark VARCHAR(150) NOT NULL,
    date VARCHAR(50) NOT NULL,
    reported_by VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_items_status (status),
    INDEX idx_items_name (item_name),
    CONSTRAINT fk_items_reporter FOREIGN KEY (reported_by)
        REFERENCES users(user_id) ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS claims (
    claim_id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    item_id VARCHAR(50) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_claims_user (user_id),
    INDEX idx_claims_item_status (item_id, status),
    CONSTRAINT fk_claims_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id)
        REFERENCES items(item_id) ON UPDATE CASCADE ON DELETE RESTRICT
);
