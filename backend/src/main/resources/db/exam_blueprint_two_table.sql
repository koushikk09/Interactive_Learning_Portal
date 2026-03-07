-- MySQL Workbench script
-- Purpose: store exam + subject/topic/chapter + sections + question types
-- in a compact 2-table model.

-- =========================================================
-- 1) EXAM MASTER (one row per exam)
-- =========================================================
CREATE TABLE IF NOT EXISTS exam_master (
    exam_code VARCHAR(50) PRIMARY KEY,
    exam_name VARCHAR(255) NOT NULL,
    total_duration_minutes INT NOT NULL,
    total_questions INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =========================================================
-- 2) EXAM BLUEPRINT (subject/topic/chapter/section rules)
-- =========================================================
CREATE TABLE IF NOT EXISTS exam_blueprint (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_code VARCHAR(50) NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    topic_name VARCHAR(150) NULL,
    chapter_name VARCHAR(200) NULL,
    section_name VARCHAR(50) NULL,              -- e.g. Section A, Section B
    question_type VARCHAR(50) NULL,             -- e.g. MCQ, NUMERICAL
    max_questions INT NOT NULL,                 -- allowed questions for this row scope
    max_duration_minutes INT NOT NULL,          -- allowed duration for this row scope
    minutes_per_question INT NOT NULL DEFAULT 1,
    row_scope ENUM('SUBJECT', 'TOPIC', 'CHAPTER') NOT NULL DEFAULT 'SUBJECT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_blueprint_exam
        FOREIGN KEY (exam_code) REFERENCES exam_master(exam_code)
        ON DELETE CASCADE,
    INDEX idx_exam_subject (exam_code, subject_name),
    INDEX idx_exam_subject_topic (exam_code, subject_name, topic_name),
    INDEX idx_exam_subject_topic_chapter (exam_code, subject_name, topic_name, chapter_name)
);

-- =========================================================
-- Seed exam master
-- =========================================================
INSERT INTO exam_master (exam_code, exam_name, total_duration_minutes, total_questions, is_active)
VALUES
('JEE_MAIN', 'Joint Entrance Examination - Main', 180, 75, TRUE),
('EAMCET_ENG', 'Engineering Agricultural and Medical CET - Engineering', 180, 160, TRUE),
('BITSAT', 'BITS Admission Test', 180, 130, TRUE),
('NEET_UG', 'National Eligibility cum Entrance Test - UG', 200, 180, TRUE)
ON DUPLICATE KEY UPDATE
exam_name = VALUES(exam_name),
total_duration_minutes = VALUES(total_duration_minutes),
total_questions = VALUES(total_questions),
is_active = VALUES(is_active);

-- =========================================================
-- Seed full blueprint data (non-null topic/chapter values)
-- =========================================================
DELETE FROM exam_blueprint;

