-- GPA Calculator Database Schema
-- Run this script to create the database and tables

-- Create database
CREATE DATABASE IF NOT EXISTS gpa_calculator;
USE gpa_calculator;

-- Create students table
CREATE TABLE IF NOT EXISTS students (
    roll VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cgpa DOUBLE NOT NULL,
    total_credit DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create index for faster queries
CREATE INDEX idx_cgpa ON students(cgpa);
CREATE INDEX idx_name ON students(name);

-- Sample data (optional)
-- INSERT INTO students (roll, name, cgpa, total_credit) VALUES 
-- ('2207014', 'Sample Student', 3.75, 120.0);

-- Display table structure
DESCRIBE students;

-- Display all students
SELECT * FROM students;
