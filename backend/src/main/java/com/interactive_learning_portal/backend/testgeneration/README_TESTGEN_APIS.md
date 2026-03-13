# Test Generation APIs (Working Reference)

Base URL (local): `http://localhost:8080`

This document lists the currently working endpoints from the codebase under:
- `testgeneration/controller`

## Notes
- Student catalog APIs use **names** in query params:
  - `subjectName`, `topicName`
- Selection rules:
  - Practice tests still support `Subject -> Topic -> Chapter`.
  - Custom tests support **one of**:
    - `Subject` only
    - `Subject -> Topic`
    - `Subject -> Topic -> Chapter`
- Subject, topic, and chapter lists should come from the course generation / course management catalog APIs.
- Catalog responses include `id` + label fields:
  - use `id` for API payloads
  - show only `name/title` in frontend UI
- Student test APIs are under:
  - `/api/student/tests`
  - `/api/student/attempts`
- Teacher question APIs are under:
  - `/api/teacher/questions`
- Teacher test APIs are under:
  - `/api/teacher/tests`
- Auth summary (from `SecurityConfig`):
  - All APIs are **public** (no bearer token required).
- `courseName` in teacher question create/update must match an existing value from `courses.title`.
  If no course exists for selected subject, create one first in `courses`.
- Teacher actions that create/update questions use the authenticated teacher from JWT.
  - `teacherId` in the request is optional and must match the JWT user id if provided.
  - If no JWT and no `teacherId`, questions will be saved with `created_by = null`.
- Use `/api/teacher/questions/upload-image` to upload question/option images and store the returned `imageUrl`
  in `questionText` (for question) or `optionImageUrl` (for options).
- `contentFormat` accepts: `PLAIN`, `HTML`, `LATEX`, `MIXED`.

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
  { "id": 2, "name": "Chemistry" },
  { "id": 3, "name": "Mathematics" }
]
```

### 2) Get Topics by Subject Name
- Method: `GET`
- URL: `/api/student/topics?subjectName=Physics`
- Request params:
  - `subjectName` (required)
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
- Request params:
  - `subjectName` (required)
  - `topicName` (required)
- Response (example):
```json
[
  { "id": 1, "title": "Units and Dimensions" },
  { "id": 2, "title": "Kinematics" }
]
```

Frontend flow example:
1. Call `/api/student/subjects` and user selects subject by name.
2. Call `/api/student/topics?subjectName={selectedSubjectName}`.
3. Call `/api/student/chapters?subjectName={selectedSubjectName}&topicName={selectedTopicTitle}`.
4. Send selected `subjectId`, `topicId`, `chapterId` to create test APIs.

---

## Student Test APIs (No Bearer Token)

### 4) Create Practice Test
- Method: `POST`
- URL: `/api/student/tests/practice`
- Request body (example, full shape from `CreatePracticeTestRequest`):
```json
{
  "testName": "Practice 1",
  "examCode": "JEE_MAIN",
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
- Request body (example, full shape from `CreateCustomTestRequest`):
```json
{
  "testName": "Custom 1",
  "examCode": "JEE_MAIN",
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
  "difficulties": ["EASY", "MEDIUM", "HARD"],
  "questionTypes": ["MCQ"]
}
```
- Response type: `TestViewResponse`
  - `questionCount` and `durationMinutes` are derived from the final exam pattern for `examCode`.

### 6) Get All Student Tests
- Method: `GET`
- URL: `/api/student/tests`
- Response type: `List<TestViewResponse>`

### 7) Get Student Test by Number
- Method: `GET`
- URL: `/api/student/tests/number/{testNumber}`
- Response type: `TestViewResponse`

### 8) Get Student Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}`
- Response type: `TestViewResponse`

### 9) Get Questions for Test by ID
- Method: `GET`
- URL: `/api/student/tests/{testId}/questions`
- Response type: `List<TestViewResponse.QuestionView>`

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

### 12) Start Attempt by Test ID
- Method: `POST`
- URL: `/api/student/attempts/start/{testId}`
- Request: none
- Response type: `TestAttempt`

### 13) Start Attempt by Test Number
- Method: `POST`
- URL: `/api/student/attempts/start?testNumber={number}`
- Request params:
  - `testNumber` (required)
- Response type: `TestAttempt`

### 14) Get Attempt Questions
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}/questions`
- Response type: `List<TestAttemptQuestion>`

### 15) Get Hint (Attempt Question ID only)
- Method: `GET`
- URLs:
  - `/api/student/attempts/question/{attemptQuestionId}/hint`
  - `/api/student/attempts/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 16) Get Hint (Attempt ID + Attempt Question ID)
- Method: `GET`
- URLs:
  - `/api/student/attempts/{attemptId}/question/{attemptQuestionId}/hint`
  - `/api/student/attempts/{attemptId}/questions/{attemptQuestionId}/hint`
