-- setup_auth_db.sql
CREATE DATABASE IF NOT EXISTS authdb;
USE authdb;

DROP TABLE IF EXISTS usersauth;

CREATE TABLE usersauth (
    userid INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    passwordhash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Default Users (Password is "password123")
INSERT INTO usersauth (username, role, passwordhash) 
VALUES ('admin1', 'admin', '$2a$10$b1Mfutyniqi9iHwRCpeInOA1jLsODJNIvi1jXBJ9t57GdyftjuV7C');

INSERT INTO usersauth (username, role, passwordhash) 
VALUES ('sd1', 'student', '$2a$10$b1Mfutyniqi9iHwRCpeInOA1jLsODJNIvi1jXBJ9t57GdyftjuV7C');

INSERT INTO usersauth (username, role, passwordhash) 
VALUES ('inst1', 'instructor', '$2a$10$b1Mfutyniqi9iHwRCpeInOA1jLsODJNIvi1jXBJ9t57GdyftjuV7C');