CREATE DATABASE IF NOT EXISTS campus_lost_found;

USE campus_lost_found;

CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    phone_number VARCHAR(20),
    role VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS items (
    item_id VARCHAR(50) PRIMARY KEY,
    item_name VARCHAR(100),
    description VARCHAR(255),
    category VARCHAR(50),
    status VARCHAR(50),
    place VARCHAR(100),
    landmark VARCHAR(100),
    date VARCHAR(50)
);