- Response type: `String`

### 17) Submit Answer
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

### 18) Submit Test
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/submit`
- Request: none
- Response type: `TestAttempt`

---

## Teacher Question APIs (Public)

### 19) Create Question
- Method: `POST`
- URL: `/api/teacher/questions`
- Request body (example, from `CreateQuestionRequest` – `teacherId` is optional; JWT is authoritative):
```json
{
  "courseName": "Physics for JEE Main",
  "subjectName": "Physics",
  "topicName": "Mechanics",
  "chapterName": "Units and Dimensions",
  "teacherId": 42,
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

### 20) Bulk Create Questions
- Method: `POST`
- URL: `/api/teacher/questions/bulk`
- Request body: `List<Question>`
- Each question may include `createdBy` (user id); if provided it must match the JWT user id.
- Response type: `List<Question>`

### 21) Upload PDF and Extract Questions
- Method: `POST`
- URL: `/api/teacher/questions/upload-pdf`
- Content-Type: `multipart/form-data`
- Form fields:
  - `file` (required, PDF)
  - `subjectName` (required)
  - `topicName` (required)
  - `chapterName` (required)
  - `teacherId` (optional; must match JWT user id if provided; stored in `questions.created_by` (user id))
  - `difficulty` (optional, default `MEDIUM`)
  - `marks` (optional, default `1`)
  - `persist` (optional, default `false`)
- Response type: `PdfImportResponse`

### 22) List Questions
- Method: `GET`
- URL: `/api/teacher/questions`
- Optional params:
  - `subjectId`
  - `topicId`
  - `chapterId`
- Response type: `List<TeacherQuestionView>`
  - Each question includes `examName` in the response.

### 23) Get Question by Number
- Method: `GET`
- URL: `/api/teacher/questions/number/{questionNumber}`
- Response type: `TeacherQuestionView`

### 24) Math Symbols
- Method: `GET`
- URLs:
  - `/api/teacher/questions/symbols`
  - `/api/teacher/questions/math-symbols`
- Response type: `List<MathSymbolCategoryDto>`

### 25) LaTeX Snippets
- Method: `GET`
- URLs:
  - `/api/teacher/questions/latex-snippets`
  - `/api/teacher/questions/latexSnippets`
  - `/api/teacher/questions/snippets/latex`
- Response type: `List<LatexSnippetCategoryDto>`

### 26) Upload Question Image
- Method: `POST`
- URL: `/api/teacher/questions/upload-image`
- Content-Type: `multipart/form-data`
- Form field:
  - `file` (required, image/*)
- Response type: `ImageUploadResponse`

### 27) Update Question by Text
- Method: `PUT`
- URL: `/api/teacher/questions/{questionText}`
- Request body: `CreateQuestionRequest`
- Response type: `CreateQuestionResponse`

### 28) Delete Question by Text
- Method: `DELETE`
- URL: `/api/teacher/questions/{questionText}`
- Response: `204 No Content`

### 29) Update Question by Number
- Method: `PUT`
- URL: `/api/teacher/questions/number/{questionNumber}`
- Request body: `CreateQuestionRequest`
- Response type: `CreateQuestionResponse`

---

## Teacher Test APIs (Public)

### 30) Create Teacher Practice Test
- Method: `POST`
- URL: `/api/teacher/tests/practice`
- Request body: same shape as student practice request
- Response type: `TestViewResponse`

### 31) Create Teacher Custom Test
- Method: `POST`
- URL: `/api/teacher/tests/custom`
- Request body: same shape as student custom request
- Response type: `TestViewResponse`

### 32) Get All Teacher Tests
- Method: `GET`
- URL: `/api/teacher/tests`
- Response type: `List<TestViewResponse>`

### 33) Get Teacher Test by Number
- Method: `GET`
- URL: `/api/teacher/tests/number/{testNumber}`
- Response type: `TestViewResponse`

### 34) Update Teacher Test by Number
- Method: `PUT`
- URL: `/api/teacher/tests/number/{testNumber}`
- Request body (example):
```json
{
  "testName": "Updated Test Name",
  "durationMinutes": 45,
  "status": "PUBLISHED"
}
```
- Response type: `TestViewResponse`

### 35) Delete Teacher Test by Number
- Method: `DELETE`
- URL: `/api/teacher/tests/number/{testNumber}`
- Response: `204 No Content`

### 36) Add Questions to Existing Teacher Test
- Method: `POST`
- URL: `/api/teacher/tests/number/{testNumber}/questions`
- Request body:
```json
{
  "questionTexts": [
    "What is velocity?",
    "What is acceleration?"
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
    "examCode": "examCode is required for custom tests"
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
