<!-- Author: M. Chandrika Sruthi-Intern Batch 3 -->
<!-- Description: Documents the test generation APIs. -->

# Test Generation APIs

Base URL (local): `http://localhost:8080`

This document reflects the endpoints defined under `testgeneration/controller`.

## Auth Summary
- Student catalog/tests/attempts: public (no bearer token required).
- Teacher question/test APIs: require `Authorization: Bearer <JWT>`.

## Selection Rules
- Catalog lookups use names in query params: `subjectName`, `topicName`.
- Test creation accepts IDs or names.
- If only subject is provided, the service expands to include all related topics/chapters.
- Custom tests require `examId` and `difficulty`.
- Practice tests usually require `questionCount`, but JEE Main Mathematics auto-resolves to `25` questions, `100` marks, and `60` minutes.
- Custom tests use the exam pattern for total questions and duration when available.
- If exam pattern data is missing for the `examId`, custom tests use all available questions for the selected subject/topic/chapter and leave duration empty.
- Question option payloads can include `optionText`, `optionImageUrl`, and `correct` (responses echo `optionImageUrl`).

---

## Student Catalog APIs (No Bearer Token)

### 1) Get Subjects
- Method: `GET`
- URL: `/api/student/subjects`
- Request: none
- Response (example):
```json
[
  { "id": 1, "name": "Physics" },
  { "id": 2, "name": "Chemistry" }
]
```

### 2) Get Topics by Subject Name
- Method: `GET`
- URL: `/api/student/topics?subjectName=Physics`
- Request params: `subjectName` (required)
- Response (example):
```json
[
  { "id": 1, "title": "Mechanics" },
  { "id": 2, "title": "Thermodynamics" }
]
```

### 3) Get Chapters by Subject + Topic Name
- Method: `GET`
- URL: `/api/student/chapters?subjectName=Physics&topicName=Mechanics`
- Request params: `subjectName` (required), `topicName` (required)
- Response (example):
```json
[
  { "id": 1, "title": "Units and Dimensions" },
  { "id": 2, "title": "Kinematics" }
]
```

---

## Student Test APIs (No Bearer Token)

### 4) Create Practice Test
- Method: `POST`
- URL: `/api/student/tests/practice`
- Required fields: `testName`, `questionCount`
- Request body (example, shape from `CreatePracticeTestRequest`):
```json
{
  "testName": "Practice 1",
  "examId": 1,
  "subjectId": 1,
  "subjectIds": [1, 2],
  "topicId": 10,
  "topicIds": [10, 11],
  "chapterId": 100,
  "chapterIds": [100, 101],
  "subjectName": "Physics",
  "topicName": "Kinematics",
  "chapterName": "Projectile Motion",
  "difficulty": "MEDIUM",
  "difficulties": ["EASY", "MEDIUM"],
  "questionTypes": ["MCQ"],
  "questionCount": 10
}
```
- Response type: `TestViewResponse`

### 5) Create Custom Test
- Method: `POST`
- URL: `/api/student/tests/custom`
- Required fields: `testName`, `examId`
- Request body (example, shape from `CreateCustomTestRequest`):
```json
{
  "testName": "Custom 1",
  "examId": 1,
  "subjectId": 1,
  "topicId": 1,
  "chapterId": 1
}
```
- Response type: `TestViewResponse`
- Notes: `questionCount` and `durationMinutes` are derived from the exam pattern and are not taken from the request.
- Notes: if exam pattern data is missing for the `examId`, the service uses all available questions and leaves duration empty.
- Notes: students do not choose a difficulty here; custom tests include all available difficulties automatically.

### 6) Get All Student Tests
- Method: `GET`
- URL: `/api/student/tests`
- Response type: `List<TestViewResponse>`

### 7) Get Student Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}`
- Response type: `TestViewResponse`
- Notes: `difficulties` and `questionTypes` can contain one or more values.
- Notes: if `questionTypes` contains only `MSQ`, MCQ questions are excluded from the generated practice test.

