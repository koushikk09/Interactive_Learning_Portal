# Test Generation APIs (Student + Teacher)

This is a quick dummy reference file for frontend integration.

## Base Notes
- Practice test: hints visible, no timer required, auto-evaluation while answering.
- Custom test: no hints, timer required, final result after submit.
- Frontend should use names (`subjectName`, `topicName`, `chapterName`, `testName`, `questionText`) and avoid internal IDs in UI.
- `questionText` accepts Unicode symbols, so UI can submit symbols like integral/theta/vector arrows, superscripts, limits, and set notation.
- Tests include `testNumber` in list/create responses. Use `testNumber` for fetch/edit/delete/start-attempt to avoid duplicate-name ambiguity.
- Exam-based limits supported via `examCode` (`JEE_MAIN`, `EAMCET_ENG`, `BITSAT`, `NEET_UG`).

## Student Side APIs

### 1) Get Subjects
- Method: `GET`
- URL: `/api/student/subjects`
- Request: none
- Response example:
```json
[
  { "name": "Physics" },
  { "name": "Mathematics" }
]
```

### 2) Get Topics by Subject Name
- Method: `GET`
- URL: `/api/student/topics?subjectName=Physics`
- Request: query param `subjectName`
- Response example:
```json
[
  { "title": "Kinematics" },
  { "title": "Dynamics" }
]
```

### 3) Get Chapters by Subject + Topic Name
- Method: `GET`
- URL: `/api/student/chapters?subjectName=Physics&topicName=Kinematics`
- Request: query params `subjectName`, `topicName`
- Response example:
```json
[
  { "title": "Motion in a Straight Line" },
  { "title": "Motion in a Plane" }
]
```

### 4) Create Practice Test
- Method: `POST`
- URL: `/api/student/tests/practice`
- Request example:
```json
{
  "testName": "Practice 1",
  "examCode": "JEE_MAIN",
  "subjectName": "Physics",
  "topicName": "Kinematics",
  "chapterName": "Motion in a Straight Line",
  "questionCount": 10
}
```
- Response example:
```json
{
  "testName": "Practice 1",
  "testType": "PRACTICE",
  "status": "PUBLISHED",
  "totalQuestions": 10,
  "durationMinutes": null,
  "chapterName": "Motion in a Straight Line",
  "questions": [
    {
      "questionText": "What is velocity?",
      "difficulty": "EASY",
      "questionType": "MCQ",
      "marks": 1,
      "hint": "Use distance/time relation",
      "options": ["A", "B", "C", "D"]
    }
  ]
}
```

### 5) Create Custom Test
- Method: `POST`
- URL: `/api/student/tests/custom`
- Request example:
```json
{
  "testName": "Custom 1",
  "examCode": "JEE_MAIN",
  "subjectName": "Physics",
  "topicName": "Kinematics",
  "chapterName": "Motion in a Straight Line",
  "difficulty": "MEDIUM",
  "questionCount": 20,
  "durationMinutes": 30
}
```
- Response example:
```json
{
  "testName": "Custom 1",
  "testType": "CUSTOM",
  "status": "PUBLISHED",
  "totalQuestions": 20,
  "durationMinutes": 30,
  "chapterName": "Motion in a Straight Line",
  "questions": [
    {
      "questionText": "Projectile follows which path?",
      "difficulty": "MEDIUM",
      "questionType": "MCQ",
      "marks": 1,
      "hint": null,
      "options": ["Parabola", "Circle", "Line", "Ellipse"]
    }
  ]
}
```

### 6) Start Attempt
- Method: `POST`
- URL: `/api/student/attempts/start?testNumber=1`
- Request: query param `testNumber`
- Response example:
```json
{
  "id": 11,
  "testId": 5,
  "status": "IN_PROGRESS",
  "score": 0,
  "totalQuestions": 10
}
```

### 7) Get Attempt Questions
- Method: `GET`
- URL: `/api/student/attempts/{attemptId}/questions`
- Response example:
```json
[
  {
    "id": 101,
    "selectedOptionId": null,
    "correct": false,
    "maxMarks": 1,
    "hint": "Use distance/time relation",
    "question": {
      "questionText": "What is velocity?",
      "options": [
        { "optionText": "A" },
        { "optionText": "B" }
      ]
    }
  }
]
```

