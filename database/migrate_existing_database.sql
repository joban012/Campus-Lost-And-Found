-- Run this ONCE against an existing older campus_lost_found database.
-- Back up your database first. This adds missing columns/tables; it does not drop data.
USE campus_lost_found;

ALTER TABLE users
    ADD COLUMN password VARCHAR(255) NOT NULL DEFAULT '' AFTER phone_number,
    ADD COLUMN student_id VARCHAR(50) NULL AFTER role,
    ADD COLUMN course VARCHAR(100) NULL AFTER student_id,
    ADD COLUMN `year` INT NULL AFTER course,
    ADD COLUMN admin_id VARCHAR(50) NULL AFTER `year`,
    ADD COLUMN designation VARCHAR(100) NULL AFTER admin_id,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE items
    MODIFY COLUMN description VARCHAR(1000) NOT NULL,
    ADD COLUMN reported_by VARCHAR(50) NULL AFTER date,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD INDEX idx_items_status (status),
    ADD INDEX idx_items_name (item_name);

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
