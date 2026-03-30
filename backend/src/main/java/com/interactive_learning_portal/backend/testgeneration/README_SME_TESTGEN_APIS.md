<!-- Author: M. Chandrika Sruthi-Intern Batch 3 -->
<!-- Description: Documents the SME test generation APIs. -->

# SME Test Generation APIs (Admin)

Base URL (local): `http://localhost:8080`

This document describes **admin-only SME test creation** APIs for fixed exam patterns.
Admins can **only add questions** that match the predefined pattern; they cannot modify pattern rules.

## Supported Exam Types (Fixed Patterns)
- JEE Mains
- NEET (UG)
- BITSAT
- TS/AP EAPCET
- VITEEE
- AEEE (Amrita Entrance Exam)
- SRMJEE
- Manipal MET
- MHT CET
- KCET (Karnataka CET)
- CG PET (Chhattisgarh PET)
- WBJEE (West Bengal JEE)
- JEE Advanced
- COMEDK UGET
- CPGET

Legacy names like `EAMCET` and `CUET` are not part of the supported list.

### BITSAT Pattern
- Mathematics: `40` questions, `MCQ`, `+3 / -1`
- Physics: `30` questions, `MCQ`, `+3 / -1`
- Chemistry: `30` questions, `MCQ`, `+3 / -1`
- English & LR: `30` questions, `MCQ`, `+3 / -1`
- Type: `Full Test`
- Total Marks: `390 + 36` extra
- Duration: `180` minutes
- Note: `3` extra questions per subject are available for bonus attempts.

## Core Rules
- Questions **must** match the exam pattern (subject/section/question type).
- Cannot exceed question count per section (or subject when sections are not used).
- Marking scheme comes **only** from the exam pattern.
- Validate pattern compliance before publishing.
- Supported question types: `MCQ`, `NAT`, `MULTI_CORRECT`.
- Once published, tests are **locked** (no add/remove/edit except schedule updates/unpublish).
- Soft delete only (`deletedAt`), no hard delete.
- Optimistic locking via `version`.

---

## Auth Summary
- Admin/SME endpoints require `Authorization: Bearer <JWT>`.

---

## Exam Pattern APIs (Read-Only)

### 1) List Exam Types
- Method: `GET`
- URL: `/api/admin/sme/exams`
- Response (example):
```json
[
  { "examCode": "JEE_MAIN", "examName": "JEE Mains" },
  { "examCode": "NEET_UG", "examName": "NEET (UG)" }
]
```

### 2) Get Exam Pattern by Code
- Method: `GET`
- URL: `/api/admin/sme/exams/{examCode}/pattern`
- Response (example):
```json
{
  "examCode": "JEE_MAIN",
  "examName": "JEE Mains",
  "version": "2026-V1",
  "durationMinutes": 180,
  "subjects": [
    {
      "subjectId": 1,
      "subjectName": "Physics",
      "sections": [
        {
          "sectionName": "Section A",
          "questionType": "MCQ",
          "questionCount": 20,
          "marksPerQuestion": 4,
          "negativeMarks": -1
        },
        {
          "sectionName": "Section B",
          "questionType": "NAT",
          "questionCount": 10,
          "marksPerQuestion": 4,
          "negativeMarks": 0
        }
      ]
    }
  ]
}
```
- Notes: pattern is **read-only** for admins.

---

## Question Bank Discovery (Admin)

### 3) Search Questions
- Method: `GET`
- URL: `/api/admin/sme/questions/search`
- Query params: `examCode`, `subjectId`, `topicId`, `chapterId`, `difficulty`, `questionType`, `page`, `size`, `patternOnly`
- Response type: `SmeQuestionSearchResponse`

### 4) Question Preview
- Method: `GET`
- URL: `/api/admin/sme/questions/{questionId}`
- Response type: `SmeQuestionPreviewView` (includes options + correct flags)

---

## SME Test Draft APIs (Admin)