### 8) Get Student Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}`
- Response type: `TestViewResponse`

### 9) Get Questions for Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}/questions`
- Response type: `List<TestViewResponse.QuestionView>`
- Each question returns `options` as objects with `optionId` and `optionText`.

### 10) Start Attempt by Test ID (Test Controller)
- Method: `POST`
- URL: `/api/student/tests/{testId}/start`
- Response type: `TestAttempt`

---

## Student Attempt APIs (No Bearer Token)

### 11) Get Attempt by ID
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}`
- Response type: `TestAttempt`

### 11a) Get Student Attempt History
- Method: `GET`
- URL: `/api/student/attempts`
- Response type: `List<TestAttempt>`

### 11b) Get Student Practice Attempts
- Method: `GET`
- URL: `/api/student/attempts/practice`
- Response type: `List<TestAttempt>`

### 11c) Get Student Custom Attempts
- Method: `GET`
- URL: `/api/student/attempts/custom`
- Response type: `List<TestAttempt>`

### 11d) Get Student Scheduled Attempts
- Method: `GET`
- URL: `/api/student/attempts/scheduled`
- Response type: `List<TestAttempt>`

### 12) Start Attempt by Test ID
- Method: `POST`
- URL: `/api/student/attempts/start/{testId}`
- Response type: `TestAttempt`

### 13) Get Attempt Questions
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}/questions`
- Response type: `List<TestAttemptQuestion>`

