# ==============================================================================
# Internship Management System - Schema initial MySQL 8
# Version Flyway : V1__init_schema.sql
# ==============================================================================

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ROLE_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_code VARCHAR(30) NOT NULL,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    phone VARCHAR(30) NULL,
    program VARCHAR(120) NOT NULL,
    academic_level VARCHAR(50) NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT pk_students PRIMARY KEY (id),
    CONSTRAINT uk_students_code UNIQUE (student_code),
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE teachers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    teacher_code VARCHAR(30) NOT NULL,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    phone VARCHAR(30) NULL,
    department VARCHAR(120) NOT NULL,
    specialty VARCHAR(120) NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT pk_teachers PRIMARY KEY (id),
    CONSTRAINT uk_teachers_code UNIQUE (teacher_code),
    CONSTRAINT uk_teachers_user UNIQUE (user_id),
    CONSTRAINT fk_teachers_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    sector VARCHAR(120) NOT NULL,
    address VARCHAR(255) NULL,
    city VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'Tunisie',
    website VARCHAR(255) NULL,
    contact_name VARCHAR(120) NOT NULL,
    contact_email VARCHAR(150) NOT NULL,
    contact_phone VARCHAR(30) NULL,
    CONSTRAINT pk_companies PRIMARY KEY (id),
    CONSTRAINT uk_companies_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE internships (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    academic_year VARCHAR(9) NOT NULL,
    internship_type VARCHAR(30) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    company_supervisor_name VARCHAR(120) NULL,
    company_supervisor_email VARCHAR(150) NULL,
    student_id BIGINT NOT NULL,
    teacher_id BIGINT NULL,
    company_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_internships PRIMARY KEY (id),
    CONSTRAINT fk_internships_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE RESTRICT,
    CONSTRAINT fk_internships_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id) ON DELETE RESTRICT,
    CONSTRAINT fk_internships_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE RESTRICT,
    CONSTRAINT chk_internships_dates CHECK (end_date > start_date),
    CONSTRAINT chk_internships_type CHECK (internship_type IN ('INITIATION', 'PERFECTIONNEMENT', 'PFE')),
    CONSTRAINT chk_internships_status CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_internships_student ON internships (student_id);
CREATE INDEX idx_internships_teacher ON internships (teacher_id);
CREATE INDEX idx_internships_company ON internships (company_id);
CREATE INDEX idx_internships_year_status ON internships (academic_year, status);

CREATE TABLE internship_steps (
    id BIGINT NOT NULL AUTO_INCREMENT,
    internship_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NULL,
    order_index INT NOT NULL,
    due_date DATE NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    validated_at DATETIME NULL,
    validated_by_teacher_id BIGINT NULL,
    validation_comment VARCHAR(500) NULL,
    CONSTRAINT pk_internship_steps PRIMARY KEY (id),
    CONSTRAINT uk_steps_internship_order UNIQUE (internship_id, order_index),
    CONSTRAINT fk_steps_internship FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_steps_validated_by FOREIGN KEY (validated_by_teacher_id) REFERENCES teachers (id) ON DELETE SET NULL,
    CONSTRAINT chk_steps_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'SUBMITTED', 'VALIDATED', 'NEEDS_REVISION'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_steps_internship ON internship_steps (internship_id);

CREATE TABLE meetings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    internship_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    scheduled_at DATETIME NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 30,
    mode VARCHAR(20) NOT NULL,
    location_or_link VARCHAR(255) NULL,
    agenda TEXT NULL,
    summary TEXT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT pk_meetings PRIMARY KEY (id),
    CONSTRAINT fk_meetings_internship FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_meetings_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id) ON DELETE RESTRICT,
    CONSTRAINT chk_meetings_duration CHECK (duration_minutes BETWEEN 15 AND 240),
    CONSTRAINT chk_meetings_mode CHECK (mode IN ('IN_PERSON', 'ONLINE')),
    CONSTRAINT chk_meetings_status CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_meetings_internship_date ON meetings (internship_id, scheduled_at);

CREATE TABLE progress_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    internship_id BIGINT NOT NULL,
    step_id BIGINT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    completion_percentage INT NOT NULL,
    declared_at DATETIME NOT NULL,
    CONSTRAINT pk_progress_entries PRIMARY KEY (id),
    CONSTRAINT fk_progress_internship FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_step FOREIGN KEY (step_id) REFERENCES internship_steps (id) ON DELETE SET NULL,
    CONSTRAINT chk_progress_percentage CHECK (completion_percentage BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_progress_internship_date ON progress_entries (internship_id, declared_at);

CREATE TABLE deliverables (
    id BIGINT NOT NULL AUTO_INCREMENT,
    internship_id BIGINT NOT NULL,
    step_id BIGINT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NULL,
    type VARCHAR(30) NOT NULL,
    resource_url VARCHAR(500) NOT NULL,
    submitted_at DATETIME NOT NULL,
    CONSTRAINT pk_deliverables PRIMARY KEY (id),
    CONSTRAINT fk_deliverables_internship FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_deliverables_step FOREIGN KEY (step_id) REFERENCES internship_steps (id) ON DELETE SET NULL,
    CONSTRAINT chk_deliverables_type CHECK (type IN ('REPORT', 'CODE_REPO', 'PRESENTATION', 'DEMO_VIDEO', 'OTHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_deliverables_internship_date ON deliverables (internship_id, submitted_at);

CREATE TABLE observations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    internship_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    step_id BIGINT NULL,
    meeting_id BIGINT NULL,
    type VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT pk_observations PRIMARY KEY (id),
    CONSTRAINT fk_observations_internship FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_observations_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id) ON DELETE RESTRICT,
    CONSTRAINT fk_observations_step FOREIGN KEY (step_id) REFERENCES internship_steps (id) ON DELETE SET NULL,
    CONSTRAINT fk_observations_meeting FOREIGN KEY (meeting_id) REFERENCES meetings (id) ON DELETE SET NULL,
    CONSTRAINT chk_observations_type CHECK (type IN ('OBSERVATION', 'RECOMMENDATION', 'ALERT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_observations_internship_date ON observations (internship_id, created_at);

