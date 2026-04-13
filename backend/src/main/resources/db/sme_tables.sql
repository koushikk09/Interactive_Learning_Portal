CREATE TABLE IF NOT EXISTS sme_exam_patterns (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exam_id BIGINT DEFAULT NULL,
  exam_code VARCHAR(255) DEFAULT NULL,
  exam_name VARCHAR(255) DEFAULT NULL,
  version VARCHAR(255) DEFAULT NULL,
  duration_minutes INT DEFAULT NULL,
  active BIT(1) DEFAULT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS sme_exam_pattern_sections (
  id BIGINT NOT NULL AUTO_INCREMENT,
  pattern_id BIGINT DEFAULT NULL,
  subject_id BIGINT DEFAULT NULL,
  section_name VARCHAR(255) DEFAULT NULL,
  question_type VARCHAR(255) DEFAULT NULL,
  question_count INT DEFAULT NULL,
  marks_per_question DECIMAL(5,2) DEFAULT NULL,
  negative_marks DECIMAL(5,2) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_sme_exam_pattern_sections_pattern_id (pattern_id),
  CONSTRAINT fk_sme_exam_pattern_sections_pattern
    FOREIGN KEY (pattern_id) REFERENCES sme_exam_patterns (id)
    ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sme_tests (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exam_id BIGINT DEFAULT NULL,
  exam_code VARCHAR(255) DEFAULT NULL,
  pattern_version VARCHAR(255) DEFAULT NULL,
  test_number VARCHAR(255) DEFAULT NULL,
  title VARCHAR(255) DEFAULT NULL,
  instructions TEXT,
  status ENUM('DRAFT','PUBLISHED','ARCHIVED') DEFAULT 'DRAFT',
  duration_minutes INT DEFAULT NULL,
  start_at DATETIME(6) DEFAULT NULL,
  end_at DATETIME(6) DEFAULT NULL,
  timezone VARCHAR(255) DEFAULT NULL,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME(6) DEFAULT NULL,
  updated_at DATETIME(6) DEFAULT NULL,
  deleted_at DATETIME(6) DEFAULT NULL,
  version BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sme_tests_test_number (test_number)
);

CREATE TABLE IF NOT EXISTS sme_test_questions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  test_id BIGINT DEFAULT NULL,
  question_id BIGINT DEFAULT NULL,
  subject_id BIGINT DEFAULT NULL,
  section_name VARCHAR(255) DEFAULT NULL,
  question_type VARCHAR(255) DEFAULT NULL,
  marks DECIMAL(5,2) DEFAULT NULL,
  negative_marks DECIMAL(5,2) DEFAULT NULL,
  display_order INT DEFAULT NULL,
  added_by BIGINT DEFAULT NULL,
  added_at DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_sme_test_questions_test_id (test_id),
  KEY idx_sme_test_questions_question_id (question_id),
  CONSTRAINT fk_sme_test_questions_test
    FOREIGN KEY (test_id) REFERENCES sme_tests (id)
    ON DELETE CASCADE,
  CONSTRAINT fk_sme_test_questions_question
    FOREIGN KEY (question_id) REFERENCES questions (id)
    ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sme_test_audit_logs (
  id BIGINT NOT NULL AUTO_INCREMENT,
  test_id BIGINT DEFAULT NULL,
  action VARCHAR(255) DEFAULT NULL,
  message TEXT,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_sme_test_audit_logs_test_id (test_id),
  CONSTRAINT fk_sme_test_audit_logs_test
    FOREIGN KEY (test_id) REFERENCES sme_tests (id)
    ON DELETE CASCADE
);