### 14) Get Hint (Attempt Question ID only)
- Method: `GET`
- URLs: `/api/student/attempts/question/{attemptQuestionId}/hint` or `/api/student/attempts/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 15) Get Hint (Attempt ID + Attempt Question ID)
- Method: `GET`
- URLs: `/api/student/attempts/{attemptId}/question/{attemptQuestionId}/hint` or `/api/student/attempts/{attemptId}/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 16) Submit Answer
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/answer`
- Notes: optional legacy endpoint for saving one answer at a time.
- Request body:
```json
{
  "attemptQuestionId": 101,
  "selectedOptionId": 1002
}
```
- Response type: `TestAttemptQuestion`

### 17) Submit Test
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
- Notes: send all selected answers here when the student clicks Submit. If `answers` is omitted, the API evaluates the selections already stored for the attempt.
- Response type: `TestAttempt`

---

## Teacher Question APIs (Bearer Token Required)

### 19) Create Question
- Method: `POST`
- URL: `/api/teacher/questions`
- Request body (example, from `CreateQuestionRequest`):
```json
{
  "examName": "JEE Main",
  "subjectName": "Physics",
  "topicName": "Mechanics",
  "chapterName": "Units and Dimensions",
  "questionText": "SI unit of force is:",
  "contentFormat": "PLAIN",
  "questionType": "MCQ",
  "difficulty": "EASY",
  "marks": 1,
  "hint": "Think Newton's laws.",
  "solution": "Force is measured in newtons (N).",
  "status": "ACTIVE",
  "options": [
    { "optionText": "Newton", "correct": true },
    { "optionText": "Joule", "correct": false },
    { "optionText": "Watt", "correct": false },
    { "optionImageUrl": "/api/files/option1.png", "correct": false }
  ]
}
```
- Response type: `CreateQuestionResponse`
- Notes: `teacherId` is set from JWT; if provided, it must match the JWT user id.
  Options in the response include `optionText`, `optionImageUrl`, and `correct`.
  `questionType` supports `MCQ`, `MSQ`, `BOOLEAN`, `NUMERICAL`, `SUBJECTIVE`.
  `options` are required for `MCQ`, `MSQ`, and `BOOLEAN`; they are optional for `NUMERICAL` and `SUBJECTIVE`.
  Use `examName` (or `examId`) instead of `courseName`; `courseId` is optional and will be inferred from subject if omitted.
  `questionType` is case-insensitive (e.g., `msq`, `MSQ`, `Msq` all work).

- Request body example (MSQ):
```json
{
  "examName": "JEE Main",
  "subjectName": "Physics",
  "topicName": "Mechanics",
  "chapterName": "Units and Dimensions",
  "questionText": "Which are vector quantities?",
  "contentFormat": "PLAIN",
  "questionType": "MSQ",
  "difficulty": "MEDIUM",
  "marks": 2,
  "options": [
    { "optionText": "Force", "correct": true },
    { "optionText": "Speed", "correct": false },
    { "optionText": "Velocity", "correct": true },
    { "optionText": "Energy", "correct": false }
  ]
}
```

- Request body example (BOOLEAN):
```json
{
  "examName": "JEE Main",
  "subjectName": "Physics",
  "topicName": "Mechanics",
  "chapterName": "Units and Dimensions",
  "questionText": "Acceleration is a vector quantity.",
  "contentFormat": "PLAIN",
  "questionType": "BOOLEAN",
  "difficulty": "EASY",
  "marks": 1,
  "options": [
    { "optionText": "True", "correct": true },
    { "optionText": "False", "correct": false }
  ]
}
```

- Request body example (NUMERICAL):
```json
{
  "examName": "JEE Main",
  "subjectName": "Physics",
  "topicName": "Mechanics",
  "chapterName": "Units and Dimensions",
  "questionText": "Value of g (m/s^2) near Earth's surface is approximately?",
  "contentFormat": "PLAIN",
  "questionType": "NUMERICAL",
  "difficulty": "EASY",
  "marks": 1,
  "numericalMin": 9.7,
  "numericalMax": 9.9,
  "solution": "9.8",
  "hint": "Use standard gravity value."
}
```

### 20) Bulk Create Questions
- Method: `POST`
- URL: `/api/teacher/questions/bulk`
- Request body: `List<CreateQuestionRequest>`
- Notes: `teacherId` (if provided) must match the JWT user id.
- Response type: `List<Question>`

### 21) Upload PDF and Extract Questions
- Method: `POST`
- URL: `/api/teacher/questions/upload-pdf`
- Content-Type: `multipart/form-data`
- Form fields: `file` (required, PDF), `subjectName` (required), `topicName` (required), `chapterName` (required), `questionType` (optional, default `MCQ`), `teacherId` (optional), `difficulty` (optional, default `MEDIUM`), `marks` (optional, default `1`), `persist` (optional, default `false`).
- Response type: `PdfImportResponse`
- Response status: `200 OK`

### 22) List Questions
- Method: `GET`
- URL: `/api/teacher/questions`
- Required params: `subjectId`, `topicId`, `chapterId`
- Optional params: `includeOptions` (default `true`), `page` (default `0`), `size` (default `20`)
- Response type: `QuestionPageResponse`
- Notes: results are filtered to the authenticated teacher (`created_by`) and limited to subjects the teacher specializes in.

### 23) Teacher Question Bank Summary
- Method: `GET`
- URL: `/api/teacher/questions/summary`
- Response type: `QuestionBankSummaryResponse`
- Notes: summary is limited to subjects the teacher specializes in.

### 24) Teacher Question Banks (Grouped by Subject/Topic/Chapter)
- Method: `GET`
- URL: `/api/teacher/questions/banks`
- Response type: `List<QuestionBankCardView>`
- Notes: uses the authenticated teacher from the JWT and is limited to subjects the teacher specializes in.

### 25) Teacher Questions Grouped by Subject (Full Questions)
- Method: `GET`
- URL: `/api/teacher/questions/grouped-by-subject`
- Response type: `List<TeacherQuestionGroupView>`
- Notes: each group contains `subjectId`, `subjectName`, and a list of full `TeacherQuestionView`
  items (topicName, chapterName, options with correct answers, difficulty, etc.).

### 26) Get Question by Id
- Method: `GET`
- URL: `/api/teacher/questions/{questionId}`
- Response type: `TeacherQuestionView`
- Notes: response includes `questionId`, `courseId`, `examId`, `subjectId`, `topicId`, `chapterId` plus their names.

### 26a) Get Question Options by Id
- Method: `GET`
- URL: `/api/teacher/questions/{questionId}/options`
- Response type: `List<QuestionOptionResponse>`

### 27) Math Symbols
- Method: `GET`
- URLs: `/api/teacher/questions/symbols` or `/api/teacher/questions/math-symbols`
- Response type: `List<MathSymbolCategoryDto>`

### 28) LaTeX Snippets
- Method: `GET`
- URLs: `/api/teacher/questions/latex-snippets` or `/api/teacher/questions/latexSnippets` or `/api/teacher/questions/snippets/latex`
- Response type: `List<LatexSnippetCategoryDto>`

### 29) Upload Question Image
- Method: `POST`
- URL: `/api/teacher/questions/upload-image`
- Content-Type: `multipart/form-data`
- Form field: `file` (required, image/*)
- Response type: `ImageUploadResponse`
- Example request (curl):
```bash
curl -X POST "http://localhost:8080/api/teacher/questions/upload-image" \
  -H "Authorization: Bearer <token>" \
  -F "file=@question.png"
