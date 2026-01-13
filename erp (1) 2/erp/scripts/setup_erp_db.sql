-- setup_erp_db.sql
CREATE DATABASE IF NOT EXISTS erpdb;
USE erpdb;

-- Drop tables in correct order to handle foreign keys
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS sections;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS instructors;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS settings;

-- Create Tables
CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(20),
    program VARCHAR(50),
    year INT
);

CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(50)
);

CREATE TABLE courses (
    code VARCHAR(20) PRIMARY KEY,
    title VARCHAR(100),
    department VARCHAR(50),
    credits INT,
    description TEXT
);

CREATE TABLE sections (
    sectionid INT AUTO_INCREMENT PRIMARY KEY,
    coursecode VARCHAR(20),
    term VARCHAR(20),
    instructorusername VARCHAR(50),
    schedule VARCHAR(100),
    location VARCHAR(50),
    capacity INT,
    FOREIGN KEY (coursecode) REFERENCES courses(code)
);

CREATE TABLE enrollments (
    enrollid INT AUTO_INCREMENT PRIMARY KEY,
    studentid INT,
    sectionid INT,
    status VARCHAR(20),
    FOREIGN KEY (sectionid) REFERENCES sections(sectionid)
);

CREATE TABLE grades (
    gradeid INT AUTO_INCREMENT PRIMARY KEY,
    enrollmentid INT,
    component VARCHAR(50),
    score DOUBLE,
    FOREIGN KEY (enrollmentid) REFERENCES enrollments(enrollid)
);

CREATE TABLE settings (
    setting_key VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(50)
);

-- Insert Default Data
INSERT INTO settings VALUES ('maintenance', 'false');

-- Link Student Profile (Assuming 'sd1' has user_id=2 from Auth DB)
INSERT INTO students (user_id, roll_no, program, year) VALUES (2, 'S2', 'CS', 2024);

-- Link Instructor Profile (Assuming 'inst1' has user_id=3 from Auth DB)
INSERT INTO instructors (user_id, department) VALUES (3, 'CS');

-- Add Sample Course
INSERT INTO courses (code, title, department, credits, description) 
VALUES ('CS101', 'Intro to Java', 'CS', 4, 'Basics of Java');