### 5) Create SME Test (Draft)
- Method: `POST`
- URL: `/api/admin/sme/tests`
- Request body (example):
```json
{
  "testName": "JEE Main SME Test 1",
  "examCode": "JEE_MAIN",
  "instructions": "Attempt all sections."
}
```
- Response type: `SmeTestView`
- Notes: `durationMinutes` + `patternVersion` are derived from exam pattern.

### 6) Update SME Test (Name / Instructions)
- Method: `PUT`
- URL: `/api/admin/sme/tests/{testId}`
- Request body:
```json
{
  "testName": "Updated Name",
  "instructions": "New instructions",
  "version": 2
}
```

### 7) Clone SME Test
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/clone`
- Response: `SmeTestView` (new test in `DRAFT`)

### 8) Add Questions to SME Test
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/questions`
- Request body (example):
```json
{
  "version": 2,
  "questions": [
    { "questionId": 501, "sectionName": "Section A" },
    { "questionId": 502, "sectionName": "Section B" }
  ]
}
```
- Validation:
  - `questionType` must match the section pattern.
  - `sectionName` required only when the exam has multiple sections for the subject.
  - Cannot exceed question count per section.

### 9) Replace All Questions
- Method: `PUT`
- URL: `/api/admin/sme/tests/{testId}/questions`
- Request body: same as **Add Questions**

### 10) Remove Questions
- Method: `DELETE`
- URL: `/api/admin/sme/tests/{testId}/questions`
- Request body:
```json
{ "questionIds": [501, 502], "version": 2 }
```

### 11) Reset All Questions
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/questions/reset?version=2`

### 12) Reorder Questions
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/questions/reorder`
- Request body:
```json
{ "questionIds": [502, 501], "version": 2 }
```

### 13) Get SME Test by ID
- Method: `GET`
- URL: `/api/admin/sme/tests/{testId}`

### 14) List SME Tests (Paginated)
- Method: `GET`
- URL: `/api/admin/sme/tests?status=DRAFT&examCode=JEE_MAIN&page=0&size=20`

---

## Progress, Validation & Suggestions

### 15) Progress Tracker
- Method: `GET`
- URL: `/api/admin/sme/tests/{testId}/progress`
- Response: counts per subject/section

### 16) Validate Full Test
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/validate`

### 17) Validate Section
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/validate/section?subjectId=1&sectionName=Section%20A`

### 18) Suggest Questions (Smart Allocation)
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/suggestions`
- Request body (optional):
```json
{
  "difficulties": ["EASY", "MEDIUM"],
  "questionTypes": ["MCQ"],
  "subjectIds": [1, 2],
  "topicIds": [10],
  "chapterIds": [100],
  "maxPerSection": 5,
  "apply": false
}
```
- Notes: When `apply=true`, the backend will auto-add suggested questions.

---

## Publishing & Scheduling

### 19) Publish SME Test (Schedule)
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/publish`
- Request body:
```json
{
  "startAt": "2026-04-02T09:00:00+05:30",
  "endAt": "2026-04-02T12:00:00+05:30",
  "timezone": "Asia/Calcutta",
  "version": 2
}
```
- Notes:
  - `validate` is run before publish; if validation fails, publish is rejected.
  - `startAt` must be before `endAt`.

### 20) Update Publish Schedule
- Method: `PUT`
- URL: `/api/admin/sme/tests/{testId}/publish`

### 21) Unpublish SME Test
- Method: `POST`
- URL: `/api/admin/sme/tests/{testId}/unpublish?version=2`

### 22) Soft Delete SME Test
- Method: `DELETE`
- URL: `/api/admin/sme/tests/{testId}?version=2`

---

## Preview & Audit

### 23) Student Preview
- Method: `GET`
- URL: `/api/admin/sme/tests/{testId}/preview`

### 24) Audit Logs
- Method: `GET`
- URL: `/api/admin/sme/tests/{testId}/logs?page=0&size=20`

