/* ────────────────────────────────────────────
 * SINGLE-SUBJECT mock  (e.g. Physics-only test)
 * To test multi-subject, swap the export below.
 * ──────────────────────────────────────────── */
export const SINGLE_SUBJECT_MOCK = {
  test: {
    title: "Physics Mock Test",
    completedAt: "2026-03-01T15:45:00"
  },
  summary: {
    score: 85,
    total: 100,
    rank: 12,
    totalStudents: 850,
    timeTaken: 55,
    maxTime: 60,
    avgTimePerQuestion: 2.75
  },
  subjects: [
    {
      subject: "Physics",
      correct: 15,
      wrong: 3,
      unattempted: 2,
      timeTaken: 55,
      questions: 20
    }
  ],
  difficulty: {
    easy: 10,
    medium: 7,
    hard: 3
  },
  weakChapters: [
    { name: "Electromagnetic Induction", correct: 2, total: 5 },
    { name: "Thermodynamics", correct: 4, total: 8 }
  ],
  strongChapters: [
    { name: "Mechanics", correct: 9, total: 10 },
    { name: "Optics", correct: 7, total: 8 }
  ]
};

/* ────────────────────────────────────────────
 * MULTI-SUBJECT mock  (e.g. JEE full-syllabus)
 * ──────────────────────────────────────────── */
export const MULTI_SUBJECT_MOCK = {
  test: {
    title: "JEE Mock Test - Full Syllabus",
    completedAt: "2026-03-01T15:45:00"
  },
  summary: {
    score: 85,
    total: 100,
    rank: 12,
    totalStudents: 850,
    timeTaken: 165,
    maxTime: 180,
    avgTimePerQuestion: 2.75
  },
  subjects: [
    { subject: "Physics", correct: 15, wrong: 3, unattempted: 2, timeTaken: 55, questions: 20 },
    { subject: "Chemistry", correct: 12, wrong: 5, unattempted: 3, timeTaken: 45, questions: 20 },
    { subject: "Maths", correct: 18, wrong: 1, unattempted: 1, timeTaken: 65, questions: 20 }
  ],
  difficulty: {
    easy: 40,
    medium: 35,
    hard: 25
  },
  weakChapters: [
    { name: "Electromagnetic Induction", correct: 2, total: 5 },
    { name: "Thermodynamics", correct: 4, total: 8 }
  ],
  strongChapters: [
    { name: "Calculus", correct: 9, total: 10 },
    { name: "Organic Reactions", correct: 7, total: 8 }
  ]
};

/* ────────────────────────────────────────────
 * ACTIVE MOCK — change this line to switch:
 *   SINGLE_SUBJECT_MOCK  →  single subject
 *   MULTI_SUBJECT_MOCK   →  multi  subject
 * ──────────────────────────────────────────── */
export const TEST_REPORT_MOCK = MULTI_SUBJECT_MOCK;