```
- Example response:
```json
{
  "fileName": "f3c1c5b9-0b1d-4e11-9d57-9a7f1a1a1c2f.png",
  "imageUrl": "/api/files/f3c1c5b9-0b1d-4e11-9d57-9a7f1a1a1c2f.png"
}
```

### 30) Update Question by Id
- Method: `PUT`
- URL: `/api/teacher/questions/{questionId}`
- Request body: `CreateQuestionRequest`
- Response type: `CreateQuestionResponse`

### 31) Delete Question by Id
- Method: `DELETE`
- URL: `/api/teacher/questions/{questionId}`
- Response: `204 No Content`

---

## Teacher Test APIs (Bearer Token Required)

### 33) Create Teacher Practice Test
- Method: `POST`
- URL: `/api/teacher/tests/practice`
- Request body: same shape as student practice request
- Response type: `TestViewResponse`

### 34) Create Teacher Custom Test
- Method: `POST`
- URL: `/api/teacher/tests/custom`
- Request body: same shape as student custom request
- Response type: `TestViewResponse`

### 35) Get All Teacher Tests
- Method: `GET`
- URL: `/api/teacher/tests`
- Response type: `List<TestViewResponse>`

### 36) Get Teacher Test by ID
- Method: `GET`
- URL: `/api/teacher/tests/{testId}`
- Response type: `TestViewResponse`

### 37) Update Teacher Test by ID
- Method: `PUT`
- URL: `/api/teacher/tests/{testId}`
- Request body (example):
```json
{
  "testName": "Updated Test Name",
  "durationMinutes": 45,
  "status": "PUBLISHED"
}
```
- Response type: `TestViewResponse`

### 38) Delete Teacher Test by ID
- Method: `DELETE`
- URL: `/api/teacher/tests/{testId}`
- Response: `204 No Content`

### 39) Add Questions to Existing Teacher Test
- Method: `POST`
- URL: `/api/teacher/tests/{testId}/questions`
- Request body:
```json
{
  "questionIds": [
    101,
    102
  ]
}
```
- Response type: `TestViewResponse`

---

## Error Response Format (Test Generation)

Validation error (`400`):
```json
{
  "timestamp": "2026-03-07T12:00:00+05:30",
  "status": 400,
  "error": "Validation failed",
  "message": "Request body validation failed",
  "path": "/api/student/tests/custom",
  "fields": {
    "examId": "examId is required for custom tests"
  }
}
```

Generic/service error:
```json
{
  "timestamp": "2026-03-07T12:00:00+05:30",
  "status": 500,
  "error": "Internal Server Error",
  "message": "....",
  "path": "/api/student/tests/practice"
}
```