### 8) Submit Answer
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/answer`
- Request example:
```json
{
  "attemptQuestionId": 101,
  "selectedOptionId": 1002
}
```
- Response example:
```json
{
  "id": 101,
  "selectedOptionId": 1002,
  "correct": true
}
```

### 9) Submit Test
- Method: `POST`
- URL: `/api/student/attempts/{attemptId}/submit`
- Request: none
- Response example:
```json
{
  "id": 11,
  "status": "SUBMITTED",
  "score": 8,
  "totalQuestions": 10
}
```

## Teacher Side APIs

### 1) Create Question
- Method: `POST`
- URL: `/api/teacher/questions`
- Request example:
```json
{
  "courseName": "Class 11",
  "subjectName": "Physics",
  "chapterName": "Motion in a Straight Line",
  "topicName": "Kinematics",
  "questionText": "What is velocity?",
  "marks": 1,
  "difficulty": "EASY",
  "questionType": "MCQ",
  "hint": "Use distance/time relation",
  "solution": "v = displacement/time",
  "status": "ACTIVE",
  "options": [
    { "optionText": "Distance/time", "correct": true },
    { "optionText": "Distance*time", "correct": false },
    { "optionText": "Time/distance", "correct": false },
    { "optionText": "None", "correct": false }
  ]
}
```
- Response example:
```json
{
  "courseName": "Class 11",
  "subjectName": "Physics",
  "chapterName": "Motion in a Straight Line",
  "topicName": "Kinematics",
  "questionText": "What is velocity?",
  "marks": 1,
  "difficulty": "EASY",
  "questionType": "MCQ",
  "hint": "Use distance/time relation",
  "solution": "v = displacement/time",
  "status": "ACTIVE",
  "options": [
    { "optionText": "Distance/time", "correct": true }
  ]
}
```

### 2) Update Question by Text
- Method: `PUT`
- URL: `/api/teacher/questions/number/{questionNumber}`
- Request: same as create question
- Response: same shape as create question response

### 3) Delete Question by Number
- Method: `DELETE`
- URL: `/api/teacher/questions/number/{questionNumber}`
- Response: `204 No Content`

### Teacher Question List for Selection
- Method: `GET`
- URL: `/api/teacher/questions`
- Use `questionNumber` from this response in update/delete APIs.

### Math Symbol Catalog (for question upload editor icon/picker)
- Method: `GET`
- URL: `/api/teacher/questions/symbols`
- Purpose: frontend can load grouped symbols/templates and show a symbol-picker button beside question input.
- Response example:
```json
[
  {
    "category": "Calculus",
    "symbols": [
      { "label": "Integration", "symbol": "\u222B", "template": "\u222B f(x) dx" },
      { "label": "Limit", "symbol": "lim", "template": "lim_{x\u2192a} f(x)" },
      { "label": "Derivative", "symbol": "d/dx", "template": "d/dx (f(x))" }
    ]
  },
  {
    "category": "Greek Letters",
    "symbols": [
      { "label": "Theta", "symbol": "\u03B8", "template": "\u03B8" },
      { "label": "Pi", "symbol": "\u03C0", "template": "\u03C0" }
    ]
  }
]
```

### 4) Create Teacher Practice Test
- Method: `POST`
- URL: `/api/teacher/tests/practice`
- Request: same as student practice create
- Response: `TestViewResponse` (same shape as student practice response)

### 5) Create Teacher Custom Test
- Method: `POST`
- URL: `/api/teacher/tests/custom`
- Request: same as student custom create
- Response: `TestViewResponse` (same shape as student custom response)

### 6) View Teacher Tests
- Method: `GET`
- URL: `/api/teacher/tests`
- Response: list of `TestViewResponse`

### 7) View One Teacher Test by Name
- Method: `GET`
- URL: `/api/teacher/tests/number/{testNumber}`
- Response: `TestViewResponse`

### 8) Edit Teacher Test by Name
- Method: `PUT`
- URL: `/api/teacher/tests/number/{testNumber}`
- Request example:
```json
{
  "testName": "Custom 1 Updated",
  "durationMinutes": 45,
  "status": "PUBLISHED"
}
```
- Response: `TestViewResponse`

### 9) Delete Teacher Test by Name
- Method: `DELETE`
- URL: `/api/teacher/tests/number/{testNumber}`
- Response: `204 No Content`

### 10) Add Questions to Existing Test (by question text)
- Method: `POST`
- URL: `/api/teacher/tests/number/{testNumber}/questions`
- Request example:
```json
{
  "questionTexts": [
    "What is velocity?",
    "What is acceleration?"
  ]
}
```
- Response: `TestViewResponse`

### Student Test Detail
- Method: `GET`
- URL: `/api/student/tests/number/{testNumber}`
- Response: `TestViewResponse`
