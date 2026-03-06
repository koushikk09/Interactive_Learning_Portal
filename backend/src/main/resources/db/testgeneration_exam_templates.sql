-- Run this once on your MySQL database (project) before using examCode constraints.

CREATE TABLE IF NOT EXISTS exam_templates (
    code VARCHAR(50) PRIMARY KEY,
    exam_name VARCHAR(255) NOT NULL,
    total_duration_minutes INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS exam_subject_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_code VARCHAR(50) NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    max_questions INT NOT NULL,
    minutes_per_question INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_exam_subject_templates_exam
        FOREIGN KEY (exam_code) REFERENCES exam_templates(code)
        ON DELETE CASCADE,
    CONSTRAINT uk_exam_subject UNIQUE (exam_code, subject_name)
);

INSERT INTO exam_templates (code, exam_name, total_duration_minutes, is_active)
VALUES
('JEE_MAIN', 'Joint Entrance Examination - Main', 180, TRUE),
('EAMCET_ENG', 'Engineering Agricultural and Medical Common Entrance Test - Engineering', 180, TRUE),
('BITSAT', 'BITS Admission Test', 180, TRUE),
('NEET_UG', 'National Eligibility cum Entrance Test - UG', 200, TRUE)
ON DUPLICATE KEY UPDATE
exam_name = VALUES(exam_name),
total_duration_minutes = VALUES(total_duration_minutes),
is_active = VALUES(is_active);

INSERT INTO exam_subject_templates (exam_code, subject_name, max_questions, minutes_per_question)
VALUES
('JEE_MAIN', 'PHYSICS', 25, 1),
('JEE_MAIN', 'CHEMISTRY', 25, 1),
('JEE_MAIN', 'MATHEMATICS', 25, 1),

('EAMCET_ENG', 'MATHEMATICS', 80, 1),
('EAMCET_ENG', 'PHYSICS', 40, 1),
('EAMCET_ENG', 'CHEMISTRY', 40, 1),

('BITSAT', 'PHYSICS', 30, 1),
('BITSAT', 'CHEMISTRY', 30, 1),
('BITSAT', 'MATHEMATICS', 40, 1),
('BITSAT', 'ENGLISH', 10, 1),
('BITSAT', 'LOGICAL_REASONING', 20, 1),

('NEET_UG', 'PHYSICS', 45, 1),
('NEET_UG', 'CHEMISTRY', 45, 1),
('NEET_UG', 'BIOLOGY', 90, 1),
('NEET_UG', 'BOTANY', 45, 1),
('NEET_UG', 'ZOOLOGY', 45, 1)
ON DUPLICATE KEY UPDATE
max_questions = VALUES(max_questions),
minutes_per_question = VALUES(minutes_per_question);