-- SUBJECT-level rules (used for validation)
INSERT INTO exam_blueprint
(exam_code, subject_name, topic_name, chapter_name, section_name, question_type, max_questions, max_duration_minutes, minutes_per_question, row_scope)
VALUES
-- JEE Main
('JEE_MAIN', 'PHYSICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_A', 'MCQ', 20, 20, 1, 'SUBJECT'),
('JEE_MAIN', 'PHYSICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_B', 'NUMERICAL', 5, 5, 1, 'SUBJECT'),
('JEE_MAIN', 'CHEMISTRY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_A', 'MCQ', 20, 20, 1, 'SUBJECT'),
('JEE_MAIN', 'CHEMISTRY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_B', 'NUMERICAL', 5, 5, 1, 'SUBJECT'),
('JEE_MAIN', 'MATHEMATICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_A', 'MCQ', 20, 20, 1, 'SUBJECT'),
('JEE_MAIN', 'MATHEMATICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'SECTION_B', 'NUMERICAL', 5, 5, 1, 'SUBJECT'),

-- EAMCET
('EAMCET_ENG', 'MATHEMATICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 80, 80, 1, 'SUBJECT'),
('EAMCET_ENG', 'PHYSICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 40, 40, 1, 'SUBJECT'),
('EAMCET_ENG', 'CHEMISTRY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 40, 40, 1, 'SUBJECT'),

-- BITSAT
('BITSAT', 'PHYSICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 30, 30, 1, 'SUBJECT'),
('BITSAT', 'CHEMISTRY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 30, 30, 1, 'SUBJECT'),
('BITSAT', 'MATHEMATICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 40, 40, 1, 'SUBJECT'),
('BITSAT', 'ENGLISH', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 10, 10, 1, 'SUBJECT'),
('BITSAT', 'LOGICAL_REASONING', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 20, 20, 1, 'SUBJECT'),

-- NEET
('NEET_UG', 'PHYSICS', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 45, 45, 1, 'SUBJECT'),
('NEET_UG', 'CHEMISTRY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 45, 45, 1, 'SUBJECT'),
('NEET_UG', 'BIOLOGY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 90, 90, 1, 'SUBJECT'),
('NEET_UG', 'BOTANY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 45, 45, 1, 'SUBJECT'),
('NEET_UG', 'ZOOLOGY', 'ALL_TOPICS', 'ALL_CHAPTERS', 'GENERAL', 'MCQ', 45, 45, 1, 'SUBJECT');

-- CHAPTER-level syllabus rows (your full list)
INSERT INTO exam_blueprint
(exam_code, subject_name, topic_name, chapter_name, section_name, question_type, max_questions, max_duration_minutes, minutes_per_question, row_scope)
VALUES
-- ===================== JEE MAIN =====================
-- Physics
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Units & Measurements', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Kinematics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Laws of Motion', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Work, Energy & Power', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Centre of Mass', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Rotational Motion', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Gravitation', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Mechanical Properties of Solids', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Mechanical Properties of Fluids', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Oscillations', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Mechanics', 'Waves', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Thermodynamics & Kinetic Theory', 'Thermal Properties of Matter', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Thermodynamics & Kinetic Theory', 'Thermodynamics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Thermodynamics & Kinetic Theory', 'Kinetic Theory of Gases', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Electrostatics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Current Electricity', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Magnetic Effects of Current', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Magnetism & Matter', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Electromagnetic Induction', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Electricity & Magnetism', 'Alternating Current', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Optics', 'Ray Optics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Optics', 'Wave Optics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Modern Physics', 'Dual Nature of Matter & Radiation', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Modern Physics', 'Atoms', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Modern Physics', 'Nuclei', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Modern Physics', 'Semiconductor Electronics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'PHYSICS', 'Modern Physics', 'Communication Systems', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
-- Chemistry
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Some Basic Concepts of Chemistry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Atomic Structure', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Chemical Bonding & Molecular Structure', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'States of Matter', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Thermodynamics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Equilibrium', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Redox Reactions', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Solutions', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Electrochemistry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Chemical Kinetics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Physical Chemistry', 'Surface Chemistry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'Classification of Elements', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'Periodicity', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'Hydrogen', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 's-Block Elements', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'p-Block Elements', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'd & f Block Elements', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'Coordination Compounds', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'Environmental Chemistry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Inorganic Chemistry', 'General Principles of Metallurgy', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Basic Principles of Organic Chemistry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Hydrocarbons', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Haloalkanes & Haloarenes', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Alcohols, Phenols & Ethers', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Aldehydes, Ketones & Carboxylic Acids', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Amines', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Biomolecules', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Polymers', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'CHEMISTRY', 'Organic Chemistry', 'Chemistry in Everyday Life', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
-- Mathematics
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Sets, Relations & Functions', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Complex Numbers', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Quadratic Equations', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Matrices', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Determinants', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Permutations & Combinations', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Binomial Theorem', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Sequences & Series', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Mathematical Induction', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Probability', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Algebra', 'Statistics', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Limits', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Continuity & Differentiability', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Applications of Derivatives', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Indefinite Integration', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Definite Integration', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Calculus', 'Differential Equations', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Coordinate Geometry', 'Straight Lines', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Coordinate Geometry', 'Circles', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Coordinate Geometry', 'Conic Sections', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Coordinate Geometry', 'Three Dimensional Geometry', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Trigonometry', 'Trigonometric Ratios & Identities', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Trigonometry', 'Trigonometric Equations', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),
('JEE_MAIN', 'MATHEMATICS', 'Trigonometry', 'Inverse Trigonometric Functions', 'ALL', 'MIXED', 0, 0, 1, 'CHAPTER'),

-- ===================== EAMCET =====================
-- Mathematics
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Complex Numbers', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Quadratic Equations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Theory of Equations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Permutations & Combinations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Binomial Theorem', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Sequences & Series', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Matrices', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Determinants', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Probability', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Algebra', 'Statistics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Trigonometry', 'Trigonometric Ratios', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Trigonometry', 'Identities', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Trigonometry', 'Equations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Trigonometry', 'Inverse Trigonometric Functions', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Straight Lines', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Pair of Lines', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Circles', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Parabola', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Ellipse', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Coordinate Geometry', 'Hyperbola', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Limits', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Continuity', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Differentiation', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Applications of Derivatives', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Integration', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Calculus', 'Differential Equations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'MATHEMATICS', 'Vectors', 'Vector Algebra', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
-- Physics
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Units & Dimensions', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Motion in 1D & 2D', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Laws of Motion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Work, Energy & Power', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Rotational Motion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Mechanics', 'Gravitation', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Heat & Thermodynamics', 'Thermal Properties', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Heat & Thermodynamics', 'Thermodynamics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Heat & Thermodynamics', 'Kinetic Theory', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Waves & Oscillations', 'SHM', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Waves & Oscillations', 'Waves', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Electricity & Magnetism', 'Electrostatics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Electricity & Magnetism', 'Current Electricity', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Electricity & Magnetism', 'Magnetism', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Electricity & Magnetism', 'EMI & AC', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Modern Physics', 'Atoms', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Modern Physics', 'Nuclei', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'PHYSICS', 'Modern Physics', 'Semiconductors', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
-- Chemistry
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Atomic Structure', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Chemical Bonding', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Thermodynamics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Equilibrium', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Electrochemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Physical Chemistry', 'Chemical Kinetics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Inorganic Chemistry', 'Periodic Table', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Inorganic Chemistry', 's, p, d Block', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Inorganic Chemistry', 'Coordination Compounds', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Inorganic Chemistry', 'Metallurgy', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Basic Concepts', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Hydrocarbons', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Alcohols, Phenols, Ethers', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Aldehydes & Ketones', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Amines', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('EAMCET_ENG', 'CHEMISTRY', 'Organic Chemistry', 'Biomolecules', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),

-- ===================== BITSAT =====================
('BITSAT', 'MATHEMATICS', 'Algebra', 'Algebra', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'MATHEMATICS', 'Trigonometry', 'Trigonometry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'MATHEMATICS', 'Coordinate Geometry', 'Coordinate Geometry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'MATHEMATICS', 'Calculus', 'Calculus', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'MATHEMATICS', 'Vectors', 'Vectors', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Mechanics', 'Mechanics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Thermodynamics', 'Thermodynamics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Oscillations & Waves', 'Oscillations & Waves', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Electricity & Magnetism', 'Electricity & Magnetism', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Optics', 'Optics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'PHYSICS', 'Modern Physics', 'Modern Physics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'CHEMISTRY', 'Physical Chemistry', 'Physical Chemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'CHEMISTRY', 'Inorganic Chemistry', 'Inorganic Chemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'CHEMISTRY', 'Organic Chemistry', 'Organic Chemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'ENGLISH', 'English', 'Grammar', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'ENGLISH', 'English', 'Vocabulary', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'ENGLISH', 'English', 'Sentence Completion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'ENGLISH', 'English', 'Reading Comprehension', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'LOGICAL_REASONING', 'Logical Reasoning', 'Verbal Reasoning', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'LOGICAL_REASONING', 'Logical Reasoning', 'Non-Verbal Reasoning', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('BITSAT', 'LOGICAL_REASONING', 'Logical Reasoning', 'Analytical Reasoning', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),

-- ===================== NEET UG =====================
-- Physics
('NEET_UG', 'PHYSICS', 'Mechanics', 'Motion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Mechanics', 'Laws of Motion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Mechanics', 'Work, Energy & Power', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Mechanics', 'Rotational Motion', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Mechanics', 'Gravitation', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Heat & Thermodynamics', 'Thermal Physics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Heat & Thermodynamics', 'Thermodynamics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Waves', 'Oscillations', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Waves', 'Waves', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Electricity & Magnetism', 'Electrostatics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Electricity & Magnetism', 'Current Electricity', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Electricity & Magnetism', 'Magnetism', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Electricity & Magnetism', 'EMI', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Optics', 'Ray Optics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Optics', 'Wave Optics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Modern Physics', 'Dual Nature', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Modern Physics', 'Atoms', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Modern Physics', 'Nuclei', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'PHYSICS', 'Modern Physics', 'Semiconductors', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
-- Chemistry
('NEET_UG', 'CHEMISTRY', 'Physical Chemistry', 'Atomic Structure', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Physical Chemistry', 'Thermodynamics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Physical Chemistry', 'Equilibrium', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Physical Chemistry', 'Electrochemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Physical Chemistry', 'Chemical Kinetics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Inorganic Chemistry', 'Periodic Table', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Inorganic Chemistry', 'Chemical Bonding', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Inorganic Chemistry', 's, p, d Block', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Inorganic Chemistry', 'Coordination Compounds', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'General Organic Chemistry', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'Hydrocarbons', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'Alcohols', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'Aldehydes & Ketones', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'Amines', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'CHEMISTRY', 'Organic Chemistry', 'Biomolecules', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
-- Biology
('NEET_UG', 'BIOLOGY', 'Botany', 'Cell Structure', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Botany', 'Plant Physiology', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Botany', 'Genetics', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Botany', 'Ecology', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Botany', 'Plant Reproduction', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Zoology', 'Human Physiology', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Zoology', 'Reproduction', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Zoology', 'Evolution', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Zoology', 'Biotechnology', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER'),
('NEET_UG', 'BIOLOGY', 'Zoology', 'Animal Kingdom', 'ALL', 'MCQ', 0, 0, 1, 'CHAPTER');
