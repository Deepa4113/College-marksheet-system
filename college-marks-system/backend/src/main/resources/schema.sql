-- College Mark Management System - PostgreSQL Schema

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Departments
CREATE TABLE departments (
    id SERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL
);

INSERT INTO departments (code, name) VALUES
('CSE',       'Computer Science & Engineering'),
('CSE_AIML',  'CSE - AI & Machine Learning'),
('BIOTECH',   'Biotechnology'),
('BIM',       'Biomedical & Instrumentation'),
('AIDS',      'Artificial Intelligence & Data Science'),
('CSBS',      'Computer Science & Business Systems'),
('IT',        'Information Technology'),
('CIVIL',     'Civil Engineering'),
('CHEMICAL',  'Chemical Engineering'),
('MECH',      'Mechanical Engineering');

-- Years
CREATE TABLE years (
    id SERIAL PRIMARY KEY,
    year_number INT UNIQUE NOT NULL,
    label VARCHAR(20) NOT NULL
);

INSERT INTO years (year_number, label) VALUES
(1, 'First Year'),
(2, 'Second Year'),
(3, 'Third Year'),
(4, 'Fourth Year');

-- Admin table
CREATE TABLE admins (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Teachers
CREATE TABLE teachers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    teacher_id VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    email VARCHAR(150) UNIQUE,
    department_id INT REFERENCES departments(id),
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    is_active BOOLEAN DEFAULT TRUE
);

-- Students
CREATE TABLE students (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    register_number VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    department_id INT REFERENCES departments(id),
    year_id INT REFERENCES years(id),
    created_at TIMESTAMP DEFAULT NOW(),
    is_active BOOLEAN DEFAULT TRUE
);

-- Subjects
CREATE TABLE subjects (
    id SERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(150) NOT NULL,
    department_id INT REFERENCES departments(id),
    year_id INT REFERENCES years(id),
    credits INT DEFAULT 3,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Marks
CREATE TABLE marks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_id UUID REFERENCES students(id) ON DELETE CASCADE,
    subject_id INT REFERENCES subjects(id) ON DELETE CASCADE,
    teacher_id UUID REFERENCES teachers(id),
    internal1 NUMERIC(5,2) DEFAULT 0,
    internal2 NUMERIC(5,2) DEFAULT 0,
    internal3 NUMERIC(5,2) DEFAULT 0,
    practical NUMERIC(5,2) DEFAULT 0,
    semester_exam NUMERIC(5,2) DEFAULT 0,
    total NUMERIC(5,2) GENERATED ALWAYS AS
        (internal1 + internal2 + internal3 + practical + semester_exam) STORED,
    grade VARCHAR(5),
    remarks TEXT,
    entered_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(student_id, subject_id)
);

-- Audit log
CREATE TABLE audit_log (
    id SERIAL PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    performed_by VARCHAR(100),
    role VARCHAR(20),
    details TEXT,
    timestamp TIMESTAMP DEFAULT NOW()
);

-- Default admin (password: Admin@123)
INSERT INTO admins (name, email, password_hash) VALUES
('Super Admin', 'admin@college.edu', '$2a$12$KQW8YQ.ZzQ7v5k5z5k5z5uQ7v5k5z5k5z5k5z5k5z5k5z5k5z5k5');
