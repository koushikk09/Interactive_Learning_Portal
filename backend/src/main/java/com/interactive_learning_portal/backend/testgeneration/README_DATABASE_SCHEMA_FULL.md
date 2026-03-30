<!-- Author: M. Chandrika Sruthi-Intern Batch 3 -->
<!-- Description: Documents the consolidated database schema used by the test generation module. -->

# Full Database Schema (Raw SQL)

Below is the consolidated SQL schema you provided, with spacing normalized and obvious syntax issues fixed (missing `);`, `\REFERENCES` typo, and duplicate `notes` table removed).

```sqlCREATE TABLE USERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status ENUM('PENDING','ACTIVE','SUSPENDED','DELETED') DEFAULT 'PENDING',
    email_verified BOOLEAN DEFAULT FALSE,
    full_name VARCHAR(255),
    profile_image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE ROLES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE USER_ROLES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    role_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES USERS(id),
    FOREIGN KEY (role_id) REFERENCES ROLES(id)
);

CREATE TABLE STUDENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE,
    parent_name VARCHAR(255) NOT NULL,
    parent_email VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    grade_level VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(id)
);

CREATE TABLE TEACHERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE,
    verified_by BIGINT,
    verification_status ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
    qualification VARCHAR(255),
    specialization TEXT,
    experience_years INT,
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(id)
);

CREATE TABLE PARENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(id)
);

CREATE TABLE ADMINS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(id)
);

CREATE TABLE PARENT_STUDENT_MAPPING (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT,
    student_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES PARENTS(id),
    FOREIGN KEY (student_id) REFERENCES STUDENTS(id)
);

CREATE TABLE OTP_VERIFICATIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    identifier VARCHAR(255),
    otp_code VARCHAR(10),
    purpose ENUM('EMAIL_VERIFICATION','PASSWORD_RESET','LOGIN','TEACHER_APPROVAL','ADMIN_INITIAL_VERIFICATION','PARENT_ACCOUNT_ACTIVATION'),
    expires_at TIMESTAMP,
    verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(id)
);

INSERT INTO ROLES (name) VALUES
('STUDENT'),
('PARENT'),
('TEACHER'),
('ADMIN');

CREATE TABLE verification_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    identifier VARCHAR(255),
    token VARCHAR(255),
    purpose ENUM('EMAIL_VERIFICATION','PASSWORD_RESET','LOGIN','TEACHER_APPROVAL','ADMIN_INITIAL_VERIFICATION','PARENT_ACCOUNT_ACTIVATION'),
    expires_at TIMESTAMP,
    verified TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_verification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE password_reset_token (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    expiry_date DATETIME NOT NULL,
    used TINYINT(1) DEFAULT 0
);
CREATE TABLE EXAMS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE SUBJECTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    icon_url VARCHAR(500),
    display_order INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_subject_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE,
    UNIQUE (exam_id, name)
);

CREATE TABLE COURSE_TYPES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE COURSES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    subject_id BIGINT NULL,
    course_type_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    thumbnail_url VARCHAR(500),
    price DECIMAL(10,2) DEFAULT 0,
    validity_days INT NULL,
    published_at TIMESTAMP NULL,
    created_by BIGINT NOT NULL,
    enrollment_count INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (exam_id) REFERENCES EXAMS(id),
    FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id) ON DELETE SET NULL,
    FOREIGN KEY (course_type_id) REFERENCES COURSE_TYPES(id),
    FOREIGN KEY (created_by) REFERENCES USERS(id)
);

CREATE TABLE COURSE_BUNDLES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bundle_course_id BIGINT NOT NULL,
    included_course_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bundle_course_id) REFERENCES COURSES(id) ON DELETE CASCADE,
    FOREIGN KEY (included_course_id) REFERENCES COURSES(id) ON DELETE CASCADE
);

CREATE TABLE TOPICS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subject_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id) ON DELETE CASCADE
);

CREATE TABLE CHAPTERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    topic_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (topic_id) REFERENCES TOPICS(id) ON DELETE CASCADE
);

CREATE TABLE VIDEOS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    video_url VARCHAR(500),
    duration_seconds INT,
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id) ON DELETE CASCADE
);

CREATE TABLE WORKSHEETS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT NOT NULL,
    title VARCHAR(255),
    file_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id) ON DELETE CASCADE
);

CREATE TABLE QUESTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    exam_section_id BIGINT,
    course_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    question_type ENUM('MCQ','MULTI_SELECT','NUMERICAL','BOOLEAN','SUBJECTIVE') NOT NULL,
    difficulty ENUM('EASY','MEDIUM','HARD') NOT NULL,
    question_text TEXT NOT NULL,
    correct_answer_numerical DECIMAL(10,2),
    answer_range_min DECIMAL(10,2),
    answer_range_max DECIMAL(10,2),
    correct_answer_boolean BOOLEAN,
    hint TEXT,
    explanation TEXT,
    marks DECIMAL(5,2) NOT NULL,
    negative_marks DECIMAL(5,2) DEFAULT 0,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE,
    CONSTRAINT fk_question_section FOREIGN KEY (exam_section_id) REFERENCES EXAM_SECTIONS(id) ON DELETE SET NULL,
    CONSTRAINT fk_questions_course FOREIGN KEY (course_id) REFERENCES COURSES(id),
    CONSTRAINT fk_questions_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    CONSTRAINT fk_questions_chapter FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id),
    CONSTRAINT fk_questions_topic FOREIGN KEY (topic_id) REFERENCES TOPICS(id),
    CONSTRAINT fk_questions_user FOREIGN KEY (created_by) REFERENCES USERS(id),
    INDEX idx_question_filter (exam_id, subject_id, topic_id, chapter_id, difficulty, question_type)
);

CREATE TABLE EXAM_PAPERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_pattern_id BIGINT NOT NULL,
    paper_name VARCHAR(100) NOT NULL,
    total_marks INT,
    duration_minutes INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_papers_pattern FOREIGN KEY (exam_pattern_id) REFERENCES EXAM_PATTERNS(id) ON DELETE CASCADE
);

CREATE TABLE EXAM_SUBJECTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_paper_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    total_marks INT,
    duration_minutes INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_subjects_paper FOREIGN KEY (exam_paper_id) REFERENCES EXAM_PAPERS(id) ON DELETE CASCADE,
    CONSTRAINT fk_exam_subjects_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id) ON DELETE CASCADE,
    UNIQUE (exam_paper_id, subject_id)
);

CREATE TABLE EXAM_SECTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_subject_id BIGINT NOT NULL,
    section_name VARCHAR(100),
    question_type ENUM('MCQ','MULTI_SELECT','NUMERICAL','BOOLEAN','SUBJECTIVE') NOT NULL,
    total_questions INT,
    marks_per_question DECIMAL(5,2),
    negative_marks DECIMAL(5,2),
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_sections_subject FOREIGN KEY (exam_subject_id) REFERENCES EXAM_SUBJECTS(id) ON DELETE CASCADE
);

CREATE TABLE EXAM_SECTION_LIMITS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_section_id BIGINT NOT NULL,
    max_questions INT,
    max_attempt INT,
    CONSTRAINT fk_section_limits FOREIGN KEY (exam_section_id) REFERENCES EXAM_SECTIONS(id) ON DELETE CASCADE
);

CREATE TABLE OPTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text TEXT NOT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES QUESTIONS(id) ON DELETE CASCADE
);

CREATE TABLE TEST_TYPES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE TESTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    test_type_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    instructions TEXT,
    total_questions INT NOT NULL,
    total_marks DECIMAL(6,2) NOT NULL,
    passing_marks DECIMAL(6,2),
    duration_minutes INT,
    negative_marking BOOLEAN DEFAULT FALSE,
    show_answers_after ENUM('IMMEDIATE','AFTER_SUBMISSION','AFTER_END_DATE'),
    allow_review BOOLEAN DEFAULT TRUE,
    starts_at TIMESTAMP,
    ends_at TIMESTAMP,
    created_by BIGINT NOT NULL,
    created_role ENUM('STUDENT','TEACHER','ADMIN') NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    status ENUM('DRAFT','PUBLISHED','ARCHIVED') DEFAULT 'DRAFT',
    attempt_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    CONSTRAINT fk_tests_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE,
    CONSTRAINT fk_tests_course FOREIGN KEY (course_id) REFERENCES COURSES(id),
    CONSTRAINT fk_tests_type FOREIGN KEY (test_type_id) REFERENCES TEST_TYPES(id),
    CONSTRAINT fk_tests_user FOREIGN KEY (created_by) REFERENCES USERS(id)
);
CREATE TABLE TEST_SECTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    section_name VARCHAR(100),
    question_type ENUM('MCQ','MULTI_SELECT','NUMERICAL','BOOLEAN','SUBJECTIVE'),
    total_questions INT,
    marks_per_question DECIMAL(5,2),
    negative_marks DECIMAL(5,2),
    display_order INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_test_sections_test FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_test_sections_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    CONSTRAINT uq_test_section UNIQUE (test_id, subject_id, question_type),
    INDEX idx_test_sections_test (test_id)
);

CREATE TABLE TEST_QUESTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    section_id BIGINT,
    marks DECIMAL(5,2) NOT NULL,
    negative_marks DECIMAL(5,2) DEFAULT 0,
    display_order INT,
    is_bonus BOOLEAN DEFAULT FALSE,
    unlock_condition ENUM('NONE','ALL_ATTEMPTED','TIME_BASED') DEFAULT 'NONE',
    CONSTRAINT fk_test_questions_test FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_test_questions_question FOREIGN KEY (question_id) REFERENCES QUESTIONS(id),
    CONSTRAINT fk_test_questions_section FOREIGN KEY (section_id) REFERENCES TEST_SECTIONS(id),
    CONSTRAINT uq_test_question UNIQUE (test_id, question_id)
);

CREATE TABLE QUESTION_SCORING_RULES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    rule_type ENUM('FULL_CORRECT','PARTIAL_CORRECT','WRONG_SELECTION','NO_ATTEMPT') NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_scoring_question FOREIGN KEY (question_id) REFERENCES QUESTIONS(id) ON DELETE CASCADE
);

CREATE TABLE EXAM_PATTERNS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    exam_code VARCHAR(50) NOT NULL,
    pattern_name VARCHAR(100),
    total_marks INT,
    duration_minutes INT,
    version VARCHAR(20) DEFAULT 'v1',
    active BOOLEAN DEFAULT TRUE,
    pattern_json JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_pattern_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE
);

CREATE TABLE TEST_ATTEMPTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    attempt_number INT NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    time_taken_seconds INT,
    total_questions INT,
    questions_attempted INT,
    questions_correct INT,
    questions_incorrect INT,
    questions_skipped INT,
    score DECIMAL(6,2),
    max_score DECIMAL(6,2),
    percentage DECIMAL(5,2),
    status ENUM('IN_PROGRESS','SUBMITTED','EVALUATED') DEFAULT 'IN_PROGRESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempts_test FOREIGN KEY (test_id) REFERENCES TESTS(id),
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    CONSTRAINT uq_test_attempt UNIQUE (test_id, student_id, attempt_number)
);

CREATE TABLE TEST_ANSWERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT,
    selected_option_ids JSON,
    answer_text TEXT,
    answer_numerical DECIMAL(10,2),
    answer_boolean BOOLEAN,
    is_correct BOOLEAN,
    marks_obtained DECIMAL(5,2),
    max_marks DECIMAL(5,2),
    time_spent_seconds INT,
    is_marked_for_review BOOLEAN DEFAULT FALSE,
    answered_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES TEST_ATTEMPTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES QUESTIONS(id),
    CONSTRAINT fk_answers_option FOREIGN KEY (selected_option_id) REFERENCES OPTIONS(id)
);

CREATE TABLE STUDENT_SUBJECT_ACCESS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    exam_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    purchase_id BIGINT NOT NULL,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_subject_access_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_subject_access_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE,
    CONSTRAINT fk_subject_access_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_subject_access_purchase FOREIGN KEY (purchase_id) REFERENCES STUDENT_PURCHASES(id) ON DELETE CASCADE,
    UNIQUE (student_id, subject_id)
);

CREATE TABLE EXAM_SUBJECT_LIMITS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    max_questions INT NOT NULL,
    max_marks DECIMAL(6,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_subject_limit_exam FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE,
    CONSTRAINT fk_exam_subject_limit_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id) ON DELETE CASCADE,
    UNIQUE (exam_id, subject_id)
);

CREATE TABLE TEST_SUBJECTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    question_count INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_test_subject_test FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_test_subject_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    UNIQUE (test_id, subject_id)
);

CREATE TABLE CUSTOM_TEST_CRITERIA (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    topic_id BIGINT,
    chapter_id BIGINT,
    difficulty ENUM('EASY','MEDIUM','HARD'),
    question_count INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_custom_test_test FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_custom_test_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    CONSTRAINT fk_custom_test_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    CONSTRAINT fk_custom_test_topic FOREIGN KEY (topic_id) REFERENCES TOPICS(id),
    CONSTRAINT fk_custom_test_chapter FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id)
);

CREATE TABLE QUESTION_USAGE_LOG (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    student_id BIGINT,
    used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_question_usage_question FOREIGN KEY (question_id) REFERENCES QUESTIONS(id),
    CONSTRAINT fk_question_usage_test FOREIGN KEY (test_id) REFERENCES TESTS(id),
    CONSTRAINT fk_question_usage_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id)
);

CREATE TABLE PURCHASE_PLANS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    duration_days INT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES COURSES(id) ON DELETE CASCADE
);

CREATE TABLE PAYMENT_ORDERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    razorpay_order_id VARCHAR(255) UNIQUE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    status ENUM('CREATED','PAID','FAILED','CANCELLED') DEFAULT 'CREATED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_order_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_payment_order_plan FOREIGN KEY (plan_id) REFERENCES PURCHASE_PLANS(id) ON DELETE RESTRICT,
    INDEX idx_payment_order_student (student_id),
    INDEX idx_payment_order_plan (plan_id),
    INDEX idx_payment_order_status (status)
);

CREATE TABLE PAYMENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    razorpay_payment_id VARCHAR(255) UNIQUE NOT NULL,
    razorpay_signature VARCHAR(500),
    payment_method VARCHAR(100),
    bank VARCHAR(100),
    wallet VARCHAR(100),
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    tax_amount DECIMAL(10,2) DEFAULT 0,
    platform_fee DECIMAL(10,2) DEFAULT 0,
    status ENUM('SUCCESS','FAILED','REFUNDED') NOT NULL,
    failure_reason TEXT,
    payment_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES PAYMENT_ORDERS(id) ON DELETE CASCADE,
    INDEX idx_payments_status (status),
    INDEX idx_payments_order (order_id)
);

CREATE TABLE TRANSACTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    transaction_reference VARCHAR(255),
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_payment FOREIGN KEY (payment_id) REFERENCES PAYMENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_transaction_order FOREIGN KEY (order_id) REFERENCES PAYMENT_ORDERS(id) ON DELETE CASCADE,
    CONSTRAINT fk_transaction_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    UNIQUE (payment_id),
    INDEX idx_transaction_student (student_id),
    INDEX idx_transaction_order (order_id)
);

CREATE TABLE STUDENT_PURCHASES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiry_date TIMESTAMP NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    is_active BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_purchase_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_student_purchase_plan FOREIGN KEY (plan_id) REFERENCES PURCHASE_PLANS(id) ON DELETE RESTRICT,
    CONSTRAINT fk_student_purchase_payment FOREIGN KEY (payment_id) REFERENCES PAYMENTS(id) ON DELETE CASCADE,
    UNIQUE (student_id, plan_id, payment_id),
    INDEX idx_student_purchase_student (student_id),
    INDEX idx_student_purchase_active (is_active),
    INDEX idx_student_purchase_expiry (expiry_date)
);

CREATE TABLE LIVE_CLASSES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    scheduled_time TIMESTAMP NOT NULL,
    duration_minutes INT NOT NULL,
    meeting_link TEXT,
    allow_recording BOOLEAN DEFAULT FALSE,
    status ENUM('UPCOMING','ONGOING','COMPLETED','CANCELLED') NOT NULL,
    recording_url VARCHAR(500),
    recording_duration_minutes INT,
    total_attended INT DEFAULT 0,
    attendance_percentage DECIMAL(5,2) DEFAULT 0.00,
    CONSTRAINT fk_liveclass_course FOREIGN KEY (course_id) REFERENCES COURSES(id),
    CONSTRAINT fk_liveclass_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    CONSTRAINT fk_liveclass_teacher FOREIGN KEY (teacher_id) REFERENCES TEACHERS(id)
);

CREATE TABLE ATTENDANCE (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    live_class_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    attendance_status ENUM('ABSENT','LEFT','PRESENT') NOT NULL,
    CONSTRAINT fk_attendance_liveclass FOREIGN KEY (live_class_id) REFERENCES LIVE_CLASSES(id),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    UNIQUE (live_class_id, student_id)
);

CREATE TABLE LIVE_CLASS_RECORDINGS (
    recording_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    data LONGBLOB NOT NULL,
    duration_seconds INT,
    size_bytes BIGINT,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_recording_liveclass FOREIGN KEY (class_id) REFERENCES LIVE_CLASSES(id)
);

CREATE TABLE POLLS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    live_class_id BIGINT NOT NULL,
    question VARCHAR(500) NOT NULL,
    option1 VARCHAR(255) NOT NULL,
    option2 VARCHAR(255) NOT NULL,
    option3 VARCHAR(255),
    options_json TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_poll_liveclass FOREIGN KEY (live_class_id) REFERENCES LIVE_CLASSES(id)
);

CREATE TABLE POLL_VOTES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    poll_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    selected_option VARCHAR(255) NOT NULL,
    voted_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_vote_poll FOREIGN KEY (poll_id) REFERENCES POLLS(id),
    CONSTRAINT fk_vote_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    UNIQUE (poll_id, student_id)
);

CREATE TABLE QUIZZES (
    quiz_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(150),
    total_marks INT,
    duration_minutes INT,
    is_active BOOLEAN DEFAULT TRUE,
    live_class_ended BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES LIVE_CLASSES(id),
    FOREIGN KEY (teacher_id) REFERENCES TEACHERS(id),
    UNIQUE (class_id)
);

CREATE TABLE QUIZ_QUESTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quiz_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type VARCHAR(30) DEFAULT 'MCQ',
    marks INT NOT NULL,
    CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id) REFERENCES QUIZZES(quiz_id)
);

CREATE TABLE QUIZ_OPTIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text VARCHAR(255) NOT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES QUIZ_QUESTIONS(id)
);

CREATE TABLE QUIZ_ATTEMPTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quiz_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    score INT,
    started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES QUIZZES(quiz_id),
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    UNIQUE (quiz_id, student_id)
);

CREATE TABLE QUIZ_ANSWERS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT,
    is_correct BOOLEAN,
    CONSTRAINT fk_answer_attempt FOREIGN KEY (attempt_id) REFERENCES QUIZ_ATTEMPTS(id),
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES QUIZ_QUESTIONS(id),
    CONSTRAINT fk_answer_option FOREIGN KEY (selected_option_id) REFERENCES QUIZ_OPTIONS(id)
);

CREATE TABLE DOUBTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    question_text TEXT NOT NULL,
    status ENUM('OPEN','RESPONDED','RESOLVED') DEFAULT 'OPEN',
    is_active BOOLEAN DEFAULT TRUE,
    resolved BOOLEAN DEFAULT FALSE,
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_doubts_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_doubts_course FOREIGN KEY (course_id) REFERENCES COURSES(id),
    CONSTRAINT fk_doubts_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    CONSTRAINT fk_doubts_chapter FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id),
    CONSTRAINT fk_doubts_topic FOREIGN KEY (topic_id) REFERENCES TOPICS(id)
);

CREATE TABLE DOUBT_ATTACHMENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doubt_id BIGINT NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_type VARCHAR(100),
    file_size_kb INT,
    uploaded_by_student BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doubt_attachments_doubt FOREIGN KEY (doubt_id) REFERENCES DOUBTS(id) ON DELETE CASCADE
);

CREATE TABLE DOUBT_RESPONSES (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doubt_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    related_video_id BIGINT NULL,
    related_topic_id BIGINT NULL,
    response_text TEXT NOT NULL,
    is_helpful BOOLEAN NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_doubt_responses_doubt FOREIGN KEY (doubt_id) REFERENCES DOUBTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_doubt_responses_teacher FOREIGN KEY (teacher_id) REFERENCES TEACHERS(id),
    CONSTRAINT fk_doubt_responses_video FOREIGN KEY (related_video_id) REFERENCES VIDEOS(id),
    CONSTRAINT fk_doubt_responses_topic FOREIGN KEY (related_topic_id) REFERENCES TOPICS(id)
);

CREATE TABLE IF NOT EXISTS FEEDBACK (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    student_id BIGINT NULL,
    course_id BIGINT NULL,
    test_attempt_id BIGINT NULL,
    feedback_type ENUM('EXAM', 'COURSE', 'APPLICATION', 'PARENT') NOT NULL,
    category ENUM('BUG','PAYMENT','FEATURE_REQUEST','UI_ISSUE','ATTENDANCE','MARKS','PERFORMANCE','STUDY_BEHAVIOR','OTHER') NULL,
    rating DECIMAL(2,1) NULL,
    title VARCHAR(255) NULL,
    review_text TEXT,
    feedback_source ENUM('STUDENT', 'PARENT') NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'RESOLVED', 'REJECTED') NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES USERS(id),
    CONSTRAINT fk_feedback_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id),
    CONSTRAINT fk_feedback_course FOREIGN KEY (course_id) REFERENCES COURSES(id),
    CONSTRAINT fk_feedback_test_attempt FOREIGN KEY (test_attempt_id) REFERENCES TEST_ATTEMPTS(id)
);

CREATE TABLE IF NOT EXISTS FEEDBACK_ATTACHMENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id BIGINT NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_type VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_attachments_feedback FOREIGN KEY (feedback_id) REFERENCES FEEDBACK(id) ON DELETE CASCADE
);

CREATE TABLE notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    video_id BIGINT NULL,
    topic_id BIGINT NULL,
    video_timestamp INT NULL,
    title VARCHAR(255),
    content TEXT,
    is_favorite BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student (student_id),
    INDEX idx_video (video_id),
    INDEX idx_topic (topic_id)
);

CREATE TABLE TEST_REPORTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    total_score DECIMAL(6,2) DEFAULT 0,
    max_score DECIMAL(6,2) DEFAULT 0,
    percentage DECIMAL(5,2) DEFAULT 0,
    correct_count INT DEFAULT 0,
    incorrect_count INT DEFAULT 0,
    skipped_count INT DEFAULT 0,
    marks_gained DECIMAL(6,2) DEFAULT 0,
    marks_lost DECIMAL(6,2) DEFAULT 0,
    time_taken_seconds INT DEFAULT 0,
    rank_position INT,
    total_students INT,
    percentile DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (attempt_id) REFERENCES TEST_ATTEMPTS(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE
);

CREATE TABLE SUBJECT_REPORTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    question_type ENUM('MCQ','NUMERICAL','MULTI_SELECT','NONE') NOT NULL DEFAULT 'NONE',
    total_questions INT DEFAULT 0,
    correct INT DEFAULT 0,
    incorrect INT DEFAULT 0,
    skipped INT DEFAULT 0,
    marks_obtained DECIMAL(6,2) DEFAULT 0,
    max_marks DECIMAL(6,2) DEFAULT 0,
    marks_lost DECIMAL(6,2) DEFAULT 0,
    easy_correct INT DEFAULT 0,
    easy_total INT DEFAULT 0,
    medium_correct INT DEFAULT 0,
    medium_total INT DEFAULT 0,
    hard_correct INT DEFAULT 0,
    hard_total INT DEFAULT 0,
    avg_time_seconds DECIMAL(6,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sr_attempt FOREIGN KEY (attempt_id) REFERENCES TEST_ATTEMPTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_sr_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_sr_test FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    CONSTRAINT fk_sr_subject FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    UNIQUE uq_sr (attempt_id, subject_id, question_type)
);

CREATE TABLE CHAPTER_REPORTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    total INT DEFAULT 0,
    correct INT DEFAULT 0,
    incorrect INT DEFAULT 0,
    skipped INT DEFAULT 0,
    marks_obtained DECIMAL(6,2) DEFAULT 0,
    avg_time_seconds DECIMAL(6,2),
    easy_correct INT DEFAULT 0,
    easy_total INT DEFAULT 0,
    medium_correct INT DEFAULT 0,
    medium_total INT DEFAULT 0,
    hard_correct INT DEFAULT 0,
    hard_total INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (attempt_id, chapter_id, topic_id),
    FOREIGN KEY (attempt_id) REFERENCES TEST_ATTEMPTS(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    FOREIGN KEY (test_id) REFERENCES TESTS(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES SUBJECTS(id),
    FOREIGN KEY (chapter_id) REFERENCES CHAPTERS(id),
    FOREIGN KEY (topic_id) REFERENCES TOPICS(id)
);

CREATE TABLE STUDENT_STATS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    exam_id BIGINT NOT NULL,
    tests_attempted INT DEFAULT 0,
    tests_available INT DEFAULT 0,
    avg_score_percentage DECIMAL(5,2) DEFAULT 0,
    best_score_percentage DECIMAL(5,2) DEFAULT 0,
    best_rank INT,
    total_correct INT DEFAULT 0,
    total_attempted_qs INT DEFAULT 0,
    current_streak INT DEFAULT 0,
    max_streak INT DEFAULT 0,
    last_attempt_date DATE,
    last_updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (student_id, exam_id),
    FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    FOREIGN KEY (exam_id) REFERENCES EXAMS(id) ON DELETE CASCADE
);

CREATE TABLE DAILY_ACTIVITY (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    activity_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_daily_student FOREIGN KEY (student_id) REFERENCES STUDENTS(id) ON DELETE CASCADE,
    UNIQUE (student_id, activity_date)
);

CREATE TABLE NOTIFICATIONS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('LIVE_CLASS_SCHEDULED','TEACHER_REPLIED_TO_DOUBT','STUDENT_INACTIVE','EXAM_SCHEDULED','NEW_COURSE_AVAILABLE','TEST_RESULTS_PUBLISHED','PAYMENT_SUCCESSFUL','MISSED_LIVE_CLASS','LATEST_TEST_RESULT_AVAILABLE','STUDENT_INACTIVITY_ALERT','STUDENT_RAISED_DOUBT','TEST_RESULTS_PUBLISHED_ALL','STUDENT_REPORT_AVAILABLE','EXAM_RESULTS_PUBLISHED','TEACHER_PERFORMANCE_REPORT','FEE_PAYMENT_RECEIVED','NEW_USER_REGISTRATION','PASSWORD_CHANGED','FEEDBACK_SUBMITTED') NOT NULL,
    role ENUM('STUDENT','PARENT','TEACHER','ADMIN') NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    redirect_url VARCHAR(500) NULL,
    metadata JSON NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES USERS(id) ON DELETE CASCADE
);

CREATE TABLE NOTIFICATION_EVENTS (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type ENUM('LIVE_CLASS_SCHEDULED','DOUBT_REPLY_ADDED','TEST_RESULT_PUBLISHED','EXAM_SCHEDULED','COURSE_PUBLISHED','PAYMENT_COMPLETED','DOUBT_RAISED','NEW_USER_REGISTERED','PASSWORD_CHANGED','FEEDBACK_SUBMITTED') NOT NULL,
    reference_type VARCHAR(50) NULL,
    reference_id BIGINT NULL,
    triggered_by_user_id BIGINT NULL,
    status ENUM('PENDING','PROCESSING','DONE','FAILED') NOT NULL DEFAULT 'PENDING',
    processed_at TIMESTAMP NULL,
    failure_reason TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ne_user FOREIGN KEY (triggered_by_user_id) REFERENCES USERS(id) ON DELETE SET NULL
);
```
CREATE TABLE IF NOT EXISTS sme_tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NULL,
    exam_code VARCHAR(100) NOT NULL,
    pattern_version VARCHAR(100) NULL,
    test_number VARCHAR(100) NULL,
    title VARCHAR(255) NOT NULL,
    instructions TEXT NULL,
    status VARCHAR(50) NOT NULL,
    duration_minutes INT NULL,
    start_at DATETIME NULL,
    end_at DATETIME NULL,
    timezone VARCHAR(50) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NULL,
    updated_at DATETIME NULL,
    deleted_at DATETIME NULL,
    version BIGINT NULL,
    INDEX idx_sme_tests_exam_code (exam_code),
    INDEX idx_sme_tests_exam_id (exam_id),
    INDEX idx_sme_tests_status (status)
);