---

## Student Scheduled Test APIs

These endpoints are used by the student side to view scheduled tests and take the exam.

### 25) List Student Tests
- Method: `GET`
- URL: `/api/student/tests`
- Response type: `List<TestViewResponse>`

### 26) Get Student Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}`
- Response type: `TestViewResponse`

### 27) Get Questions for Student Test
- Method: `GET`
- URL: `/api/student/tests/{testId}/questions`
- Response type: `List<TestViewResponse.QuestionView>`

### 28) Start Student Test
- Method: `POST`
- URL: `/api/student/tests/{testId}/start`
- Response type: `TestAttempt`

### 29) Get Attempt by ID
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}`
- Response type: `TestAttempt`

### 30) Start Attempt by Test ID
- Method: `POST`
- URL: `/api/student/attempts/start/{testId}`
- Response type: `TestAttempt`

### 31) Get Attempt Questions
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}/questions`
- Response type: `List<TestAttemptQuestion>`

### 32) Get Hint by Attempt Question ID
- Method: `GET`
- URLs: `/api/student/attempts/question/{attemptQuestionId}/hint` or `/api/student/attempts/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 33) Get Hint by Attempt ID + Attempt Question ID
- Method: `GET`
- URLs: `/api/student/attempts/{attemptId}/question/{attemptQuestionId}/hint` or `/api/student/attempts/{attemptId}/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 34) Submit One Answer
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/answer`
- Request body:
```json
{
  "attemptQuestionId": 101,
  "selectedOptionId": 1002
}
```
- Response type: `TestAttemptQuestion`

### 35) Submit Full Test
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/submit`
- Request body:
```json
{
  "answers": [
    { "attemptQuestionId": 101, "selectedOptionId": 1002 },
    { "attemptQuestionId": 102, "selectedOptionId": 1005 }
  ]
}
```
- Response type: `TestAttempt`

---

## SME Test View (Response Shape)

```json
{
  "testId": 1001,
  "testName": "JEE Main SME Test 1",
  "examCode": "JEE_MAIN",
  "status": "DRAFT",
  "durationMinutes": 180,
  "instructions": "Attempt all sections.",
  "patternVersion": "2026-V1",
  "version": 2,
  "schedule": {
    "startAt": "2026-04-02T09:00:00+05:30",
    "endAt": "2026-04-02T12:00:00+05:30",
    "timezone": "Asia/Calcutta"
  },
  "subjects": [
    {
      "subjectId": 1,
      "subjectName": "Physics",
      "sections": [
        {
          "sectionName": "Section A",
          "questionType": "MCQ",
          "requiredCount": 20,
          "addedCount": 18
        }
      ]
    }
  ],
  "questions": [
    {
      "questionId": 501,
      "subjectId": 1,
      "subjectName": "Physics",
      "sectionName": "Section A",
      "questionType": "MCQ",
      "displayOrder": 1
    }
  ]
}
```

---

## Error Response Format (SME Test Generation)

Validation error (`400`):
```json
{
  "timestamp": "2026-03-23T12:00:00+05:30",
  "status": 400,
  "error": "Validation failed",
  "message": "Request body validation failed",
  "path": "/api/admin/sme/tests/1001/publish",
  "fields": {
    "schedule": "startAt must be before endAt"
  }
}
```

Concurrency error (`409`):
```json
{
  "timestamp": "2026-03-23T12:00:00+05:30",
  "status": 409,
  "error": "Conflict",
  "message": "Test was updated by another user",
  "path": "/api/admin/sme/tests/1001"
}
```

Generic/service error:
```json
{
  "timestamp": "2026-03-23T12:00:00+05:30",
  "status": 500,
  "error": "Internal Server Error",
  "message": "....",
  "path": "/api/admin/sme/tests"
}
```

---

## SME Table DDL

Run this on the `project` database if the SME tables are not present yet.

```sql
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
```