CREATE TABLE IF NOT EXISTS sme_exam_patterns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NULL,
    exam_code VARCHAR(100) NOT NULL,
    exam_name VARCHAR(255) NOT NULL,
    version VARCHAR(100) NULL,
    duration_minutes INT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_sme_exam_patterns_exam_code (exam_code),
    INDEX idx_sme_exam_patterns_exam_id (exam_id),
    INDEX idx_sme_exam_patterns_active (active)
);

CREATE TABLE IF NOT EXISTS sme_exam_pattern_sections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pattern_id BIGINT NOT NULL,
    subject_id BIGINT NULL,
    section_name VARCHAR(100) NULL,
    question_type VARCHAR(50) NULL,
    question_count INT NULL,
    marks_per_question DECIMAL(5,2) NULL,
    negative_marks DECIMAL(5,2) NULL,
    CONSTRAINT fk_sme_exam_pattern_sections_pattern
        FOREIGN KEY (pattern_id) REFERENCES sme_exam_patterns(id)
        ON DELETE CASCADE,
    INDEX idx_sme_exam_pattern_sections_pattern_id (pattern_id),
    INDEX idx_sme_exam_pattern_sections_subject_id (subject_id)
);

CREATE TABLE IF NOT EXISTS sme_test_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    subject_id BIGINT NULL,
    section_name VARCHAR(100) NULL,
    question_type VARCHAR(50) NULL,
    marks DECIMAL(5,2) NULL,
    negative_marks DECIMAL(5,2) NULL,
    display_order INT NULL,
    added_by BIGINT NULL,
    added_at DATETIME NULL,
    CONSTRAINT fk_sme_test_questions_test
        FOREIGN KEY (test_id) REFERENCES sme_tests(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_sme_test_questions_question
        FOREIGN KEY (question_id) REFERENCES questions(id)
        ON DELETE CASCADE,
    INDEX idx_sme_test_questions_test_id (test_id),
    INDEX idx_sme_test_questions_question_id (question_id)
);

CREATE TABLE IF NOT EXISTS sme_test_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL,
    message TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NULL,
    CONSTRAINT fk_sme_test_audit_logs_test
        FOREIGN KEY (test_id) REFERENCES sme_tests(id)
        ON DELETE CASCADE,
    INDEX idx_sme_test_audit_logs_test_id (test_id),
    INDEX idx_sme_test_audit_logs_action (action)
);